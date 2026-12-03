package com.kennel.stays.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One row of the Payments table. */
public record Payment(Integer paymentId, StayKey stay, LocalDate paymentDate, BigDecimal amount,
                      String method, String reference, String comments) {
}