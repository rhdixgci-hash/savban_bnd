package ir.savarban.business.serviceorder;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/service-orders")
public class ServiceOrderController {
    private final ServiceOrderService service;
    public ServiceOrderController(ServiceOrderService service) { this.service = service; }

    @GetMapping
    public List<ServiceOrderDtos.Response> list(@PathVariable UUID organizationId) {
        return service.list(organizationId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceOrderDtos.Response create(@PathVariable UUID organizationId,
                                            @Valid @RequestBody ServiceOrderDtos.CreateRequest request) {
        return service.create(organizationId, request);
    }
}
