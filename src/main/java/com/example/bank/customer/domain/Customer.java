package com.example.bank.customer.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;

@Entity
@Table(name = "customers")
public class Customer {
    public enum Status { ACTIVE, SUSPENDED, CLOSED }
    public enum KycStatus { PENDING, VERIFIED, EXPIRED }
    public enum RiskLevel { LOW, MEDIUM, HIGH }

    @Id
    @Column(length = 40)
    private String id;
    @Column(nullable = false, length = 120)
    private String fullName;
    @Column(nullable = false, length = 2)
    private String countryCode;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private KycStatus kycStatus;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RiskLevel riskLevel;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @Version
    private long version;

    protected Customer() {}

    public Customer(String id, String fullName, String countryCode, KycStatus kycStatus, RiskLevel riskLevel) {
        this.id = id;
        this.fullName = fullName;
        this.countryCode = countryCode;
        this.status = Status.ACTIVE;
        this.kycStatus = kycStatus;
        this.riskLevel = riskLevel;
        this.createdAt = Instant.now();
    }

    public void updateCompliance(Status status, KycStatus kycStatus, RiskLevel riskLevel) {
        this.status = status;
        this.kycStatus = kycStatus;
        this.riskLevel = riskLevel;
    }

    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public String getCountryCode() { return countryCode; }
    public Status getStatus() { return status; }
    public KycStatus getKycStatus() { return kycStatus; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public Instant getCreatedAt() { return createdAt; }
    public long getVersion() { return version; }
}
