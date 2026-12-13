package ir.savarban.business.loyalty;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "loyalty_accounts", uniqueConstraints = @UniqueConstraint(columnNames = {"organization_id", "customer_id"}))
public class LoyaltyAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;
    @Column(name = "customer_id", nullable = false)
    private UUID customerId;
    @Column(nullable = false)
    private long balance = 0;
    @Version
    private long version;

    protected LoyaltyAccount() {
    }

    public LoyaltyAccount(UUID org, UUID customer) {
        organizationId = org;
        customerId = customer;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public long getBalance() {
        return balance;
    }

    public void apply(long delta) {
        if (delta == 0) throw new IllegalArgumentException("Points delta cannot be zero");
        if (balance + delta < 0) throw new IllegalArgumentException("Insufficient loyalty points");
        balance += delta;
    }
}
