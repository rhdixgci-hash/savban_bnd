package ir.savarban.business.branch;

import ir.savarban.business.inventory.InventoryLocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class BranchService {
    private final BranchRepository branches;
    private final InventoryLocationRepository locations;

    BranchService(BranchRepository branches, InventoryLocationRepository locations) {
        this.branches = branches;
        this.locations = locations;
    }

    @Transactional
    public CreatedBranch createBranch(UUID organizationId, String code, String name,
                                             Set<BranchCapability> capabilities) {
        Objects.requireNonNull(organizationId, "organizationId");
        if (code == null || !code.strip().matches("[A-Za-z0-9_-]{1,40}")) {
            throw new IllegalArgumentException("Branch code must be 1–40 letters, digits, underscores, or hyphens");
        }
        if (name == null || name.isBlank() || name.strip().length() > 140) {
            throw new IllegalArgumentException("Branch name must be 1–140 characters");
        }
        Set<BranchCapability> selected = Set.copyOf(capabilities);
        UUID branchId = UUID.randomUUID();
        branches.insert(organizationId, branchId, code.strip().toUpperCase(Locale.ROOT), name.strip());
        for (BranchCapability capability : selected) {
            branches.enable(organizationId, branchId, capability);
        }
        UUID mainLocationId = locations.insertMain(organizationId, branchId);
        return new CreatedBranch(branchId, mainLocationId);
    }

    @Transactional(readOnly = true)
    public Optional<BranchDetails> findBranch(UUID organizationId, UUID branchId) {
        Objects.requireNonNull(organizationId, "organizationId");
        Objects.requireNonNull(branchId, "branchId");
        return branches.find(organizationId, branchId);
    }

    // Replaces the entire set; it does not change branch or inventory location IDs.
    @Transactional
    public void setCapabilities(UUID organizationId, UUID branchId,
                                Set<BranchCapability> capabilities) {
        Objects.requireNonNull(organizationId, "organizationId");
        Objects.requireNonNull(branchId, "branchId");
        Set<BranchCapability> selected = Set.copyOf(capabilities);
        branches.lock(organizationId, branchId);
        branches.clearCapabilities(organizationId, branchId);
        for (BranchCapability capability : selected) {
            branches.enable(organizationId, branchId, capability);
        }
    }

    public record CreatedBranch(UUID branchId, UUID mainLocationId) {}
}
