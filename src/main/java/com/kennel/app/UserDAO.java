package com.kennel.app;

import com.kennel.common.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** SQL for the login. */
public class UserDAO {

    /**
     * Looks for an ACTIVE user with that username and password hash.
     * Returns null if there is no match.
     */
    public LoggedUser findActiveUser(String username, String passwordHash) throws SQLException {
        String sql = "SELECT u.user_id, u.username, r.role_name "
                + "FROM Users u JOIN Roles r ON r.role_id = u.role_id "
                + "WHERE u.username = ? AND u.password_hash = ? AND u.is_active = TRUE";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new LoggedUser(rs.getInt("user_id"), rs.getString("username"),
                            rs.getString("role_name"));
                }
            }
        }
        return null;
    }
}
