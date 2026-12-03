package com.kennel.stays.dao;

import com.kennel.stays.model.DogOption;
import com.kennel.stays.model.Stay;
import com.kennel.stays.model.StayKey;
import com.kennel.stays.model.StayRow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** SQL for Dogs_in_Kennels. Every method receives the Connection from the service. */
public class StayDao {

    /** Stays with dog name, total paid and balance (balance is NULL while amount_due is NULL). */
    private static final String ROW_SQL = """
            SELECT dk.dog_id, d.name AS dog_name, dk.kennel_id, dk.date_from, dk.date_to, dk.amount_due,
                   COALESCE(p.paid, 0) AS paid,
                   CASE WHEN dk.amount_due IS NULL THEN NULL
                        ELSE dk.amount_due - COALESCE(p.paid, 0) END AS balance,
                   dk.comments
            FROM Dogs_in_Kennels dk
            JOIN Dogs d ON d.dog_id = dk.dog_id
            LEFT JOIN (SELECT dog_id, kennel_id, date_from, SUM(payment_amount) AS paid
                       FROM Payments
                       GROUP BY dog_id, kennel_id, date_from) p
                   ON p.dog_id = dk.dog_id AND p.kennel_id = dk.kennel_id AND p.date_from = dk.date_from
            """;

    public List<StayRow> findAllRows(Connection conn) throws SQLException {
        return queryRows(conn, ROW_SQL + " ORDER BY dk.date_from DESC, dk.dog_id");
    }

    /** Report 2: only stays with an amount due and a balance greater than 0. */
    public List<StayRow> findPendingRows(Connection conn) throws SQLException {
        return queryRows(conn, ROW_SQL
                + " WHERE dk.amount_due IS NOT NULL AND dk.amount_due - COALESCE(p.paid, 0) > 0"
                + " ORDER BY dk.date_from, dk.dog_id");
    }

    /** forUpdate = true locks the stay row until the end of the transaction. */
    public Optional<Stay> findByKey(Connection conn, StayKey key, boolean forUpdate) throws SQLException {
        String sql = "SELECT dog_id, kennel_id, date_from, date_to, amount_due, comments FROM Dogs_in_Kennels "
                + "WHERE dog_id = ? AND kennel_id = ? AND date_from = ?" + (forUpdate ? " FOR UPDATE" : "");
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            JdbcUtil.bindKey(ps, 1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Stay(rs.getInt("dog_id"), rs.getInt("kennel_id"),
                        rs.getObject("date_from", LocalDate.class), rs.getObject("date_to", LocalDate.class),
                        rs.getBigDecimal("amount_due"), rs.getString("comments")));
            }
        }
    }

    public void insert(Connection conn, Stay s) throws SQLException {
        String sql = "INSERT INTO Dogs_in_Kennels (dog_id, kennel_id, date_from, date_to, amount_due, comments) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            JdbcUtil.bindKey(ps, 1, s.key());
            JdbcUtil.set(ps, 4, s.dateTo(), Types.DATE);
            JdbcUtil.set(ps, 5, s.amountDue(), Types.NUMERIC);
            JdbcUtil.set(ps, 6, s.comments(), Types.VARCHAR);
            ps.executeUpdate();
        }
    }

    /** Only date_to, amount_due and comments can change; the key never does. */
    public int update(Connection conn, Stay s) throws SQLException {
        String sql = "UPDATE Dogs_in_Kennels SET date_to = ?, amount_due = ?, comments = ? "
                + "WHERE dog_id = ? AND kennel_id = ? AND date_from = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            JdbcUtil.set(ps, 1, s.dateTo(), Types.DATE);
            JdbcUtil.set(ps, 2, s.amountDue(), Types.NUMERIC);
            JdbcUtil.set(ps, 3, s.comments(), Types.VARCHAR);
            JdbcUtil.bindKey(ps, 4, s.key());
            return ps.executeUpdate();
        }
    }

    public int delete(Connection conn, StayKey key) throws SQLException {
        String sql = "DELETE FROM Dogs_in_Kennels WHERE dog_id = ? AND kennel_id = ? AND date_from = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            JdbcUtil.bindKey(ps, 1, key);
            return ps.executeUpdate();
        }
    }

    /** Open stays of a dog. 'ignore' (nullable) leaves one stay out of the count. */
    public int countOpenForDog(Connection conn, int dogId, StayKey ignore) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Dogs_in_Kennels WHERE dog_id = ? AND date_to IS NULL"
                + (ignore == null ? "" : " AND NOT (kennel_id = ? AND date_from = ?)");
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, dogId);
            if (ignore != null) {
                ps.setInt(2, ignore.kennelId());
                ps.setObject(3, ignore.dateFrom(), Types.DATE);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Locks the dog row (so two assignments of the same dog cannot run together). False if it does not exist. */
    public boolean lockDog(Connection conn, int dogId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM Dogs WHERE dog_id = ? FOR UPDATE")) {
            ps.setInt(1, dogId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<DogOption> findDogOptions(Connection conn) throws SQLException {
        List<DogOption> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT dog_id, name FROM Dogs ORDER BY name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new DogOption(rs.getInt("dog_id"), rs.getString("name")));
            }
        }
        return list;
    }

    private List<StayRow> queryRows(Connection conn, String sql) throws SQLException {
        List<StayRow> rows = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new StayRow(rs.getInt("dog_id"), rs.getString("dog_name"), rs.getInt("kennel_id"),
                        rs.getObject("date_from", LocalDate.class), rs.getObject("date_to", LocalDate.class),
                        rs.getBigDecimal("amount_due"), rs.getBigDecimal("paid"), rs.getBigDecimal("balance"),
                        rs.getString("comments")));
            }
        }
        return rows;
    }
}
