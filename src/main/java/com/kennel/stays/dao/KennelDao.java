package com.kennel.stays.dao;

import com.kennel.stays.model.Kennel;
import com.kennel.stays.model.KennelOption;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** SQL for the Kennels table. Every method receives the Connection from the service. */
public class KennelDao {

    private static final String SELECT =
            "SELECT kennel_id, capacity, daily_charge, other_details FROM Kennels";

    public List<Kennel> findAll(Connection conn) throws SQLException {
        List<Kennel> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SELECT + " ORDER BY kennel_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    /** forUpdate = true locks the kennel row until the end of the transaction. */
    public Optional<Kennel> findById(Connection conn, int kennelId, boolean forUpdate) throws SQLException {
        String sql = SELECT + " WHERE kennel_id = ?" + (forUpdate ? " FOR UPDATE" : "");
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kennelId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public int insert(Connection conn, Kennel k) throws SQLException {
        String sql = "INSERT INTO Kennels (capacity, daily_charge, other_details) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, new String[] {"kennel_id"})) {
            ps.setInt(1, k.capacity());
            ps.setBigDecimal(2, k.dailyCharge());
            JdbcUtil.set(ps, 3, k.otherDetails(), Types.VARCHAR);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public int update(Connection conn, Kennel k) throws SQLException {
        String sql = "UPDATE Kennels SET capacity = ?, daily_charge = ?, other_details = ? WHERE kennel_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, k.capacity());
            ps.setBigDecimal(2, k.dailyCharge());
            JdbcUtil.set(ps, 3, k.otherDetails(), Types.VARCHAR);
            ps.setInt(4, k.kennelId());
            return ps.executeUpdate();
        }
    }

    public int delete(Connection conn, int kennelId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Kennels WHERE kennel_id = ?")) {
            ps.setInt(1, kennelId);
            return ps.executeUpdate();
        }
    }

    /** Number of stays without date_to in this kennel (places currently taken). */
    public int countOpenStays(Connection conn, int kennelId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Dogs_in_Kennels WHERE kennel_id = ? AND date_to IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kennelId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Kennels with their current occupation, for the assign combo. */
    public List<KennelOption> findOptions(Connection conn) throws SQLException {
        String sql = """
                SELECT k.kennel_id, k.capacity, k.daily_charge, COUNT(dk.dog_id) AS open_stays
                FROM Kennels k
                LEFT JOIN Dogs_in_Kennels dk ON dk.kennel_id = k.kennel_id AND dk.date_to IS NULL
                GROUP BY k.kennel_id, k.capacity, k.daily_charge
                ORDER BY k.kennel_id
                """;
        List<KennelOption> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new KennelOption(rs.getInt("kennel_id"), rs.getInt("capacity"),
                        rs.getBigDecimal("daily_charge"), rs.getInt("open_stays")));
            }
        }
        return list;
    }

    private Kennel map(ResultSet rs) throws SQLException {
        return new Kennel(rs.getInt("kennel_id"), rs.getInt("capacity"),
                rs.getBigDecimal("daily_charge"), rs.getString("other_details"));
    }
}
