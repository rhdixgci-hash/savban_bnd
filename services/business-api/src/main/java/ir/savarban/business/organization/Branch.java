package ir.savarban.business.organization;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/**
 * An operational location inside one organization. A branch may only be referenced
 * by rows that belong to the same organization; the service layer checks this and
 * the migration backs the customer/order branch columns with a foreign key.
 */
@Entity
@Table(name = "branches",
        uniqueConstraints = @UniqueConstraint(name = "uq_branches_org_code",
                columnNames = {"organization_id", "code"}))
public class Branch {

    @Id @Column(nullable = false)
    private UUID id = UUID.randomUUID();

    @Column(name = "organization_id", nullable = false) private UUID organizationId;
    @Column(nullable = false, length = 140) private String name;
    @Column(nullable = false, length = 24) private String code;
    @Column(length = 80) private String city;
    @Column(length = 300) private String address;
    @Column(nullable = false) private boolean active = true;
    @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();

    protected Branch() {}

    public Branch(UUID organizationId, String name, String code, String city, String address) {
        this.organizationId = organizationId;
        this.name = name;
        this.code = code;
        this.city = city;
        this.address = address;
    }

    /** Used only by local fixtures that need a stable, predictable branch id. */
    public Branch(UUID id, UUID organizationId, String name, String code, String city, String address) {
        this.id = id;
        this.organizationId = organizationId;
        this.name = name;
        this.code = code;
        this.city = city;
        this.address = address;
    }

    void update(String name, String city, String address, boolean active) {
        this.name = name;
        this.city = city;
        this.address = address;
        this.active = active;
    }

    public UUID getId() { return id; }
    public UUID getOrganizationId() { return organizationId; }
    public String getName() { return name; }
    public String getCode() { return code; }
    public String getCity() { return city; }
    public String getAddress() { return address; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
}
