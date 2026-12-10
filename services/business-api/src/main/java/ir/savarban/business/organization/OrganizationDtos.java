package ir.savarban.business.organization;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.UUID;

public final class OrganizationDtos {
    private OrganizationDtos() {}

    public record UpdateRequest(
            @NotBlank @Size(max = 140) String name,
            @NotBlank @Pattern(regexp = "[A-Z]{3}", message = "currency must be a 3-letter ISO code")
            String currency) {}

    public record Response(UUID id, String name, String slug, String currency, boolean active,
                           Instant createdAt, Instant updatedAt) {
        public static Response from(Organization o) {
            return new Response(o.getId(), o.getName(), o.getSlug(), o.getCurrency(), o.isActive(),
                    o.getCreatedAt(), o.getUpdatedAt());
        }
    }

    public record BranchCreateRequest(
            @NotBlank @Size(max = 140) String name,
            @NotBlank @Size(max = 24)
            @Pattern(regexp = "[A-Z0-9][A-Z0-9-]{0,23}",
                    message = "code must contain only uppercase letters, digits or dashes")
            String code,
            @Size(max = 80) String city,
            @Size(max = 300) String address) {}

    public record BranchUpdateRequest(
            @NotBlank @Size(max = 140) String name,
            @Size(max = 80) String city,
            @Size(max = 300) String address,
            @NotNull Boolean active) {}

    public record BranchResponse(UUID id, UUID organizationId, String name, String code, String city,
                                 String address, boolean active, Instant createdAt) {
        public static BranchResponse from(Branch b) {
            return new BranchResponse(b.getId(), b.getOrganizationId(), b.getName(), b.getCode(),
                    b.getCity(), b.getAddress(), b.isActive(), b.getCreatedAt());
        }
    }
}
