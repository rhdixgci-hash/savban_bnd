package ir.savarban.business.serviceorder;

import ir.savarban.business.customer.CustomerRepository;
import ir.savarban.business.shared.NotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/service-orders")
public class ServiceOrderController {
    private final ServiceOrderRepository orders;
    private final CustomerRepository customers;

    public ServiceOrderController(ServiceOrderRepository o, CustomerRepository c) {
        orders = o;
        customers = c;
    }

    public record CreateRequest(@NotNull UUID customerId, UUID branchId, String vehicleReference, String description) {
    }

    public record Response(UUID id, UUID customerId, UUID branchId, String vehicleReference, String status,
                           String description, Instant createdAt) {
        static Response from(ServiceOrder o) {
            return new Response(o.getId(), o.getCustomerId(), o.getBranchId(), o.getVehicleReference(), o.getStatus(), o.getDescription(), o.getCreatedAt());
        }
    }

    @GetMapping
    public List<Response> list(@PathVariable UUID organizationId) {
        return orders.findAllByOrganizationIdOrderByCreatedAtDesc(organizationId).stream().map(Response::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response create(@PathVariable UUID organizationId, @Valid @RequestBody CreateRequest r) {
        customers.findByIdAndOrganizationId(r.customerId(), organizationId)
                .orElseThrow(() -> new NotFoundException("Customer not found in this organization"));
        return Response.from(orders.save(new ServiceOrder(organizationId, r.branchId(), r.customerId(), r.vehicleReference(), r.description())));
    }
}
