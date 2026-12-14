package ir.savarban.business.branch;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

@Repository
public class BranchRepository {
    private final JdbcClient jdbc;

    BranchRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    void insert(UUID organizationId, UUID branchId, String code, String name) {
        jdbc.sql("""
                        INSERT INTO public.business_branches (organization_id, id, code, name)
                        VALUES (:org, :branch, :code, :name)
                        """).param("org", organizationId).param("branch", branchId)
                .param("code", code).param("name", name).update();
    }

    void lock(UUID organizationId, UUID branchId) {
        jdbc.sql("""
                        SELECT  FROM public.business_branches
                        WHERE organization_id = :org AND id = :branch
                        FOR UPDATE
                        """).param("org", organizationId).param("branch", branchId)
                .query(UUID.class).optional()
                .orElseThrow(() -> new BranchNotFoundException(branchId));
    }

    void enable(UUID organizationId, UUID branchId, BranchCapability capability) {
        jdbc.sql("""
                        INSERT INTO public.business_branch_capabilities
                            (organization_id, branch_id, capability)
                        VALUES (:org, :branch, :capability)
                        ON CONFLICT (organization_id, branch_id, capability) DO NOTHING
                        """).param("org", organizationId).param("branch", branchId)
                .param("capability", capability.name()).update();
    }

    void clearCapabilities(UUID organizationId, UUID branchId) {
        jdbc.sql("""
                DELETE FROM public.business_branch_capabilities
                WHERE organization_id = :org AND branch_id = :branch
                """).param("org", organizationId).param("branch", branchId).update();
    }

    Optional<BranchDetails> find(UUID organizationId, UUID branchId) {
        return jdbc.sql("""
                        SELECT b.code, b.name, b.active, c.capability
                        FROM public.business_branches b
                        LEFT JOIN public.business_branch_capabilities c
                          ON c.organization_id = b.organization_id AND c.branch_id = b.id
                        WHERE b.organization_id = :org AND b.id = :branch
                        """).param("org", organizationId).param("branch", branchId)
                .query(rs -> {
                    if (!rs.next()) {
                        return Optional.empty();
                    }
                    String code = rs.getString("code");
                    String name = rs.getString("name");
                    boolean active = rs.getBoolean("active");
                    var capabilities = EnumSet.noneOf(BranchCapability.class);
                    do {
                        String value = rs.getString("capability");
                        if (value != null) {
                            capabilities.add(BranchCapability.valueOf(value));
                        }
                    } while (rs.next());
                    return Optional.of(new BranchDetails(
                            organizationId, branchId, code, name, active, capabilities));
                });
    }
}
