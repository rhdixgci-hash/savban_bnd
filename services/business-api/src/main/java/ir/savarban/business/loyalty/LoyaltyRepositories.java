package ir.savarban.business.loyalty;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

interface LoyaltyAccountRepository extends JpaRepository<LoyaltyAccount, UUID> {
    Optional<LoyaltyAccount> findByOrganizationIdAndCustomerId(UUID org, UUID customer);
}

interface LoyaltyTransactionRepository extends JpaRepository<LoyaltyTransaction, UUID> {
    List<LoyaltyTransaction> findAllByOrganizationIdAndAccountIdOrderByCreatedAtDesc(UUID org, UUID account);
}
