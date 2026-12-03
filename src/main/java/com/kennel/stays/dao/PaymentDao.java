package com.kennel.stays.dao;

import com.kennel.stays.model.Payment;
import com.kennel.stays.model.StayKey;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

/** SQL for the Payments table. Every method receives the Connection from the service. */
public class PaymentDao {

    /** Total already paid for one stay (0 if none). */
    public BigDecimal sumForStay(Connection conn, StayKey key) throws SQLException {
        String sql = "SELECT COALESCE(SUM(payment_amount), 0) FROM Payments "
                + "WHERE dog_id = ? AND kennel_id = ? AND date_from = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            JdbcUtil.bindKey(ps, 1, key);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    /** Inserts the payment and returns the generated payment_id. */
    public int insert(Connection conn, Payment p) throws SQLException {
        String sql = "INSERT INTO Payments (dog_id, kennel_id, date_from, payment_date, payment_amount, "
                + "payment_method, reference, comments) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, new String[] {"payment_id"})) {
            JdbcUtil.bindKey(ps, 1, p.stay());
            ps.setObject(4, p.paymentDate(), Types.DATE);
            ps.setBigDecimal(5, p.amount());
            JdbcUtil.set(ps, 6, p.method(), Types.VARCHAR);
            JdbcUtil.set(ps, 7, p.reference(), Types.VARCHAR);
            JdbcUtil.set(ps, 8, p.comments(), Types.VARCHAR);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }
}