package ir.savarban.business.customer;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "business_customers")
public class BusinessCustomer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;
    @Column(name = "branch_id")
    private UUID branchId;
    @Column(nullable = false, length = 120)
    private String fullName;
    @Column(length = 32)
    private String mobile;
    @Column(length = 160)
    private String email;
    @Column(length = 500)
    private String notes;
    @Column(nullable = false)
    private boolean active = true;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected BusinessCustomer() {
    }

    public BusinessCustomer(UUID organizationId, UUID branchId, String fullName, String mobile, String email, String notes) {
        this.organizationId = organizationId;
        this.branchId = branchId;
        this.fullName = fullName;
        this.mobile = mobile;
        this.email = email;
        this.notes = notes;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getBranchId() {
        return branchId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getMobile() {
        return mobile;
    }

    public String getEmail() {
        return email;
    }

    public String getNotes() {
        return notes;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
