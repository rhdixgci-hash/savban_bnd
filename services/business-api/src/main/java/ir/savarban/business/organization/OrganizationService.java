package ir.savarban.business.organization;

import ir.savarban.business.shared.ConflictException;
import ir.savarban.business.shared.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class OrganizationService {

    private final OrganizationRepository organizations;
    private final BranchRepository branches;

    public OrganizationService(OrganizationRepository organizations, BranchRepository branches) {
        this.organizations = organizations;
        this.branches = branches;
    }

    @Transactional(readOnly = true)
    public OrganizationDtos.Response get(UUID organizationId) {
        return OrganizationDtos.Response.from(requireOrganization(organizationId));
    }

    @Transactional
    public OrganizationDtos.Response update(UUID organizationId, OrganizationDtos.UpdateRequest request) {
        var organization = requireOrganization(organizationId);
        organization.updateProfile(request.name().trim(), request.currency());
        return OrganizationDtos.Response.from(organization);
    }

    @Transactional(readOnly = true)
    public List<OrganizationDtos.BranchResponse> listBranches(UUID organizationId) {
        requireOrganization(organizationId);
        return branches.findAllByOrganizationIdOrderByNameAsc(organizationId).stream()
                .map(OrganizationDtos.BranchResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrganizationDtos.BranchResponse getBranch(UUID organizationId, UUID branchId) {
        requireOrganization(organizationId);
        return OrganizationDtos.BranchResponse.from(requireBranch(organizationId, branchId));
    }

    @Transactional
    public OrganizationDtos.BranchResponse createBranch(UUID organizationId,
                                                       OrganizationDtos.BranchCreateRequest request) {
        requireOrganization(organizationId);
        var code = request.code().trim();
        if (branches.existsByOrganizationIdAndCode(organizationId, code)) {
            throw new ConflictException("Branch code already exists in this organization");
        }
        var branch = new Branch(organizationId, request.name().trim(), code, request.city(), request.address());
        return OrganizationDtos.BranchResponse.from(branches.save(branch));
    }

    @Transactional
    public OrganizationDtos.BranchResponse updateBranch(UUID organizationId, UUID branchId,
                                                       OrganizationDtos.BranchUpdateRequest request) {
        var branch = requireBranch(organizationId, branchId);
        branch.update(request.name().trim(), request.city(), request.address(), request.active());
        return OrganizationDtos.BranchResponse.from(branch);
    }

    private Organization requireOrganization(UUID organizationId) {
        return organizations.findById(organizationId)
                .orElseThrow(() -> new NotFoundException("Organization not found"));
    }

    private Branch requireBranch(UUID organizationId, UUID branchId) {
        return branches.findByIdAndOrganizationId(branchId, organizationId)
                .orElseThrow(() -> new NotFoundException("Branch not found in this organization"));
    }
}
