package com.animalrescue.dao;

import static com.animalrescue.dao.InMemoryDao.anyContains;

import com.animalrescue.db.DBConnection;
import com.animalrescue.model.Adopter;
import com.animalrescue.model.AdoptionApplication;
import com.animalrescue.model.Animal;
import com.animalrescue.model.Donation;
import com.animalrescue.model.Donor;
import com.animalrescue.model.Employee;
import com.animalrescue.model.FosterCaregiver;
import com.animalrescue.model.FosterPlacement;
import com.animalrescue.model.MedicalRecord;
import com.animalrescue.service.AdoptionService;
import com.animalrescue.service.AnimalService;
import com.animalrescue.service.FosterService;

/**
 * The one place where the screens get their DAOs.
 *
 * - When db.properties exists, every DAO is the JDBC class (PostgreSQL).
 * - Otherwise the program runs on temporary in-memory sample data, so the
 *   screens can still be shown without a database.
 */
public final class DaoFactory {

    private static final boolean USE_DATABASE = DBConnection.isConfigured();

    private static final UserDao USERS = USE_DATABASE ? new AppUserDAO() : new InMemoryUserDao();

    private static final CrudDao<Animal> ANIMAL_TABLE = USE_DATABASE ? new AnimalDAO() : new InMemoryDao<>(
            Animal::getAnimalId,
            (a, k) -> anyContains(k, a.getName(), a.getSpecies(), a.getBreed(),
                    a.getStatus(), a.getFoundLocation(), a.getRescueReason()),
            SampleData.animals());

    private static final CrudDao<Employee> EMPLOYEES = USE_DATABASE ? new EmployeeDAO() : new InMemoryDao<>(
            Employee::getEmployeeId,
            (e, k) -> anyContains(k, e.getFullName(), e.getPhoneNumber(),
                    e.getAddress(), e.getRole(), e.getEmail()),
            SampleData.employees());

    private static final CrudDao<Adopter> ADOPTERS = USE_DATABASE ? new AdopterDAO() : new InMemoryDao<>(
            Adopter::getAdopterId,
            (d, k) -> anyContains(k, d.getFullName(), d.getPhoneNumber(), d.getEmail(), d.getAddress()),
            SampleData.adopters());

    private static final CrudDao<MedicalRecord> MEDICAL_RECORDS = USE_DATABASE ? new MedicalRecordDAO() : new InMemoryDao<>(
            MedicalRecord::getRecordId,
            (m, k) -> anyContains(k, m.getDiagnosis(), m.getTreatment(), m.getNotes(), m.getExaminationDate()),
            SampleData.medicalRecords());

    private static final CrudDao<AdoptionApplication> APPLICATION_TABLE = USE_DATABASE ? new AdoptionApplicationDAO() : new InMemoryDao<>(
            AdoptionApplication::getApplicationId,
            (a, k) -> anyContains(k, a.getStatus(), a.getApplicationDate(), a.getAdoptionDate()),
            SampleData.applications());

    private static final CrudDao<FosterCaregiver> CAREGIVERS = USE_DATABASE ? new FosterCaregiverDAO() : new InMemoryDao<>(
            FosterCaregiver::getCaregiverId,
            (c, k) -> anyContains(k, c.getFullName(), c.getPhoneNumber(), c.getAddress()),
            SampleData.caregivers());

    private static final CrudDao<FosterPlacement> PLACEMENT_TABLE = USE_DATABASE ? new FosterPlacementDAO() : new InMemoryDao<>(
            FosterPlacement::getPlacementId,
            (p, k) -> anyContains(k, p.getStartDate(), p.getEndDate()),
            SampleData.placements());

    private static final CrudDao<Donor> DONORS = USE_DATABASE ? new DonorDAO() : new InMemoryDao<>(
            Donor::getDonorId,
            (d, k) -> anyContains(k, d.getName(), d.getPhoneNumber(), d.getEmail(), d.getAddress()),
            SampleData.donors());

    private static final CrudDao<Donation> DONATIONS = USE_DATABASE ? new DonationDAO() : new InMemoryDao<>(
            Donation::getDonationId,
            (d, k) -> anyContains(k, d.getDonationType(), d.getDescription(), d.getDonationDate()),
            SampleData.donations());

    private static final CareDao CARE = USE_DATABASE ? new AnimalCareDAO()
            : new InMemoryCareDao(SampleData.animalCare(), ANIMAL_TABLE, EMPLOYEES);

    // The screens of these three tables use the services, which also keep animal.status
    // in step with adoptions and foster placements (see package service).
    private static final AnimalService ANIMALS = new AnimalService(ANIMAL_TABLE, PLACEMENT_TABLE);
    private static final AdoptionService APPLICATIONS = new AdoptionService(APPLICATION_TABLE, ANIMAL_TABLE);
    private static final FosterService PLACEMENTS = new FosterService(PLACEMENT_TABLE, ANIMAL_TABLE);

    private DaoFactory() {
    }

    /** True when the program works on PostgreSQL, false on temporary sample data. */
    public static boolean isUsingDatabase() { return USE_DATABASE; }

    public static UserDao userDao() { return USERS; }
    public static CrudDao<Animal> animalDao() { return ANIMALS; }
    public static CrudDao<Employee> employeeDao() { return EMPLOYEES; }
    public static CrudDao<Adopter> adopterDao() { return ADOPTERS; }
    public static CrudDao<MedicalRecord> medicalRecordDao() { return MEDICAL_RECORDS; }
    public static CrudDao<AdoptionApplication> applicationDao() { return APPLICATIONS; }
    public static CrudDao<FosterCaregiver> caregiverDao() { return CAREGIVERS; }
    public static CrudDao<FosterPlacement> placementDao() { return PLACEMENTS; }
    public static CrudDao<Donor> donorDao() { return DONORS; }
    public static CrudDao<Donation> donationDao() { return DONATIONS; }
    public static CareDao careDao() { return CARE; }
}
