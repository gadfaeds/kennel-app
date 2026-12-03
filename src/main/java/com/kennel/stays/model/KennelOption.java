package com.kennel.stays.model;

import java.math.BigDecimal;

/** A kennel choice for a JComboBox, showing how many places are taken. */
public record KennelOption(int kennelId, int capacity, BigDecimal dailyCharge, int openStays) {
    @Override
    public String toString() {
        return "Kennel " + kennelId + " (" + openStays + "/" + capacity + " occupied, "
                + dailyCharge + " per day)";
    }
}
