package com.kennel.stays.model;
import java.math.BigDecimal;
    /** One row of the Kennels table. */
    public record Kennel(Integer kennelId, Integer capacity, BigDecimal dailyCharge, String otherDetails) {
}

