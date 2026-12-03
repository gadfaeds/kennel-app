package com.kennel.stays.dao;

import com.kennel.stays.model.StayKey;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

/** Small JDBC helpers shared by the DAOs of this module. */
final class JdbcUtil {

    private JdbcUtil() {
    }

    static void set(PreparedStatement ps, int index, Object value, int sqlType) throws SQLException {
        if (value == null) {
            ps.setNull(index, sqlType);
        } else {
            ps.setObject(index, value, sqlType);
        }
    }

    /** Binds dog_id, kennel_id and date_from starting at parameter 'start'. */
    static void bindKey(PreparedStatement ps, int start, StayKey key) throws SQLException {
        ps.setInt(start, key.dogId());
        ps.setInt(start + 1, key.kennelId());
        ps.setObject(start + 2, key.dateFrom(), Types.DATE);
    }
}