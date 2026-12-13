package ir.savarban.business.branch;

import java.util.Set;
import java.util.UUID;

public record BranchDetails(
    UUID organizationId,
    UUID branchId,
    String code,
    String name,
    boolean active,
    Set<BranchCapability> capabilities
) {
    public BranchDetails {
        capabilities = Set.copyOf(capabilities);
    }
}
