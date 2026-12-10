package ir.savarban.business.customer;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<BusinessCustomer, UUID> {
    List<BusinessCustomer> findAllByOrganizationIdAndActiveTrueOrderByCreatedAtDesc(UUID organizationId);
    Optional<BusinessCustomer> findByIdAndOrganizationId(UUID id, UUID organizationId);
    long countByOrganizationIdAndActiveTrue(UUID organizationId);
    boolean existsByOrganizationIdAndMobile(UUID organizationId, String mobile);
}
