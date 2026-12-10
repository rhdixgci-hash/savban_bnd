package ir.savarban.business.organization;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/**
 * The tenant root. Every organization-owned row carries this id, and the database
 * now enforces that reference, not only the Java code.
 */
@Entity
@Table(name = "organizations",
        uniqueConstraints = @UniqueConstraint(name = "uq_organizations_slug", columnNames = "slug"))
public class Organization {

    @Id @Column(nullable = false)
    private UUID id = UUID.randomUUID();

    @Column(nullable = false, length = 140) private String name;
    @Column(nullable = false, length = 60) private String slug;
    @Column(nullable = false, length = 3) private String currency = "IRR";
    @Column(nullable = false) private boolean active = true;
    @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false) private Instant updatedAt = Instant.now();

    protected Organization() {}

    public Organization(String name, String slug, String currency) {
        this.name = name;
        this.slug = slug;
        this.currency = currency;
    }

    /** Used only by local fixtures that need a stable, predictable tenant id. */
    public Organization(UUID id, String name, String slug, String currency) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.currency = currency;
    }

    void updateProfile(String name, String currency) {
        this.name = name;
        this.currency = currency;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getSlug() { return slug; }
    public String getCurrency() { return currency; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
