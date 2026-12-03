package com.kennel.stays.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One row of Dogs_in_Kennels. dateTo and amountDue are null while the stay is open. */
public record Stay(int dogId, int kennelId, LocalDate dateFrom, LocalDate dateTo,
                   BigDecimal amountDue, String comments) {

    public StayKey key() {
        return new StayKey(dogId, kennelId, dateFrom);
    }
}
