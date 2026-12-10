package ir.savarban.business.dev;

import ir.savarban.business.catalog.ProductDtos;
import ir.savarban.business.catalog.ProductRepository;
import ir.savarban.business.catalog.ProductService;
import ir.savarban.business.customer.CustomerDtos;
import ir.savarban.business.customer.CustomerRepository;
import ir.savarban.business.customer.CustomerService;
import ir.savarban.business.organization.Branch;
import ir.savarban.business.organization.BranchRepository;
import ir.savarban.business.organization.Organization;
import ir.savarban.business.organization.OrganizationRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.*;

/**
 * Local-only fixtures. Repeat calls are idempotent, and nothing here runs outside
 * the {@code local} profile. Production tenants are created by onboarding, not by seed.
 */
@RestController
@Profile("local")
@RequestMapping("/api/v1/dev")
public class LocalSeedController {

    public static final UUID DEMO_ORGANIZATION_ID = UUID.fromString("11111111-1111-4111-8111-111111111111");
    private static final UUID DEMO_BRANCH_ID = UUID.fromString("22222222-4222-8222-2222-222222222222");
    private static final String DEMO_ORGANIZATION_SLUG = "demo-workshop";

    private final OrganizationRepository organizations;
    private final BranchRepository branches;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final CustomerService customers;
    private final ProductService products;

    public LocalSeedController(OrganizationRepository organizations, BranchRepository branches,
                               CustomerRepository customerRepository, ProductRepository productRepository,
                               CustomerService customers, ProductService products) {
        this.organizations = organizations;
        this.branches = branches;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.customers = customers;
        this.products = products;
    }

    @PostMapping("/seed")
    public Map<String, Object> seed() {
        var organization = organizations.findById(DEMO_ORGANIZATION_ID)
                .orElseGet(() -> organizations.save(new Organization(DEMO_ORGANIZATION_ID,
                        "کارگاه نمونه سواربان", DEMO_ORGANIZATION_SLUG, "IRR")));

        var branch = branches.findAllByOrganizationIdOrderByNameAsc(organization.getId()).stream()
                .filter(b -> "MAIN".equals(b.getCode()))
                .findFirst()
                .orElseGet(() -> branches.save(new Branch(DEMO_BRANCH_ID, organization.getId(),
                        "شعبه مرکزی", "MAIN", "تهران", null)));

        if (!customerRepository.existsByOrganizationIdAndMobile(organization.getId(), "09120000000")) {
            customers.create(organization.getId(), new CustomerDtos.CreateRequest(
                    "مشتری نمونه", "09120000000", null, branch.getId(), "داده آزمایشی"));
        }

        if (!productRepository.existsByOrganizationIdAndSku(organization.getId(), "SVC-OIL")) {
            products.create(organization.getId(), new ProductDtos.CreateRequest(
                    "تعویض روغن", "SVC-OIL", new BigDecimal("850000"), "IRR", true));
        }

        return Map.of("organizationId", organization.getId(),
                "branchId", branch.getId(),
                "note", "Local fixtures only. Repeat calls do not create duplicates.");
    }
}
