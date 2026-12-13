package ir.savarban.business.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    List<Product> findAllByOrganizationIdAndActiveTrueOrderByNameAsc(UUID organizationId);

    Optional<Product> findByOrganizationIdAndBarcodeAndActiveTrue(
            UUID organizationId, String barcode
    );

    Optional<Product> findByOrganizationIdAndIdAndActiveTrue(
            UUID organizationId, UUID id
    );
}
