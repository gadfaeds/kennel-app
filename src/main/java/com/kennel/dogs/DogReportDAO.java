package com.kennel.dogs;

import com.kennel.common.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * SQL for the report "Dogs available for adoption".
 * A dog is available when it was abandoned (it has no owner), was not adopted yet
 * and has not left the kennel.
 */
public class DogReportDAO {

    /**
     * @param breedCode filter by breed, or null for all breeds
     * @param sizeCode  filter by size, or null for all sizes
     */
    public List<Dog> findAvailable(String breedCode, String sizeCode) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT d.dog_id, d.name, b.breed_name, s.size_description, d.gender, d.age, "
                        + "d.weight, d.date_arrived "
                        + "FROM Dogs d "
                        + "JOIN Breeds b ON b.breed_code = d.breed_code "
                        + "JOIN Sizes s ON s.size_code = d.size_code "
                        + "WHERE d.date_adopted IS NULL AND d.date_departed IS NULL "
                        + "AND d.abandoned_yn = 'Y'");

        // Filters are added only when the user chose one
        List<String> params = new ArrayList<>();
        if (breedCode != null) {
            sql.append(" AND d.breed_code = ?");
            params.add(breedCode);
        }
        if (sizeCode != null) {
            sql.append(" AND d.size_code = ?");
            params.add(sizeCode);
        }
        sql.append(" ORDER BY d.date_arrived, d.dog_id");

        List<Dog> dogs = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Dog dog = new Dog();
                    dog.setDogId(rs.getInt("dog_id"));
                    dog.setName(rs.getString("name"));
                    dog.setBreedName(rs.getString("breed_name"));
                    dog.setSizeName(rs.getString("size_description"));
                    dog.setGender(rs.getString("gender"));
                    int age = rs.getInt("age");
                    dog.setAge(rs.wasNull() ? null : age);
                    dog.setWeight(rs.getBigDecimal("weight"));
                    Date arrived = rs.getDate("date_arrived");
                    dog.setDateArrived(arrived == null ? null : arrived.toLocalDate());
                    dogs.add(dog);
                }
            }
        }
        return dogs;
    }
}
