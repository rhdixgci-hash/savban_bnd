package ir.savarban.business.branch;

import java.util.UUID;

public class BranchNotFoundException extends RuntimeException {
    public BranchNotFoundException(UUID branchId) {
        super("Branch not found: " + branchId);
    }
}
