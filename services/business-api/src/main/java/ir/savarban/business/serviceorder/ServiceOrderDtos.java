package ir.savarban.business.serviceorder;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class ServiceOrderDtos {
    private ServiceOrderDtos() {}

    public record CreateRequest(@NotNull UUID customerId,
                                UUID branchId,
                                @Size(max=100) String vehicleReference,
                                @Size(max=1000) String description) {}

    public record Response(UUID id, UUID customerId, UUID branchId, String vehicleReference,
                           String status, String description, Instant createdAt) {
        public static Response from(ServiceOrder o) {
            return new Response(o.getId(), o.getCustomerId(), o.getBranchId(),
                    o.getVehicleReference(), o.getStatus(), o.getDescription(), o.getCreatedAt());
        }
    }
}
