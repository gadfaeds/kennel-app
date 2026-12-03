package com.kennel.app;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.HexFormat;

/**
 * Login logic. Passwords are never stored or compared as plain text:
 * the typed password is converted to a SHA-256 hash and compared with password_hash.
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    /** Returns the logged user, or null if the username or password is wrong (or the account is disabled). */
    public LoggedUser login(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        return userDAO.findActiveUser(username.trim(), hash(password));
    }

    /** SHA-256 in lowercase hexadecimal (the same format the SQL script used). */
    static String hash(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
