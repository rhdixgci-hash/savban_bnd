package ir.savarban.business.dev;

import ir.savarban.business.customer.CustomerDtos;
import ir.savarban.business.customer.CustomerService;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

@RestController
@Profile("local")
@RequestMapping("/api/v1/dev")
public class LocalSeedController {
    private static final UUID ORGANIZATION_ID =
            UUID.fromString("5eb9d75a-c289-4986-a236-567140af5db7");

    private final CustomerService customers;
    private final JdbcTemplate jdbc;

    public LocalSeedController(CustomerService customers, JdbcTemplate jdbc) {
        this.customers = customers;
        this.jdbc = jdbc;
    }

    @PostMapping("/seed")
    @Transactional
    public Map<String, Object> seed() {
        // Serialize calls to this seed endpoint until the current transaction ends.
        jdbc.execute("select pg_advisory_xact_lock(4186005532::bigint)");

        seedCustomer("مشتری آزمایشی یک", "09120008561");
        seedCustomer("مشتری آزمایشی دو", "09120008562");
        seedCustomer("مشتری آزمایشی سه", "09120008563");

        UUID oil = seedProduct("روغن موتور", "FIX-OIL", "1850000", false, "2000000856018");
        UUID filter = seedProduct("فیلتر روغن", "FIX-FILTER", "480000", false, "2000000856025");
        UUID service = seedProduct("تعویض روغن", "FIX-OIL-SVC", "850000", true, null);

        UUID shop = seedBranch("FIX-SHOP", "فروشگاه آزمایشی", "SALES");
        UUID warehouse = seedBranch("FIX-WH", "انبار آزمایشی", "WAREHOUSE");
        UUID workshop = seedBranch("FIX-PROD", "کارگاه آزمایشی", "PRODUCTION");

        UUID shopLocation = seedLocation(shop);
        UUID warehouseLocation = seedLocation(warehouse);
        UUID workshopLocation = seedLocation(workshop);

        boolean balancesExist = Boolean.TRUE.equals(jdbc.queryForObject(
                "select to_regclass('public.inventory_balances') is not null", Boolean.class));
        if (balancesExist) {
            seedBalance(shopLocation, oil, 12L);
            seedBalance(shopLocation, filter, 5L);
            seedBalance(warehouseLocation, oil, 40L);
        }

        return Map.of(
                "organizationId", ORGANIZATION_ID,
                "branchIds", Map.of("shop", shop, "warehouse", warehouse, "workshop", workshop),
                "locationIds", Map.of("shop", shopLocation, "warehouse", warehouseLocation,
                        "workshop", workshopLocation),
                "productIds", Map.of("oil", oil, "filter", filter, "oilChange", service),
                "stock", balancesExist ? "Opening balances ensured" : "Skipped: inventory_balances does not exist"
        );
    }

    private void seedCustomer(String name, String phone) {
        // Match the actual customer table and phone column from your Flyway migration.
        boolean exists = Boolean.TRUE.equals(jdbc.queryForObject("""
            select exists (
                select 1 from public.business_customers where organization_id = ? and mobile = ?
            )
            """, Boolean.class, ORGANIZATION_ID, phone));
        if (!exists) {
            customers.create(ORGANIZATION_ID,
                    new CustomerDtos.CreateRequest(name, phone, null, null, "داده آزمایشی"));
        }
    }

    private UUID seedProduct(String name, String sku, String price, boolean service, String barcode) {
        UUID id = fixtureId("product:" + sku);
        jdbc.update("""
            insert into public.business_products
                (id, organization_id, name, sku, unit_price, currency, service_item, active, created_at, barcode)
            values (?, ?, ?, ?, ?, 'IRR', ?, true, now(), ?)
            on conflict (id) do nothing
            """, id, ORGANIZATION_ID, name, sku, new BigDecimal(price), service, barcode);
        return id;
    }

    private UUID seedBranch(String code, String name, String capability) {
        UUID id = fixtureId("branch:" + code);
        jdbc.update("""
            insert into public.business_branches (organization_id, id, code, name)
            values (?, ?, ?, ?)
            on conflict (organization_id, id) do nothing
            """, ORGANIZATION_ID, id, code, name);
        jdbc.update("""
            insert into public.business_branch_capabilities (organization_id, branch_id, capability)
            values (?, ?, ?)
            on conflict (organization_id, branch_id, capability) do nothing
            """, ORGANIZATION_ID, id, capability);
        return id;
    }

    private UUID seedLocation(UUID branchId) {
        UUID id = fixtureId("location:" + branchId + ":MAIN");
        jdbc.update("""
            insert into public.inventory_locations (organization_id, id, branch_id, code)
            values (?, ?, ?, 'MAIN')
            on conflict (organization_id, id) do nothing
            """, ORGANIZATION_ID, id, branchId);
        return id;
    }

    private void seedBalance(UUID locationId, UUID productId, long onHand) {
        jdbc.update("""
            insert into public.inventory_balances
                (organization_id, location_id, product_id, on_hand, reserved)
            values (?, ?, ?, ?, 0)
            on conflict (organization_id, location_id, product_id) do nothing
            """, ORGANIZATION_ID, locationId, productId, onHand);
    }

    private static UUID fixtureId(String key) {
        return UUID.nameUUIDFromBytes((ORGANIZATION_ID + ":local-seed:" + key)
                .getBytes(StandardCharsets.UTF_8));
    }
}
