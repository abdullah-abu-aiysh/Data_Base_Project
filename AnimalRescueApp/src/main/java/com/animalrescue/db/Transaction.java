package com.animalrescue.db;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Runs several DAO calls as one database transaction:
 *
 *     Transaction.run(() -> {
 *         applicationDao.update(application);   // UPDATE adoption_application ...
 *         animalDao.update(animal);             // UPDATE animal SET status = 'Adopted' ...
 *         return null;
 *     });
 *
 * Either every change is saved (COMMIT) or, after any error, none is (ROLLBACK).
 * The DAOs do not need to know: while the work runs, DBConnection.getConnection()
 * hands them the transaction's connection.
 *
 * Without db.properties (in-memory sample data) the work simply runs.
 */
public final class Transaction {

    /** The work of a transaction. */
    @FunctionalInterface
    public interface Work<R> {
        R run() throws SQLException;
    }

    private Transaction() {
    }

    public static <R> R run(Work<R> work) throws SQLException {
        if (!DBConnection.isConfigured() || DBConnection.inTransaction()) {
            return work.run();              // in-memory data, or already inside a transaction
        }
        try (Connection con = DBConnection.openConnection()) {
            con.setAutoCommit(false);
            DBConnection.setTransaction(con);
            try {
                R result = work.run();
                con.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            } finally {
                DBConnection.setTransaction(null);
                con.setAutoCommit(true);
            }
        }
    }

    /** The same connection, except that close() does nothing. */
    static Connection notClosing(Connection con) {
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                    if (method.getName().equals("close")) {
                        return null;
                    }
                    if (method.getName().equals("isClosed")) {
                        return con.isClosed();
                    }
                    try {
                        return method.invoke(con, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }
}
