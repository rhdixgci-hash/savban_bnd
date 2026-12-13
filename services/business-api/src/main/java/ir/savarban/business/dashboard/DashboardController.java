package ir.savarban.business.dashboard;

import ir.savarban.business.customer.CustomerRepository;
import ir.savarban.business.catalog.ProductRepository;
import ir.savarban.business.serviceorder.ServiceOrderRepository;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/dashboard")
public class DashboardController {
    private final CustomerRepository customers;
    private final ProductRepository products;
    private final ServiceOrderRepository orders;

    public DashboardController(CustomerRepository c, ProductRepository p, ServiceOrderRepository o) {
        customers = c;
        products = p;
        orders = o;
    }

    @GetMapping
    public Map<String, Object> summary(@PathVariable UUID organizationId) {
        return Map.of("customers", customers.countByOrganizationIdAndActiveTrue(organizationId),
                "catalogItems", products.findAllByOrganizationIdAndActiveTrueOrderByNameAsc(organizationId).size(),
                "serviceOrders", orders.countByOrganizationId(organizationId));
    }
}
