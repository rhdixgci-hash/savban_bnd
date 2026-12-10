package ir.savarban.business.dashboard;

import ir.savarban.business.catalog.ProductRepository;
import ir.savarban.business.customer.CustomerRepository;
import ir.savarban.business.serviceorder.ServiceOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class DashboardService {
    private final CustomerRepository customers;
    private final ProductRepository products;
    private final ServiceOrderRepository orders;

    public DashboardService(CustomerRepository customers, ProductRepository products,
                            ServiceOrderRepository orders) {
        this.customers = customers;
        this.products = products;
        this.orders = orders;
    }

    @Transactional(readOnly=true)
    public DashboardDtos.Summary summary(UUID organizationId) {
        return new DashboardDtos.Summary(
                customers.countByOrganizationIdAndActiveTrue(organizationId),
                products.countByOrganizationIdAndActiveTrue(organizationId),
                orders.countByOrganizationId(organizationId));
    }
}
