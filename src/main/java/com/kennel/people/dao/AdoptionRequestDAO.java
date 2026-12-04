package com.kennel.people.dao;

import com.kennel.common.DBConnection;
import com.kennel.people.model.AdoptionReportRow;
import com.kennel.people.model.AdoptionRequest;
import com.kennel.people.model.DogOption;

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

public class AdoptionRequestDAO {

    private static final String BASE_SELECT =
            "SELECT ar.request_id, ar.dog_id, d.name AS dog_name, " +
            "ar.person_id, (p.first_name || ' ' || p.last_name) AS applicant_name, " +
            "ar.request_date, ar.request_status, ar.reviewed_by, " +
            "(rev.first_name || ' ' || rev.last_name) AS reviewer_name, " +
            "ar.review_date, ar.comments " +
            "FROM Adoption_Requests ar " +
            "JOIN Dogs d ON ar.dog_id = d.dog_id " +
            "JOIN People p ON ar.person_id = p.person_id " +
            "LEFT JOIN People rev ON ar.reviewed_by = rev.person_id ";

    public List<AdoptionRequest> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY ar.request_id DESC";

        List<AdoptionRequest> list = new ArrayList<>();

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
        ){
            while (rs.next()) {
                list.add(mapRequest(rs));
            }
        }
        return list;
    }

    public List<AdoptionRequest> findByStatus(String status) throws SQLException {
        String sql = BASE_SELECT + "WHERE ar.request_status = ? ORDER BY ar.request_date ASC, ar.request_id ASC";

        List<AdoptionRequest> list = new ArrayList<>();

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
        ){
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery();){
                while (rs.next()) {
                    list.add(mapRequest(rs));
                }
            }
        }
        return list;
    }

    public List<DogOption> findAllDogsForSelection() throws SQLException {
        String sql = "SELECT dog_id, name, (date_adopted IS NULL AND date_departed IS NULL) AS available " +
                "FROM Dogs ORDER BY name, dog_id";

        List<DogOption> list = new ArrayList<>();

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
        ){
            while (rs.next()) {
                list.add(new DogOption(
                    rs.getInt("dog_id"),
                    rs.getString("name"),
                    rs.getBoolean("available")
                ));
            }
        }
        return list;
    }

    public int insert(AdoptionRequest req) throws SQLException {
        String sql = "INSERT INTO Adoption_Requests " +
                "(dog_id, person_id, request_date, request_status, reviewed_by, review_date, comments) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ){
            bindRequest(ps, req);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()){
                if (keys.next()) {
                    int id = keys.getInt(1);
                    req.setRequestId(id);
                    return id;
                }
            }
        }
        throw new SQLException("No se pudo recuperar el request_id generado.");
    }

    public void update(AdoptionRequest req) throws SQLException {
        String sql = "UPDATE Adoption_Requests SET dog_id = ?, person_id = ?, request_date = ?, " +
                "request_status = ?, reviewed_by = ?, review_date = ?, comments = ? " +
                "WHERE request_id = ?";

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
        ){
            bindRequest(ps, req);
            ps.setInt(8, req.getRequestId());
            ps.executeUpdate();
        }
    }

    public void delete(int requestId) throws SQLException {
        String sql = "DELETE FROM Adoption_Requests WHERE request_id = ?";

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
        ){
            ps.setInt(1, requestId);
            ps.executeUpdate();
        }
    }


    public AdoptionRequest findByIdForUpdate(Connection conn, int requestId) throws SQLException {
        String sql = "SELECT request_id, dog_id, person_id, request_date, request_status, " +
                "reviewed_by, review_date, comments " +
                "FROM Adoption_Requests WHERE request_id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, requestId);

            try (ResultSet rs = ps.executeQuery()){
                if (!rs.next()) {
                    return null;
                }

                AdoptionRequest req = new AdoptionRequest();
                req.setRequestId(rs.getInt("request_id"));
                req.setDogId(rs.getInt("dog_id"));
                req.setPersonId(rs.getInt("person_id"));
                Date reqDate = rs.getDate("request_date");
                req.setRequestDate(reqDate != null ? reqDate.toLocalDate() : null);
                req.setRequestStatus(rs.getString("request_status"));
                int revBy = rs.getInt("reviewed_by");
                req.setReviewedBy(rs.wasNull() ? null : revBy);
                Date revDate = rs.getDate("review_date");
                req.setReviewDate(revDate != null ? revDate.toLocalDate() : null);
                req.setComments(rs.getString("comments"));
                return req;
            }
        }
    }

    public boolean isDogAvailableForUpdate(Connection conn, int dogId) throws SQLException {
        String sql = "SELECT date_adopted, date_departed FROM Dogs WHERE dog_id = ? FOR UPDATE";

        try (PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, dogId);

            try (ResultSet rs = ps.executeQuery()){
                if (!rs.next()) {
                    throw new SQLException("No se encontró al perro con el ID: " + dogId);
                }
                return rs.getDate("date_adopted") == null && rs.getDate("date_departed") == null;
            }
        }
    }

    public void approveRequest(Connection conn, int requestId, int reviewedBy, LocalDate reviewDate) throws SQLException {
        String sql = "UPDATE Adoption_Requests " +
                "SET request_status = 'Approved', reviewed_by = ?, review_date = ? " +
                "WHERE request_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql);){
            ps.setInt(1, reviewedBy);
            ps.setDate(2, Date.valueOf(reviewDate));
            ps.setInt(3, requestId);

            int update = ps.executeUpdate();

            if (update == 0) {
                throw new SQLException("No se pudo aprobar la solicitud con ID: " + requestId);
            }
        }
    }

    public void markDogAdopted(Connection conn, int dogId, int adopterPersonId, LocalDate adoptionDate) throws SQLException {
        String sql = "UPDATE Dogs SET date_adopted = ?, person_id = ? WHERE dog_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(adoptionDate));
            ps.setInt(2, adopterPersonId);
            ps.setInt(3, dogId);
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new SQLException("No se pudo actualizar la fecha de adopción para el ID del perro: " + dogId);
            }
        }
    }

    public int rejectOtherPendingRequestsForDog(Connection conn, int dogId, int approvedRequestId,
                                                int reviewedBy, LocalDate reviewDate) throws SQLException {
        String sql = "UPDATE Adoption_Requests " +
                "SET request_status = 'Rejected', reviewed_by = ?, review_date = ?, " +
                "comments = COALESCE(comments || ' | ', '') || 'Auto-rejected: dog adopted by another applicant' " +
                "WHERE dog_id = ? AND request_id <> ? AND request_status = 'Pending'";

        try (PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, reviewedBy);
            ps.setDate(2, Date.valueOf(reviewDate));
            ps.setInt(3, dogId);
            ps.setInt(4, approvedRequestId);
            return ps.executeUpdate();
        }
    }

    public List<AdoptionReportRow> getAdoptionReportByStatus(String statusFilter) throws SQLException {
        boolean allStatuses = (statusFilter == null || statusFilter.isBlank() || "ALL".equalsIgnoreCase(statusFilter));
        String sql = "SELECT ar.request_id, d.name AS dog_name, " +
                "(p.first_name || ' ' || p.last_name) AS applicant_name, " +
                "ar.request_date, ar.request_status, " +
                "COALESCE(rev.first_name || ' ' || rev.last_name, '-') AS reviewer_name, " +
                "ar.review_date " +
                "FROM Adoption_Requests ar " +
                "JOIN Dogs d ON ar.dog_id = d.dog_id " +
                "JOIN People p ON ar.person_id = p.person_id " +
                "LEFT JOIN People rev ON ar.reviewed_by = rev.person_id " +
                (allStatuses ? "" : "WHERE ar.request_status = ? ") +
                "ORDER BY ar.request_date DESC, ar.request_id DESC";

        List<AdoptionReportRow> rows = new ArrayList<>();

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
        ){
            if (!allStatuses) {
                ps.setString(1, statusFilter);
            }
            try (ResultSet rs = ps.executeQuery()){
            while (rs.next()) {
                    Date reqDate = rs.getDate("request_date");
                    Date revDate = rs.getDate("review_date");
                    rows.add(new AdoptionReportRow(
                            rs.getInt("request_id"),
                            rs.getString("dog_name"),
                            rs.getString("applicant_name"),
                            reqDate != null ? reqDate.toLocalDate() : null,
                            rs.getString("request_status"),
                            rs.getString("reviewer_name"),
                            revDate != null ? revDate.toLocalDate() : null
                    ));
            }
            }
        }
        return  rows;
    }

    private void bindRequest(PreparedStatement ps, AdoptionRequest req) throws SQLException {
        ps.setInt(1, req.getDogId());
        ps.setInt(2, req.getPersonId());
        ps.setDate(3, Date.valueOf(req.getRequestDate()));
        ps.setString(4, req.getRequestStatus());

        if (req.getReviewedBy() != null) {
            ps.setInt(5, req.getReviewedBy());
        } else {
            ps.setNull(5, Types.INTEGER);
        }
        if (req.getReviewDate() != null) {
            ps.setDate(6, Date.valueOf(req.getReviewDate()));
        } else {
            ps.setNull(6, Types.DATE);
        }
        if (req.getComments() != null && !req.getComments().isBlank()) {
            ps.setString(7, req.getComments().trim());
        } else {
            ps.setNull(7, Types.VARCHAR);
        }
    }

    private AdoptionRequest mapRequest(ResultSet rs) throws SQLException {
        AdoptionRequest r = new AdoptionRequest();
        r.setRequestId(rs.getInt("request_id"));
        r.setDogId(rs.getInt("dog_id"));
        r.setDogName(rs.getString("dog_name"));
        r.setPersonId(rs.getInt("person_id"));
        r.setApplicantName(rs.getString("applicant_name"));
        Date reqDate = rs.getDate("request_date");
        r.setRequestDate(reqDate != null ? reqDate.toLocalDate() : null);
        r.setRequestStatus(rs.getString("request_status"));
        int revBy = rs.getInt("reviewed_by");
        r.setReviewedBy(rs.wasNull() ? null : revBy);
        r.setReviewerName(rs.getString("reviewer_name"));
        Date revDate = rs.getDate("review_date");
        r.setReviewDate(revDate != null ? revDate.toLocalDate() : null);
        r.setComments(rs.getString("comments"));

        return r;
    }
}
