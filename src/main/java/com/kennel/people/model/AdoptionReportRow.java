package com.kennel.people.model;

import java.time.LocalDate;

public class AdoptionReportRow {
    private int requestId;
    private String dogName;
    private String applicantName;
    private LocalDate requestDate;
    private String status;
    private String reviewerName;
    private LocalDate reviewDate;

    public AdoptionReportRow(int requestId, String dogName, String applicantName, LocalDate requestDate,
                             String status, String reviewerName, LocalDate reviewDate) {
        this.requestId = requestId;
        this.dogName = dogName;
        this.applicantName = applicantName;
        this.requestDate = requestDate;
        this.status = status;
        this.reviewerName = reviewerName;
        this.reviewDate = reviewDate;
    }

    public int getRequestId() {
        return requestId;
    }

    public String getDogName() {
        return dogName;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public String getStatus() {
        return status;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public LocalDate getReviewDate() {
        return reviewDate;
    }
}
