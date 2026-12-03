package com.kennel.stays.service;

import com.kennel.common.Tx;
import com.kennel.stays.dao.KennelDao;
import com.kennel.stays.model.Kennel;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/** Rules and transactions for kennels. */
public class KennelService {

    private final KennelDao dao = new KennelDao();

    public List<Kennel> listAll() throws SQLException {
        return Tx.run(dao::findAll);
    }

    public int create(Kennel kennel) throws SQLException {
        validate(kennel);
        return Tx.run(conn -> dao.insert(conn, kennel));
    }

    public void update(Kennel kennel) throws SQLException {
        if (kennel.kennelId() == null) {
            throw new IllegalArgumentException("The kennel has no id.");
        }
        validate(kennel);
        Tx.run(conn -> {
            if (dao.findById(conn, kennel.kennelId(), true).isEmpty()) {   // locks the kennel
                throw new IllegalArgumentException("The kennel no longer exists.");
            }
            int open = dao.countOpenStays(conn, kennel.kennelId());
            if (kennel.capacity() < open) {
                throw new IllegalStateException("Capacity cannot be lower than the " + open
                        + " dogs currently in this kennel.");
            }
            dao.update(conn, kennel);
            return null;
        });
    }

    public void delete(int kennelId) throws SQLException {
        try {
            int deleted = Tx.run(conn -> dao.delete(conn, kennelId));
            if (deleted == 0) {
                throw new IllegalArgumentException("The kennel no longer exists.");
            }
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) { // foreign key violation
                throw new IllegalStateException("Cannot delete: this kennel has stays registered.", e);
            }
            throw e;
        }
    }

    private void validate(Kennel k) {
        if (k.capacity() == null || k.capacity() <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0.");
        }
        if (k.dailyCharge() == null || k.dailyCharge().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Daily charge must be 0 or greater.");
        }
    }
}