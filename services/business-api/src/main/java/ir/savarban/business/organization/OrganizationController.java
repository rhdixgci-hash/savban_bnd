package ir.savarban.business.organization;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

/**
 * Organization and branch administration. Organization creation itself is a
 * provisioning/onboarding step (see docs/ROADMAP.md) and is not exposed here;
 * locally, it is created by the dev seed endpoint.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}")
public class OrganizationController {

    private final OrganizationService service;

    public OrganizationController(OrganizationService service) { this.service = service; }

    @GetMapping
    public OrganizationDtos.Response get(@PathVariable UUID organizationId) {
        return service.get(organizationId);
    }

    @PutMapping
    public OrganizationDtos.Response update(@PathVariable UUID organizationId,
                                            @Valid @RequestBody OrganizationDtos.UpdateRequest request) {
        return service.update(organizationId, request);
    }

    @GetMapping("/branches")
    public List<OrganizationDtos.BranchResponse> listBranches(@PathVariable UUID organizationId) {
        return service.listBranches(organizationId);
    }

    @PostMapping("/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public OrganizationDtos.BranchResponse createBranch(@PathVariable UUID organizationId,
                                                        @Valid @RequestBody OrganizationDtos.BranchCreateRequest request) {
        return service.createBranch(organizationId, request);
    }

    @GetMapping("/branches/{branchId}")
    public OrganizationDtos.BranchResponse getBranch(@PathVariable UUID organizationId,
                                                     @PathVariable UUID branchId) {
        return service.getBranch(organizationId, branchId);
    }

    @PutMapping("/branches/{branchId}")
    public OrganizationDtos.BranchResponse updateBranch(@PathVariable UUID organizationId,
                                                        @PathVariable UUID branchId,
                                                        @Valid @RequestBody OrganizationDtos.BranchUpdateRequest request) {
        return service.updateBranch(organizationId, branchId, request);
    }
}
