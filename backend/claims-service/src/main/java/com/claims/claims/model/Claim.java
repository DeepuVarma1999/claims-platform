package com.claims.claims.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "claims")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String claimNumber;

    @Column(nullable = false)
    private String claimantName;

    @Column(nullable = false)
    private String claimantEmail;

    /** One of the six markets, e.g. SG, HK, MY. Kept as a simple code for now. */
    @Column(nullable = false)
    private String market;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimType claimType;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false)
    private LocalDate incidentDate;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal claimedAmount;

    /** What the insurer sets aside for this claim. Starts equal to the claimed amount. */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal reserveAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status;

    private String assignedOfficer;

    private Instant createdAt;
    private Instant updatedAt;

    /** Optimistic locking: stops two officers silently overwriting each other. */
    @Version
    private Long version;

    protected Claim() {
    }

    public Claim(String claimNumber, String claimantName, String claimantEmail, String market,
                 ClaimType claimType, String description, LocalDate incidentDate,
                 BigDecimal claimedAmount) {
        this.claimNumber = claimNumber;
        this.claimantName = claimantName;
        this.claimantEmail = claimantEmail;
        this.market = market;
        this.claimType = claimType;
        this.description = description;
        this.incidentDate = incidentDate;
        this.claimedAmount = claimedAmount;
        this.reserveAmount = claimedAmount;
        this.status = ClaimStatus.SUBMITTED;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getClaimNumber() { return claimNumber; }
    public String getClaimantName() { return claimantName; }
    public String getClaimantEmail() { return claimantEmail; }
    public String getMarket() { return market; }
    public ClaimType getClaimType() { return claimType; }
    public String getDescription() { return description; }
    public LocalDate getIncidentDate() { return incidentDate; }
    public BigDecimal getClaimedAmount() { return claimedAmount; }
    public BigDecimal getReserveAmount() { return reserveAmount; }
    public ClaimStatus getStatus() { return status; }
    public String getAssignedOfficer() { return assignedOfficer; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setStatus(ClaimStatus status) { this.status = status; }
    public void setAssignedOfficer(String assignedOfficer) { this.assignedOfficer = assignedOfficer; }
    public void setReserveAmount(BigDecimal reserveAmount) { this.reserveAmount = reserveAmount; }
}
