package com.kennel.stays.model;
import java.math.BigDecimal;
import java.time.LocalDate;

public record StayRow(int dogId, String dogName, int kennelId, LocalDate dateFrom, LocalDate dateTo, BigDecimal amountDue, BigDecimal paid, BigDecimal balance, String comments) {
    public StayKey key() {
        return new StayKey(dogId, kennelId, dateFrom);
    }
}
