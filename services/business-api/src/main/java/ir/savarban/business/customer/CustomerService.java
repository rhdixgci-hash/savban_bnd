package ir.savarban.business.customer;

import ir.savarban.business.shared.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CustomerService {
    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CustomerDtos.Response> list(UUID organizationId) {
        return repository.findAllByOrganizationIdAndActiveTrueOrderByCreatedAtDesc(organizationId)
                .stream().map(CustomerDtos.Response::from).toList();
    }

    @Transactional
    public CustomerDtos.Response create(UUID organizationId, CustomerDtos.CreateRequest request) {
        var customer = new BusinessCustomer(organizationId, request.branchId(), request.fullName().trim(),
                request.mobile(), request.email(), request.notes());
        return CustomerDtos.Response.from(repository.save(customer));
    }

    @Transactional(readOnly = true)
    public CustomerDtos.Response get(UUID organizationId, UUID customerId) {
        return repository.findByIdAndOrganizationId(customerId, organizationId)
                .map(CustomerDtos.Response::from)
                .orElseThrow(() -> new NotFoundException("Customer not found in this organization"));
    }
}
