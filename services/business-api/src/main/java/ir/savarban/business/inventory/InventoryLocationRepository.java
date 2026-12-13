package ir.savarban.business.inventory;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class InventoryLocationRepository {
    private final JdbcClient jdbc;

    public InventoryLocationRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public UUID insertMain(UUID organizationId, UUID branchId) {
        UUID locationId = UUID.randomUUID();
        jdbc.sql("""
                        INSERT INTO public.inventory_locations (organization_id, id, branch_id, code)
                        VALUES (:org, :id, :branch, 'MAIN')
                        """).param("org", organizationId).param("id", locationId)
                .param("branch", branchId).update();
        return locationId;
    }
}
