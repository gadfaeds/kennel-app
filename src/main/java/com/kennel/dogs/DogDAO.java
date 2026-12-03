package com.kennel.dogs;

import com.kennel.common.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO = Data Access Object. This is the ONLY class of the Dogs module that writes SQL.
 */
public class DogDAO {

    /** Simple pair (code, label) used to fill combo boxes. The combo shows the label. */
    public record Option(String code, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    // ---------------------------------------------------------------- READ

    /** Returns all dogs, with breed and size names already joined. */
    public List<Dog> findAll() throws SQLException {
        String sql = "SELECT d.dog_id, d.breed_code, b.breed_name, d.person_id, d.size_code, "
                + "s.size_description, d.abandoned_yn, d.name, d.age, d.date_of_birth, d.gender, "
                + "d.weight, d.date_arrived, d.date_adopted, d.date_departed, d.selling_price, "
                + "d.other_details "
                + "FROM Dogs d "
                + "JOIN Breeds b ON b.breed_code = d.breed_code "
                + "JOIN Sizes s ON s.size_code = d.size_code "
                + "ORDER BY d.dog_id";

        List<Dog> dogs = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                dogs.add(mapRow(rs));
            }
        }
        return dogs;
    }

    /** Breeds for the combo box. */
    public List<Option> findBreeds() throws SQLException {
        return findOptions("SELECT breed_code AS code, breed_name AS label FROM Breeds ORDER BY breed_name");
    }

    /** Sizes for the combo box. */
    public List<Option> findSizes() throws SQLException {
        return findOptions("SELECT size_code AS code, size_description AS label FROM Sizes ORDER BY size_description");
    }

    /** People for the owner combo box (this module runs its own query, it does not depend on other modules). */
    public List<Option> findPeople() throws SQLException {
        return findOptions("SELECT CAST(person_id AS VARCHAR) AS code, first_name || ' ' || last_name AS label "
                + "FROM People ORDER BY first_name, last_name");
    }

    private List<Option> findOptions(String sql) throws SQLException {
        List<Option> options = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                options.add(new Option(rs.getString("code"), rs.getString("label")));
            }
        }
        return options;
    }

    // -------------------------------------------------------------- CREATE

    /** Inserts a new dog and puts the generated dog_id back into the object. */
    public void insert(Dog dog) throws SQLException {
        String sql = "INSERT INTO Dogs (breed_code, person_id, size_code, abandoned_yn, name, age, "
                + "date_of_birth, gender, weight, date_arrived, date_adopted, date_departed, "
                + "selling_price, other_details) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillStatement(ps, dog);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    dog.setDogId(keys.getInt("dog_id"));
                }
            }
        }
    }

    // -------------------------------------------------------------- UPDATE

    /** Updates the dog that has the same dog_id. */
    public void update(Dog dog) throws SQLException {
        String sql = "UPDATE Dogs SET breed_code = ?, person_id = ?, size_code = ?, abandoned_yn = ?, "
                + "name = ?, age = ?, date_of_birth = ?, gender = ?, weight = ?, date_arrived = ?, "
                + "date_adopted = ?, date_departed = ?, selling_price = ?, other_details = ? "
                + "WHERE dog_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fillStatement(ps, dog);
            ps.setInt(15, dog.getDogId());      // the WHERE parameter
            ps.executeUpdate();
        }
    }

    // -------------------------------------------------------------- DELETE

    /** Deletes a dog. Throws SQLException (state 23503) if the dog has related records. */
    public void delete(int dogId) throws SQLException {
        String sql = "DELETE FROM Dogs WHERE dog_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, dogId);
            ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------- HELPERS

    /** Fills the first 14 parameters, shared by INSERT and UPDATE (same column order). */
    private void fillStatement(PreparedStatement ps, Dog dog) throws SQLException {
        ps.setString(1, dog.getBreedCode());
        setInt(ps, 2, dog.getPersonId());
        ps.setString(3, dog.getSizeCode());
        ps.setString(4, dog.getAbandonedYn());
        ps.setString(5, dog.getName());
        setInt(ps, 6, dog.getAge());
        setDate(ps, 7, dog.getDateOfBirth());
        setText(ps, 8, dog.getGender());
        setDecimal(ps, 9, dog.getWeight());
        setDate(ps, 10, dog.getDateArrived());
        setDate(ps, 11, dog.getDateAdopted());
        setDate(ps, 12, dog.getDateDeparted());
        setDecimal(ps, 13, dog.getSellingPrice());
        setText(ps, 14, dog.getOtherDetails());
    }

    /** Converts one row of the ResultSet into a Dog object. */
    private Dog mapRow(ResultSet rs) throws SQLException {
        Dog dog = new Dog();
        dog.setDogId(rs.getInt("dog_id"));
        dog.setBreedCode(rs.getString("breed_code"));
        dog.setBreedName(rs.getString("breed_name"));

        int personId = rs.getInt("person_id");
        dog.setPersonId(rs.wasNull() ? null : personId);

        dog.setSizeCode(rs.getString("size_code"));
        dog.setSizeName(rs.getString("size_description"));
        dog.setAbandonedYn(rs.getString("abandoned_yn"));
        dog.setName(rs.getString("name"));

        int age = rs.getInt("age");
        dog.setAge(rs.wasNull() ? null : age);

        dog.setDateOfBirth(toLocalDate(rs.getDate("date_of_birth")));
        dog.setGender(rs.getString("gender"));
        dog.setWeight(rs.getBigDecimal("weight"));
        dog.setDateArrived(toLocalDate(rs.getDate("date_arrived")));
        dog.setDateAdopted(toLocalDate(rs.getDate("date_adopted")));
        dog.setDateDeparted(toLocalDate(rs.getDate("date_departed")));
        dog.setSellingPrice(rs.getBigDecimal("selling_price"));
        dog.setOtherDetails(rs.getString("other_details"));
        return dog;
    }

    private static LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private static void setInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    private static void setDecimal(PreparedStatement ps, int index, BigDecimal value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.NUMERIC);
        } else {
            ps.setBigDecimal(index, value);
        }
    }

    private static void setDate(PreparedStatement ps, int index, LocalDate value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(value));
        }
    }

    /** Empty text is saved as NULL. */
    private static void setText(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }
}
