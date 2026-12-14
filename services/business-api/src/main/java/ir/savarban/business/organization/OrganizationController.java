package ir.savarban.business.organization;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations")
public class OrganizationController {
    private final OrganizationService service;

    public OrganizationController(OrganizationService service) {
        this.service = service;
    }

    @GetMapping
    public List<OrganizationDtos.Response> list() {
        return service.list().stream()
                .map(OrganizationDtos.Response::from)
                .toList();
    }

    @PostMapping
    public ResponseEntity<OrganizationService.CreatedOrg> create(
            @Valid @RequestBody OrganizationDtos.CreateRequest request) {
        var created = service.createOrg(request.name());

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{organizationId}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{organizationId}")
    public ResponseEntity<OrganizationDtos.Response> get(
            @PathVariable("organizationId") UUID organizationId) {
        return ResponseEntity.of(
                service.find(organizationId).map(OrganizationDtos.Response::from)
        );
    }
}
