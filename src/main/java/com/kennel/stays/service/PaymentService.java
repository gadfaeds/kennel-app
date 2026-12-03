package com.kennel.stays.service;

import com.kennel.common.Tx;
import com.kennel.stays.dao.PaymentDao;
import com.kennel.stays.dao.StayDao;
import com.kennel.stays.model.Payment;
import com.kennel.stays.model.PaymentResult;
import com.kennel.stays.model.Stay;
import com.kennel.stays.model.StayKey;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;

/** Process 2: register a payment for a stay. */
public class PaymentService {

    private final StayDao stayDao = new StayDao();
    private final PaymentDao paymentDao = new PaymentDao();

    /**
     * PROCESS 2, in ONE transaction: lock the stay (SELECT ... FOR UPDATE), check that the sum of payments
     * plus the new one does not exceed amount_due, insert the payment and return the remaining balance.
     */
    public PaymentResult register(StayKey key, LocalDate paymentDate, BigDecimal amount,
                                  String method, String reference, String comments) throws SQLException {
        if (key == null) {
            throw new IllegalArgumentException("Select a stay first.");
        }
        if (paymentDate == null) {
            throw new IllegalArgumentException("Payment date is required.");
        }
        BigDecimal payment = amount == null ? null : amount.setScale(2, RoundingMode.HALF_UP);
        if (payment == null || payment.signum() <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than 0.");
        }

        return Tx.run(conn -> {
            Stay stay = stayDao.findByKey(conn, key, true)                    // locks the stay row
                    .orElseThrow(() -> new IllegalArgumentException("The stay no longer exists."));
            if (stay.amountDue() == null) {
                throw new IllegalStateException("This stay is still open, so it has no amount due yet.");
            }
            BigDecimal paid = paymentDao.sumForStay(conn, key);
            BigDecimal remainingBefore = stay.amountDue().subtract(paid);
            if (payment.compareTo(remainingBefore) > 0) {
                throw new IllegalStateException("The payment is more than the remaining balance ("
                        + remainingBefore + ").");
            }
            int id = paymentDao.insert(conn, new Payment(null, key, paymentDate, payment,
                    blankToNull(method), blankToNull(reference), blankToNull(comments)));
            return new PaymentResult(id, stay.amountDue(), paid.add(payment), remainingBefore.subtract(payment));
        });
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
