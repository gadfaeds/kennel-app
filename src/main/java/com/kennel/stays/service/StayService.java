package com.kennel.stays.service;

import com.kennel.common.Tx;
import com.kennel.stays.dao.KennelDao;
import com.kennel.stays.dao.PaymentDao;
import com.kennel.stays.dao.StayDao;
import com.kennel.stays.model.DogOption;
import com.kennel.stays.model.Kennel;
import com.kennel.stays.model.KennelOption;
import com.kennel.stays.model.Stay;
import com.kennel.stays.model.StayKey;
import com.kennel.stays.model.StayRow;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

/** Process 1 (assign dog to kennel) and the rules for stays. Validation errors are IllegalArgument/IllegalState. */
public class StayService {

    /** Everything the assign form needs for its combo boxes. */
    public record Options(List<DogOption> dogs, List<KennelOption> kennels) {
    }

    private final StayDao stayDao = new StayDao();
    private final KennelDao kennelDao = new KennelDao();
    private final PaymentDao paymentDao = new PaymentDao();

    public Options loadOptions() throws SQLException {
        return Tx.run(conn -> new Options(stayDao.findDogOptions(conn), kennelDao.findOptions(conn)));
    }

    public List<StayRow> listAll() throws SQLException {
        return Tx.run(stayDao::findAllRows);
    }

    /** Report 2: stays with a balance greater than 0. */
    public List<StayRow> listPending() throws SQLException {
        return Tx.run(stayDao::findPendingRows);
    }

    /**
     * PROCESS 1: assign a dog to a kennel in ONE transaction.
     * An open stay (dateTo == null) needs a free place in the kennel and the dog must have no other open stay.
     * amount_due = days * daily_charge, only when dateTo is given.
     */
    public Stay assign(int dogId, int kennelId, LocalDate dateFrom, LocalDate dateTo, String comments)
            throws SQLException {
        validateDates(dateFrom, dateTo);
        try {
            return Tx.run(conn -> {
                Kennel kennel = kennelDao.findById(conn, kennelId, true)       // locks the kennel
                        .orElseThrow(() -> new IllegalArgumentException("The kennel does not exist."));
                if (!stayDao.lockDog(conn, dogId)) {                           // locks the dog
                    throw new IllegalArgumentException("The dog does not exist.");
                }
                if (dateTo == null) {
                    if (stayDao.countOpenForDog(conn, dogId, null) > 0) {
                        throw new IllegalStateException("This dog already has an open stay.");
                    }
                    if (kennelDao.countOpenStays(conn, kennelId) >= kennel.capacity()) {
                        throw new IllegalStateException("Kennel " + kennelId + " is full (capacity "
                                + kennel.capacity() + ").");
                    }
                }
                Stay stay = new Stay(dogId, kennelId, dateFrom, dateTo,
                        computeAmountDue(dateFrom, dateTo, kennel.dailyCharge()), blankToNull(comments));
                stayDao.insert(conn, stay);
                return stay;
            });
        } catch (SQLException e) {
            throw translate(e, "23505", "This dog already has a stay in this kennel with that start date.");
        }
    }

    /**
     * Changes date_to and comments of a stay (the key never changes).
     * amount_due is recalculated when date_to changes. dateTo == null reopens the stay.
     */
    public void updateStay(StayKey key, LocalDate dateTo, String comments) throws SQLException {
        Tx.run(conn -> {
            Kennel kennel = kennelDao.findById(conn, key.kennelId(), true)
                    .orElseThrow(() -> new IllegalArgumentException("The kennel does not exist."));
            Stay current = stayDao.findByKey(conn, key, true)
                    .orElseThrow(() -> new IllegalArgumentException("The stay no longer exists."));
            validateDates(current.dateFrom(), dateTo);

            BigDecimal paid = paymentDao.sumForStay(conn, key);
            BigDecimal amountDue = Objects.equals(dateTo, current.dateTo())
                    ? current.amountDue()
                    : computeAmountDue(current.dateFrom(), dateTo, kennel.dailyCharge());

            if (dateTo == null) {
                if (paid.signum() > 0) {
                    throw new IllegalStateException("A stay that already has payments cannot be reopened.");
                }
                if (current.dateTo() != null) { // it was closed: reopening takes a place again
                    if (stayDao.countOpenForDog(conn, key.dogId(), key) > 0) {
                        throw new IllegalStateException("This dog already has another open stay.");
                    }
                    if (kennelDao.countOpenStays(conn, key.kennelId()) >= kennel.capacity()) {
                        throw new IllegalStateException("Kennel " + key.kennelId() + " is full.");
                    }
                }
            } else if (amountDue.compareTo(paid) < 0) {
                throw new IllegalStateException("The new amount due (" + amountDue
                        + ") is less than what was already paid (" + paid + ").");
            }
            stayDao.update(conn, new Stay(key.dogId(), key.kennelId(), key.dateFrom(), dateTo,
                    amountDue, blankToNull(comments)));
            return null;
        });
    }

    public void delete(StayKey key) throws SQLException {
        try {
            int deleted = Tx.run(conn -> stayDao.delete(conn, key));
            if (deleted == 0) {
                throw new IllegalArgumentException("The stay no longer exists.");
            }
        } catch (SQLException e) {
            throw translate(e, "23503", "Cannot delete: this stay has payments registered.");
        }
    }

    // ---------- rules ----------

    static void validateDates(LocalDate dateFrom, LocalDate dateTo) {
        if (dateFrom == null) {
            throw new IllegalArgumentException("Start date is required.");
        }
        if (dateTo != null && dateTo.isBefore(dateFrom)) {
            throw new IllegalArgumentException("End date cannot be before the start date.");
        }
    }

    /** days * daily_charge, or null while the stay is open. */
    static BigDecimal computeAmountDue(LocalDate from, LocalDate to, BigDecimal dailyCharge) {
        if (to == null) {
            return null;
        }
        long days = ChronoUnit.DAYS.between(from, to);
        return dailyCharge.multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    /** Turns a known SQLState into a clear IllegalStateException; any other error is returned as is. */
    private static SQLException translate(SQLException e, String sqlState, String message) {
        if (sqlState.equals(e.getSQLState())) {
            throw new IllegalStateException(message, e);
        }
        return e;
    }
}
