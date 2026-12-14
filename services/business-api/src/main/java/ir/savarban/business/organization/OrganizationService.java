package ir.savarban.business.organization;

import ir.savarban.business.branch.BranchService;
import ir.savarban.business.customer.CustomerDtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class OrganizationService {
    private final OrganizationRepository orgs;
    private final BranchService branchService;

    OrganizationService(OrganizationRepository orgs, BranchService branchService) {
        this.orgs = orgs;
        this.branchService = branchService;
    }

    @Transactional(readOnly = true)
    public List<OrganizationDtos.Response> list(UUID id) {
        return orgs.find(id)
                .stream().map(OrganizationDtos.Response::from).toList();
    }

    @Transactional
    public CreatedOrg createOrg(UUID id, String name, String phone) {
        Objects.requireNonNull(id, "id");

        String normalizedName = name == null ? "" : name.strip();
        if (normalizedName.isEmpty() || normalizedName.length() > 120) {
            throw new IllegalArgumentException(
                    "Organization name must be 1–120 characters");
        }

        String normalizedPhone = phone == null ? null : phone.strip();
        if (normalizedPhone != null && normalizedPhone.length() > 160) {
            throw new IllegalArgumentException(
                    "Organization phone must be at most 160 characters");
        }

        orgs.insert(id, normalizedName, normalizedPhone);

        BranchService.CreatedBranch hq = branchService.createBranch(
                id, "HQ", "Headquarters", Set.of()
        );

        orgs.setHqBranchId(id, hq.branchId());
        return new CreatedOrg(id, hq.branchId());
    }

    @Transactional(readOnly = true)
    public Optional<Organization> find(UUID id) {
        Objects.requireNonNull(id, "id");
        return orgs.find(id);
    }

    @Transactional
    public CreatedOrg createOrg(String name) {
        return createOrg(UUID.randomUUID(), name, null);
    }

    @Transactional(readOnly = true)
    public List<Organization> list() {
        return orgs.list();
    }


    public record CreatedOrg(UUID id, UUID hqBranchId) {}
}
