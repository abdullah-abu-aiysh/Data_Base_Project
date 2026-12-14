package com.animalrescue.dao;

import com.animalrescue.model.AppUser;
import java.util.Arrays;

/**
 * TEMPORARY login with one built-in test account, until the JDBC UserDao exists.
 * The test account is listed in README.md. Remove this class afterwards.
 */
class InMemoryUserDao implements UserDao {

    private static final String TEST_USERNAME = "admin";
    private static final char[] TEST_PASSWORD = "admin123".toCharArray();

    @Override
    public AppUser login(String username, char[] password) {
        if (TEST_USERNAME.equals(username) && Arrays.equals(TEST_PASSWORD, password)) {
            return new AppUser(1, TEST_USERNAME, "مدير النظام", "Admin");
        }
        return null;
    }
}
