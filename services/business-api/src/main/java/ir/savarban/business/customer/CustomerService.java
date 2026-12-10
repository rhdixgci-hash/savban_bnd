package ir.savarban.business.customer;

import ir.savarban.business.organization.BranchRepository;
import ir.savarban.business.shared.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class CustomerService {
    private final CustomerRepository repository;
    private final BranchRepository branches;

    public CustomerService(CustomerRepository repository, BranchRepository branches) {
        this.repository = repository;
        this.branches = branches;
    }

    @Transactional(readOnly=true)
    public List<CustomerDtos.Response> list(UUID organizationId) {
        return repository.findAllByOrganizationIdAndActiveTrueOrderByCreatedAtDesc(organizationId)
                .stream().map(CustomerDtos.Response::from).toList();
    }

    @Transactional
    public CustomerDtos.Response create(UUID organizationId, CustomerDtos.CreateRequest request) {
        requireBranchInOrganization(organizationId, request.branchId());
        var customer = new BusinessCustomer(organizationId, request.branchId(), request.fullName().trim(),
                request.mobile(), request.email(), request.notes());
        return CustomerDtos.Response.from(repository.save(customer));
    }

    @Transactional(readOnly=true)
    public CustomerDtos.Response get(UUID organizationId, UUID customerId) {
        return repository.findByIdAndOrganizationId(customerId, organizationId)
                .map(CustomerDtos.Response::from)
                .orElseThrow(() -> new NotFoundException("Customer not found in this organization"));
    }

    /** Invariant: a branch referenced by any organization-owned row must belong to that organization. */
    private void requireBranchInOrganization(UUID organizationId, UUID branchId) {
        if (branchId == null) return;
        branches.findByIdAndOrganizationId(branchId, organizationId)
                .orElseThrow(() -> new NotFoundException("Branch not found in this organization"));
    }
}
