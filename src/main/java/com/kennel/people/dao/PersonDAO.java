package com.kennel.people.dao;

import com.kennel.common.DBConnection;
import com.kennel.people.model.Person;
import com.kennel.people.model.PersonType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonDAO {
    public List<PersonType> findAllPersonTypes() throws SQLException {
        String sql = "SELECT people_type_code, people_type_description " +
                "FROM Types_of_People ORDER BY people_type_description";

        List<PersonType> list = new ArrayList<>();

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ){
            while (rs.next()) {
                list.add(new PersonType(
                   rs.getString("people_type_code"),
                   rs.getString("people_type_description")
                ));
            }
        }
        return list;
    }

    public List<Person> findAll() throws SQLException {
        String sql = "SELECT p.person_id, p.people_type_code, t.people_type_description, " +
        "p.first_name, p.last_name, p.street, p.city, p.state, p.zip_code, " +
        "p.email_address, p.home_phone, p.cell_number, p.other_details " +
        "FROM People p " +
        "JOIN Types_of_People t ON p.people_type_code = t.people_type_code " +
        "ORDER BY p.person_id";

        List<Person> list = new ArrayList<>();

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ){
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Person> findByTypeCode(String typeCode) throws SQLException {
        String sql = "SELECT p.person_id, p.people_type_code, t.people_type_description, " +
                "p.first_name, p.last_name, p.street, p.city, p.state, p.zip_code, " +
                "p.email_address, p.home_phone, p.cell_number, p.other_details " +
                "FROM People p " +
                "JOIN Types_of_People t ON p.people_type_code = t.people_type_code " +
                "WHERE p.people_type_code = ? " +
                "ORDER BY p.first_name, p.last_name";

        List<Person> list = new ArrayList<>();

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ){
            ps.setString(1, typeCode);
            try (ResultSet rs = ps.executeQuery()){
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean emailExists(String email, Integer excludePersonId) throws SQLException {
        if (email == null || email.isBlank()) {
            return false;
        }

        String sql = excludePersonId == null
                ? "SELECT 1 FROM People WHERE LOWER(email_address) = LOWER(?)"
                : "SELECT 1 FROM People WHERE LOWER(email_address) = LOWER(?) AND person_id <> ?";

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ){
            ps.setString(1, email.trim());
            if (excludePersonId != null) {
                ps.setInt(2, excludePersonId);
            }
            try (ResultSet rs = ps.executeQuery()){
                return rs.next();
            }
        }
    }

    public int insert(Person p) throws SQLException {
        String sql = "INSERT INTO People (people_type_code, first_name, last_name, street, city, " +
                "state, zip_code, email_address, home_phone, cell_number, other_details) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ){
            bindPerson(ps, p);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()){
                if (keys.next()) {
                    int id = keys.getInt(1);
                    p.setPersonId(id);
                    return id;
                }
            }
        }
        throw new SQLException("No se pudo recuperar el person_id generado.");
    }

    public void update(Person p) throws SQLException {
        String sql = "UPDATE People SET people_type_code = ?, first_name = ?, last_name = ?, " +
                "street = ?, city = ?, state = ?, zip_code = ?, email_address = ?, " +
                "home_phone = ?, cell_number = ?, other_details = ? " +
                "WHERE person_id = ?";

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ){
            bindPerson(ps, p);
            ps.setInt(12, p.getPersonId());
            ps.executeUpdate();
        }
    }

    public void delete(int personId) throws SQLException {
        String sql = "DELETE FROM People WHERE person_id = ?";

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ){
            ps.setInt(1, personId);
            ps.executeUpdate();
        }
    }

    private void bindPerson(PreparedStatement ps, Person p) throws SQLException {
        ps.setString(1, p.getPeopleTypeCode());
        ps.setString(2, p.getFirstName());
        ps.setString(3, p.getLastName());
        ps.setString(4, emptyToNull(p.getStreet()));
        ps.setString(5, emptyToNull(p.getCity()));
        ps.setString(6, emptyToNull(p.getState()));
        ps.setString(7, emptyToNull(p.getZipCode()));
        ps.setString(8, emptyToNull(p.getEmailAddress()));
        ps.setString(9, emptyToNull(p.getHomePhone()));
        ps.setString(10, emptyToNull(p.getCellNumber()));
        ps.setString(11, emptyToNull(p.getOtherDetails()));
    }

    private String emptyToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private Person mapRow(ResultSet rs) throws SQLException {
        Person p = new Person();
        p.setPersonId(rs.getInt("person_id"));
        p.setPeopleTypeCode(rs.getString("people_type_code"));
        p.setPeopleTypeDescription(rs.getString("people_type_description"));
        p.setFirstName(rs.getString("first_name"));
        p.setLastName(rs.getString("last_name"));
        p.setStreet(rs.getString("street"));
        p.setCity(rs.getString("city"));
        p.setState(rs.getString("state"));
        p.setZipCode(rs.getString("zip_code"));
        p.setEmailAddress(rs.getString("email_address"));
        p.setHomePhone(rs.getString("home_phone"));
        p.setCellNumber(rs.getString("cell_number"));
        p.setOtherDetails(rs.getString("other_details"));

        return p;
    }
}
