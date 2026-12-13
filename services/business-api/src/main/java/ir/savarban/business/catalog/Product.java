package ir.savarban.business.catalog;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "business_products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;
    @Column(nullable = false, length = 140)
    private String name;
    @Column(length = 40)
    private String sku;
    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal unitPrice;
    @Column(nullable = false, length = 3)
    private String currency;
    @Column(nullable = false)
    private boolean serviceItem;
    @Column(nullable = false)
    private boolean active = true;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();
    @Column(length = 64)
    private String barcode;

    protected Product() {
    }

    public Product(UUID org, String name, String sku, BigDecimal price, String currency, boolean serviceItem) {
        this.organizationId = org;
        this.name = name;
        this.sku = sku;
        this.unitPrice = price;
        this.currency = currency;
        this.serviceItem = serviceItem;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public String getName() {
        return name;
    }

    public String getSku() {
        return sku;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public String getCurrency() {
        return currency;
    }

    public boolean isServiceItem() {
        return serviceItem;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
