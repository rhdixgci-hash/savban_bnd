package ir.savarban.business.organization;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "organizations", schema = "public")
public class Organization {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(length = 160)
    private String email;

    @Column(length = 160)
    private String address;

    @Column(length = 160)
    private String phone;

    @Column(name = "hq_branch_id")
    private UUID hqBranchId;

    public Organization() {
        // Required by JPA.
    }

    public Organization(UUID id, UUID hqBranchId, String name, String phone) {
        this(id, hqBranchId, name, Instant.now(), null, null, phone);
    }

    public Organization(UUID id, UUID hqBranchId, String name, Instant createdAt,
                        String email, String address, String phone) {
        this.id = id;
        this.hqBranchId = hqBranchId;
        this.name = name;
        this.createdAt = createdAt;
        this.email = email;
        this.address = address;
        this.phone = phone;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public UUID getHqBranchId() {
        return hqBranchId;
    }

    public void setHqBranchId(UUID hqBranchId) {
        this.hqBranchId = hqBranchId;
    }
}
