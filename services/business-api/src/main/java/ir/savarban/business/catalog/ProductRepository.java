package ir.savarban.business.catalog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ProductRepository extends JpaRepository<Product,UUID> {
    List<Product> findAllByOrganizationIdAndActiveTrueOrderByNameAsc(UUID organizationId);
    long countByOrganizationIdAndActiveTrue(UUID organizationId);
    boolean existsByOrganizationIdAndSku(UUID organizationId, String sku);
}
