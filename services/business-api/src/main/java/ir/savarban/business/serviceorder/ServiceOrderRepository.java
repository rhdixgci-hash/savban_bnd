package ir.savarban.business.serviceorder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ServiceOrderRepository extends JpaRepository<ServiceOrder,UUID>{
    List<ServiceOrder> findAllByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    long countByOrganizationId(UUID organizationId);
}
