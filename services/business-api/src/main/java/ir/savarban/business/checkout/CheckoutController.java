package ir.savarban.business.checkout;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping("/api/checkout/demo")
    public CheckoutResponse receiveCartItem(@RequestBody CheckoutRequest request) {
        return new CheckoutResponse(
                "Demo only: no sale created", request.productId(), request.quantity()
        );
    }

    @PostMapping("/api/checkout/preview")
    public CheckoutService.LinePreview preview(
            @RequestAttribute(name = "checkoutOrganizationId", required = false)
            UUID organizationId,
            @RequestAttribute(name = "checkoutBranchId", required = false)
            UUID branchId,
            @RequestBody CheckoutRequest request) {

        if (organizationId == null || branchId == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "No authorized checkout branch"
            );
        }

        if (request.productId() == null || request.quantity() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A product ID and positive quantity are required"
            );
        }

        try {
            return checkoutService.previewLine(
                    organizationId, branchId, request.productId(), request.quantity()
            );
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, ex.getMessage(), ex);
        }
    }

    public record CheckoutRequest(UUID productId, int quantity) {}

    public record CheckoutResponse(String message, UUID productId, int quantity) {}
}
