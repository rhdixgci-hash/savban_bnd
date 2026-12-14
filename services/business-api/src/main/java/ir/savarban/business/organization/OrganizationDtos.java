package ir.savarban.business.organization;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public final class OrganizationDtos {
    private OrganizationDtos() {}

    public record CreateRequest(
            @NotBlank @Size(max = 120) String name
    ) {}

    public record Response(
            UUID id,
            String name,
            String phone,
            String email,
            UUID hqBranchId,
            String address,
            Instant createdAt
    ) {
        public static Response from(Organization org) {
            return new Response(
                    org.getId(), org.getName(), org.getPhone(), org.getEmail(),
                    org.getHqBranchId(), org.getAddress(), org.getCreatedAt()
            );
        }
    }
}
