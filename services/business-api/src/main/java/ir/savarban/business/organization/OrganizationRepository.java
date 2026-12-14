package ir.savarban.business.organization;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class OrganizationRepository {
    private final JdbcClient jdbc;

    OrganizationRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    void insert(UUID id, String name, String phone) {
        jdbc.sql("""
                INSERT INTO public.organizations (id, name, phone, created_at)
                VALUES (:id, :name, :phone, CURRENT_TIMESTAMP)
                """)
                .param("id", id)
                .param("name", name)
                .param("phone", phone)
                .update();
    }

    void setHqBranchId(UUID id, UUID hqBranchId) {
        int updated = jdbc.sql("""
                UPDATE public.organizations
                SET hq_branch_id = :hqBranchId
                WHERE id = :id
                """)
                .param("hqBranchId", hqBranchId)
                .param("id", id)
                .update();

        if (updated != 1) {
            throw new IllegalStateException("Could not set HQ for organization " + id);
        }
    }

    Optional<Organization> find(UUID id) {
        return jdbc.sql("""
            SELECT id, hq_branch_id, name, created_at, email, address, phone
            FROM public.organizations
            WHERE id = :id
            """)
                .param("id", id)
                .query(OrganizationRepository::mapOrganization)
                .optional();
    }

    List<Organization> list() {
        return jdbc.sql("""
            SELECT id, hq_branch_id, name, created_at, email, address, phone
            FROM public.organizations
            ORDER BY name, id
            """)
                .query(OrganizationRepository::mapOrganization)
                .list();
    }

    private static Organization mapOrganization(ResultSet rs, int rowNum)
            throws SQLException {
        return new Organization(
                rs.getObject("id", UUID.class),
                rs.getObject("hq_branch_id", UUID.class),
                rs.getString("name"),
                rs.getTimestamp("created_at").toInstant(),
                rs.getString("email"),
                rs.getString("address"),
                rs.getString("phone")
        );
    }

}
