package com.animalrescue.dao;

import com.animalrescue.model.AppUser;
import java.sql.SQLException;

/**
 * Login contract. The database team implements it with JDBC against the
 * app_user table (see db-notes/app_user.sql) and returns it from DaoFactory.
 */
public interface UserDao {

    /**
     * Checks a username and password.
     *
     * @return the user, or null when the username or password is wrong
     */
    AppUser login(String username, char[] password) throws SQLException;
}
