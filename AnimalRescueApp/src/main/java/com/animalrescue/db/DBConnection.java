package com.animalrescue.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens connections to the PostgreSQL database.
 *
 * The address, user and password are read from the file "db.properties" in
 * the project folder (copy db.properties.example and fill it in). That file
 * is in .gitignore so nobody's password is uploaded to GitHub.
 *
 * Every DAO method opens its own connection with try-with-resources, so the
 * connection is always closed, even after an error.
 */
public final class DBConnection {

    /** Looked up in the folder the program runs from (the project folder in NetBeans). */
    public static final Path CONFIG_FILE = Path.of("db.properties");

    private static Properties settings;

    private DBConnection() {
    }

    /** True when db.properties exists, i.e. the program should use PostgreSQL. */
    public static boolean isConfigured() {
        return Files.isRegularFile(CONFIG_FILE);
    }

    /** The connection of the transaction running on this thread, if any. */
    private static final ThreadLocal<Connection> CURRENT_TRANSACTION = new ThreadLocal<>();

    /**
     * A connection. The caller closes it (try-with-resources).
     *
     * Inside {@link Transaction#run} every DAO call gets the transaction's
     * connection instead, so several DAO calls commit or roll back together;
     * closing it then does nothing (the transaction closes it at the end).
     */
    public static Connection getConnection() throws SQLException {
        Connection tx = CURRENT_TRANSACTION.get();
        if (tx != null) {
            return Transaction.notClosing(tx);
        }
        return openConnection();
    }

    static void setTransaction(Connection con) {
        if (con == null) {
            CURRENT_TRANSACTION.remove();
        } else {
            CURRENT_TRANSACTION.set(con);
        }
    }

    static boolean inTransaction() {
        return CURRENT_TRANSACTION.get() != null;
    }

    /** A new physical connection. */
    static Connection openConnection() throws SQLException {
        Properties p = settings();
        return DriverManager.getConnection(p.getProperty("db.url"),
                p.getProperty("db.user"), p.getProperty("db.password"));
    }

    private static synchronized Properties settings() throws SQLException {
        if (settings == null) {
            Properties p = new Properties();
            try (InputStream in = Files.newInputStream(CONFIG_FILE)) {
                p.load(in);
            } catch (IOException e) {
                throw new SQLException("تعذّرت قراءة الملف " + CONFIG_FILE.toAbsolutePath(), "08001", e);
            }
            for (String key : new String[]{"db.url", "db.user", "db.password"}) {
                if (p.getProperty(key) == null) {
                    throw new SQLException("القيمة " + key + " غير موجودة في " + CONFIG_FILE, "08001");
                }
            }
            settings = p;
        }
        return settings;
    }
}
