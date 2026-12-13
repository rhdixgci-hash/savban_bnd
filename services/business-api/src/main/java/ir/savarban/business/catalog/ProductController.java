package ir.savarban.business.catalog;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/catalog")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductDtos.Response> list(@PathVariable UUID organizationId) {
        return service.list(organizationId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDtos.Response create(@PathVariable UUID organizationId, @Valid @RequestBody ProductDtos.CreateRequest request) {
        return service.create(organizationId, request);
    }
}
