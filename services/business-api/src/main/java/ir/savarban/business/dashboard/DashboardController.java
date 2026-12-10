package ir.savarban.business.dashboard;

import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/dashboard")
public class DashboardController {
    private final DashboardService service;
    public DashboardController(DashboardService service) { this.service = service; }

    @GetMapping
    public DashboardDtos.Summary summary(@PathVariable UUID organizationId) {
        return service.summary(organizationId);
    }
}
