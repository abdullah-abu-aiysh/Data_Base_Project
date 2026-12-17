package com.animalrescue.report;

import com.animalrescue.dao.DaoFactory;
import com.animalrescue.db.DBConnection;
import com.animalrescue.model.Adopter;
import com.animalrescue.model.AdoptionApplication;
import com.animalrescue.model.Animal;
import com.animalrescue.model.Donation;
import com.animalrescue.model.Donor;
import com.animalrescue.ui.ArabicLabels;
import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.sf.jasperreports.engine.DefaultJasperReportsContext;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;

/**
 * Fills the JasperReports reports of src/main/resources/reports.
 *
 *  - With PostgreSQL (db.properties exists) the SQL query written in each .jrxml
 *    runs on a JDBC connection.
 *  - Without a database the same fields are built from the in-memory sample
 *    data, so the reports can still be shown.
 *
 * The .jrxml files are compiled once, the first time a report is opened.
 */
public final class ReportService {

    /** The reports of the system. */
    public enum Report {
        ANIMALS("animals_by_status", "تقرير الحيوانات حسب الحالة"),
        ADOPTIONS("adoption_applications", "تقرير طلبات التبني"),
        DONATIONS("donations_summary", "ملخص التبرعات حسب النوع");

        final String file;
        final String title;

        Report(String file, String title) {
            this.file = file;
            this.title = title;
        }

        public String title() {
            return title;
        }

        /** Suggested name of the PDF file. */
        public String pdfName() {
            return file + "_" + LocalDate.now() + ".pdf";
        }
    }

    private static final Map<Report, JasperReport> COMPILED = new EnumMap<>(Report.class);

    static {
        // Expressions in the .jrxml are compiled with the JDK's own compiler (javac),
        // which works with every recent Java version.
        if (javax.tools.ToolProvider.getSystemJavaCompiler() != null) {
            DefaultJasperReportsContext.getInstance().setProperty(
                    "net.sf.jasperreports.compiler.java", "net.sf.jasperreports.engine.design.JRJavacCompiler");
        }
    }

    private ReportService() {
    }

    /** Runs a report and returns the filled pages. */
    public static JasperPrint fill(Report report, String printedBy) throws JRException, SQLException {
        Map<String, Object> params = new HashMap<>();
        params.put("PRINTED_BY", printedBy);
        JasperReport compiled = compiled(report);
        if (DaoFactory.isUsingDatabase()) {
            try (Connection con = DBConnection.getConnection()) {
                return JasperFillManager.fillReport(compiled, params, con);
            }
        }
        return JasperFillManager.fillReport(compiled, params, new JRMapCollectionDataSource(sampleRows(report)));
    }

    /** Saves the filled report as a PDF file (fonts embedded, so Arabic shows everywhere). */
    public static void exportPdf(JasperPrint print, File file) throws JRException {
        JasperExportManager.exportReportToPdfFile(print, file.getAbsolutePath());
    }

    private static synchronized JasperReport compiled(Report report) throws JRException {
        JasperReport compiled = COMPILED.get(report);
        if (compiled == null) {
            String path = "/reports/" + report.file + ".jrxml";
            try (InputStream in = ReportService.class.getResourceAsStream(path)) {
                if (in == null) {
                    throw new JRException("الملف " + path + " غير موجود.");
                }
                compiled = JasperCompileManager.compileReport(in);
            } catch (java.io.IOException e) {
                throw new JRException(e);
            }
            COMPILED.put(report, compiled);
        }
        return compiled;
    }

    // ------------------------------------------------------------ demo mode data

    /** The same fields and order as the SQL query of the report. */
    static List<Map<String, ?>> sampleRows(Report report) throws SQLException {
        List<Map<String, ?>> rows = new ArrayList<>();
        switch (report) {
            case ANIMALS -> {
                List<Animal> animals = new ArrayList<>(DaoFactory.animalDao().getAll());
                animals.sort(Comparator.comparingInt((Animal a) -> statusOrder(a.getStatus()))
                        .thenComparingInt(Animal::getAnimalId));
                for (Animal a : animals) {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("animal_id", a.getAnimalId());
                    m.put("name", a.getName());
                    m.put("species", a.getSpecies());
                    m.put("breed", a.getBreed());
                    m.put("sex", ArabicLabels.toArabic(ArabicLabels.SEX, a.getSex()));
                    m.put("age", a.getEstimatedAgeYears());
                    m.put("arrival_date", sqlDate(a.getArrivalDate()));
                    m.put("status", ArabicLabels.toArabic(ArabicLabels.ANIMAL_STATUS, a.getStatus()));
                    m.put("status_order", statusOrder(a.getStatus()));
                    rows.add(m);
                }
            }
            case ADOPTIONS -> {
                Map<Integer, String> adopters = new HashMap<>();
                for (Adopter d : DaoFactory.adopterDao().getAll()) {
                    adopters.put(d.getAdopterId(), d.getFullName());
                }
                Map<Integer, String> animals = new HashMap<>();
                for (Animal a : DaoFactory.animalDao().getAll()) {
                    animals.put(a.getAnimalId(), a.getName() != null ? a.getName() : a.getSpecies());
                }
                for (AdoptionApplication p : DaoFactory.applicationDao().getAll()) {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("application_id", p.getApplicationId());
                    m.put("adopter", adopters.get(p.getAdopterId()));
                    m.put("animal", animals.get(p.getAnimalId()));
                    m.put("application_date", sqlDate(p.getApplicationDate()));
                    m.put("status", ArabicLabels.toArabic(ArabicLabels.APPLICATION_STATUS, p.getStatus()));
                    m.put("adoption_date", sqlDate(p.getAdoptionDate()));
                    rows.add(m);
                }
            }
            case DONATIONS -> {
                Map<Integer, String> donors = new HashMap<>();
                for (Donor d : DaoFactory.donorDao().getAll()) {
                    donors.put(d.getDonorId(), d.getName());
                }
                List<Donation> donations = new ArrayList<>(DaoFactory.donationDao().getAll());
                donations.sort(Comparator.comparing(Donation::getDonationType).thenComparingInt(Donation::getDonationId));
                for (Donation n : donations) {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("donation_id", n.getDonationId());
                    m.put("donor", n.getDonorId() == null ? "متبرع مجهول" : donors.get(n.getDonorId()));
                    m.put("donation_date", sqlDate(n.getDonationDate()));
                    m.put("donation_type", ArabicLabels.toArabic(ArabicLabels.DONATION_TYPE, n.getDonationType()));
                    m.put("amount", n.getAmountOrEstimatedValue());
                    m.put("description", n.getDescription());
                    rows.add(m);
                }
            }
            default -> throw new IllegalArgumentException(report.name());
        }
        return rows;
    }

    /** Same order as the CASE in animals_by_status.jrxml. */
    private static int statusOrder(String status) {
        return switch (status) {
            case "Available" -> 1;
            case "Under Treatment" -> 2;
            case "In Foster Care" -> 3;
            case "Adopted" -> 4;
            default -> 5;
        };
    }

    private static java.sql.Date sqlDate(LocalDate d) {
        return d == null ? null : java.sql.Date.valueOf(d);
    }
}
