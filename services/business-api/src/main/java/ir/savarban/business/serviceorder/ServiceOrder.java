package ir.savarban.business.serviceorder;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "service_orders")
public class ServiceOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;
    @Column(name = "branch_id")
    private UUID branchId;
    @Column(name = "customer_id", nullable = false)
    private UUID customerId;
    @Column(name = "vehicle_reference", length = 100)
    private String vehicleReference;
    @Column(nullable = false, length = 24)
    private String status = "OPEN";
    @Column(length = 1000)
    private String description;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected ServiceOrder() {
    }

    public ServiceOrder(UUID org, UUID branch, UUID customer, String vehicle, String description) {
        organizationId = org;
        branchId = branch;
        customerId = customer;
        vehicleReference = vehicle;
        this.description = description;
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

    public String getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public UUID getBranchId() {
        return branchId;
    }

    public String getVehicleReference() {
        return vehicleReference;
    }
}
