package com.animalrescue.dao;

import com.animalrescue.db.DBConnection;
import com.animalrescue.model.AppUser;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Login against the "app_user" table (db-notes/app_user.sql).
 * The password is checked inside PostgreSQL with pgcrypto's crypt(),
 * so the program never reads or compares a stored password.
 */
public class AppUserDAO implements UserDao {

    @Override
    public AppUser login(String username, char[] password) throws SQLException {
        String sql = "SELECT user_id, username, full_name, role FROM app_user"
                + " WHERE username = ? AND password_hash = crypt(?, password_hash)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, new String(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new AppUser(rs.getInt("user_id"), rs.getString("username"),
                        rs.getString("full_name"), rs.getString("role"));
            }
        }
    }
}
