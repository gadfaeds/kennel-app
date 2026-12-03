package com.kennel.app;

import com.kennel.common.DBConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

// Quick check that the app can talk to the database
public class ConnectionCheck {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Dogs")) {
            rs.next();
            System.out.println("Connected. Dogs in database: " + rs.getInt(1));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
