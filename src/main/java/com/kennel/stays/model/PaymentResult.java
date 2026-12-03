package com.kennel.stays.model;

import java.math.BigDecimal;

/** Result of registering a payment. */
public record PaymentResult(int paymentId, BigDecimal amountDue, BigDecimal totalPaid, BigDecimal remaining) {
}
