package ir.savarban.business.catalog;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class ProductDtos {
    private ProductDtos() {
    }

    public record CreateRequest(@NotBlank @Size(max = 140) String name, @Size(max = 40) String sku,
                                @NotNull @DecimalMin("0.00") BigDecimal unitPrice,
                                @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency, boolean serviceItem) {
    }

    public record Response(UUID id, String name, String sku, BigDecimal unitPrice, String currency,
                           boolean serviceItem, boolean active, Instant createdAt) {
        public static Response from(Product p) {
            return new Response(p.getId(), p.getName(), p.getSku(),
                    p.getUnitPrice(), p.getCurrency(), p.isServiceItem(), p.isActive(), p.getCreatedAt());
        }
    }
}
