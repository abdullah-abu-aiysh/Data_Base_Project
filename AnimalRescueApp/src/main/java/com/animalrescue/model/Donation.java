package com.animalrescue.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One row of the "donation" table. donorId is null for an anonymous donation. */
public class Donation {

    private int donationId;                     // donation_id   INTEGER PK
    private Integer donorId;                    // donor_id      FK -> donor, NULL = anonymous
    private LocalDate donationDate;             // donation_date DATE NOT NULL
    private String donationType;                // 'Cash' | 'Food' | 'Medicine' | 'Supplies' | 'Other'
    private BigDecimal amountOrEstimatedValue;  // NUMERIC(12,2) > 0
    private String description;                 // TEXT NULL

    public Donation() {
    }

    public Donation(int donationId, Integer donorId, LocalDate donationDate, String donationType,
                    BigDecimal amountOrEstimatedValue, String description) {
        this.donationId = donationId;
        this.donorId = donorId;
        this.donationDate = donationDate;
        this.donationType = donationType;
        this.amountOrEstimatedValue = amountOrEstimatedValue;
        this.description = description;
    }

    public int getDonationId() { return donationId; }
    public void setDonationId(int donationId) { this.donationId = donationId; }

    public Integer getDonorId() { return donorId; }
    public void setDonorId(Integer donorId) { this.donorId = donorId; }

    public LocalDate getDonationDate() { return donationDate; }
    public void setDonationDate(LocalDate donationDate) { this.donationDate = donationDate; }

    public String getDonationType() { return donationType; }
    public void setDonationType(String donationType) { this.donationType = donationType; }

    public BigDecimal getAmountOrEstimatedValue() { return amountOrEstimatedValue; }
    public void setAmountOrEstimatedValue(BigDecimal value) { this.amountOrEstimatedValue = value; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
