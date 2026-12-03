package com.kennel.stays.model;

import java.time.LocalDate;

public record StayKey(int dogId, int kennelId, LocalDate dateFrom) {
}
