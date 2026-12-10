package ir.savarban.business.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class CustomerDtos {
    private CustomerDtos() {}

    public record CreateRequest(@NotBlank @Size(max=120) String fullName,
                                @Size(max=32)
                                @Pattern(regexp="[0-9+() -]{3,32}",
                                        message="mobile may only contain digits, spaces, +, - or parentheses")
                                String mobile,
                                @Email @Size(max=160) String email,
                                UUID branchId,
                                @Size(max=500) String notes) {}

    public record Response(UUID id, String fullName, String mobile, String email,
                           UUID branchId, String notes, boolean active, Instant createdAt) {
        public static Response from(BusinessCustomer c) {
            return new Response(c.getId(),c.getFullName(),c.getMobile(),c.getEmail(),
                    c.getBranchId(),c.getNotes(),c.isActive(),c.getCreatedAt());
        }
    }
}
