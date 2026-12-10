package ir.savarban.business.serviceorder;

import ir.savarban.business.customer.CustomerRepository;
import ir.savarban.business.organization.BranchRepository;
import ir.savarban.business.shared.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class ServiceOrderService {
    private final ServiceOrderRepository orders;
    private final CustomerRepository customers;
    private final BranchRepository branches;

    public ServiceOrderService(ServiceOrderRepository orders, CustomerRepository customers,
                               BranchRepository branches) {
        this.orders = orders;
        this.customers = customers;
        this.branches = branches;
    }

    @Transactional(readOnly=true)
    public List<ServiceOrderDtos.Response> list(UUID organizationId) {
        return orders.findAllByOrganizationIdOrderByCreatedAtDesc(organizationId)
                .stream().map(ServiceOrderDtos.Response::from).toList();
    }

    @Transactional
    public ServiceOrderDtos.Response create(UUID organizationId, ServiceOrderDtos.CreateRequest request) {
        customers.findByIdAndOrganizationId(request.customerId(), organizationId)
                .orElseThrow(() -> new NotFoundException("Customer not found in this organization"));
        if (request.branchId() != null) {
            branches.findByIdAndOrganizationId(request.branchId(), organizationId)
                    .orElseThrow(() -> new NotFoundException("Branch not found in this organization"));
        }
        var order = new ServiceOrder(organizationId, request.branchId(), request.customerId(),
                request.vehicleReference(), request.description());
        return ServiceOrderDtos.Response.from(orders.save(order));
    }
}
