package ir.savarban.business.checkout;

import ir.savarban.business.branch.BranchCapability;
import ir.savarban.business.branch.BranchService;
import ir.savarban.business.catalog.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class CheckoutService {
    private final BranchService branches;
    private final ProductRepository products;

    public CheckoutService(BranchService branches, ProductRepository products) {
        this.branches = branches;
        this.products = products;
    }

    @Transactional(readOnly = true)
    public LinePreview previewLine(
            UUID organizationId, UUID branchId, UUID productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        var branch = branches.findBranch(organizationId, branchId)
                .orElseThrow(() -> new IllegalArgumentException("Branch not found"));

        if (!branch.active() || !branch.capabilities().contains(BranchCapability.SALES)) {
            throw new IllegalStateException("Branch is not enabled for sales");
        }

        var product = products.findByOrganizationIdAndIdAndActiveTrue(
                        organizationId, productId)
                .orElseThrow(() -> new IllegalArgumentException("Active product not found"));

        BigDecimal subtotal = product.getUnitPrice()
                .multiply(BigDecimal.valueOf(quantity));

        return new LinePreview(
                product.getId(), product.getName(), quantity,
                product.getUnitPrice(), subtotal, product.getCurrency()
        );
    }

    public record LinePreview(
            UUID productId,
            String productName,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal subtotal,
            String currency
    ) {}
}
