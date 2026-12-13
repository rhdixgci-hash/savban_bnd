package ir.savarban.business.customer;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/customers")
public class CustomerController {
    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @GetMapping
    public List<CustomerDtos.Response> list(@PathVariable UUID organizationId) {
        return service.list(organizationId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerDtos.Response create(@PathVariable UUID organizationId,
                                        @Valid @RequestBody CustomerDtos.CreateRequest request) {
        return service.create(organizationId, request);
    }

    @GetMapping("/{customerId}")
    public CustomerDtos.Response get(@PathVariable UUID organizationId, @PathVariable UUID customerId) {
        return service.get(organizationId, customerId);
    }
}
