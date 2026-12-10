package ir.savarban.business.loyalty;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/customers/{customerId}/loyalty")
public class LoyaltyController {
    private final LoyaltyService service;
    public LoyaltyController(LoyaltyService service){this.service=service;}
    public record PointsRequest(@NotNull @Min(-1000000) @Max(1000000) Long pointsDelta,
        @NotBlank @Size(max=24)
        @Pattern(regexp="[A-Z][A-Z0-9_]{0,23}",
                message="type must be an uppercase ledger code such as EARN, REDEEM or ADJUST")
        String type,
        @Size(max=300) String description){}
    @GetMapping public Map<String,Object> balance(@PathVariable UUID organizationId,@PathVariable UUID customerId){
        return service.balance(organizationId,customerId);
    }
    @PostMapping("/transactions") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> post(@PathVariable UUID organizationId,@PathVariable UUID customerId,
        @RequestBody @jakarta.validation.Valid PointsRequest request){
        return service.post(organizationId,customerId,request.pointsDelta(),request.type(),request.description());
    }
}
