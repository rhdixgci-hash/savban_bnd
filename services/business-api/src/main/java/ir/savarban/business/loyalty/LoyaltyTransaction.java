package ir.savarban.business.loyalty;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "loyalty_transactions")
public class LoyaltyTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;
    @Column(name = "account_id", nullable = false)
    private UUID accountId;
    @Column(nullable = false)
    private long pointsDelta;
    @Column(nullable = false, length = 24)
    private String type;
    @Column(length = 300)
    private String description;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected LoyaltyTransaction() {
    }

    public LoyaltyTransaction(UUID org, UUID account, long delta, String type, String description) {
        organizationId = org;
        accountId = account;
        pointsDelta = delta;
        this.type = type;
        this.description = description;
    }

    public UUID getId() {
        return id;
    }

    public long getPointsDelta() {
        return pointsDelta;
    }

    public String getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
