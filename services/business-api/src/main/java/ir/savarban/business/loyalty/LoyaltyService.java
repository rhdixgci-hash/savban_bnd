package ir.savarban.business.loyalty;

import ir.savarban.business.customer.CustomerRepository;
import ir.savarban.business.shared.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class LoyaltyService {
    private final LoyaltyAccountRepository accounts;
    private final LoyaltyTransactionRepository transactions;
    private final CustomerRepository customers;

    public LoyaltyService(LoyaltyAccountRepository a, LoyaltyTransactionRepository t, CustomerRepository c) {
        accounts = a;
        transactions = t;
        customers = c;
    }

    @Transactional
    public Map<String, Object> post(UUID org, UUID customerId, long delta, String type, String description) {
        customers.findByIdAndOrganizationId(customerId, org)
                .orElseThrow(() -> new NotFoundException("Customer not found in this organization"));
        var account = accounts.findByOrganizationIdAndCustomerId(org, customerId)
                .orElseGet(() -> accounts.save(new LoyaltyAccount(org, customerId)));
        account.apply(delta);
        var saved = transactions.save(new LoyaltyTransaction(org, account.getId(), delta, type, description));
        return Map.of("accountId", account.getId(), "customerId", customerId, "balance", account.getBalance(),
                "transactionId", saved.getId(), "pointsDelta", delta);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> balance(UUID org, UUID customerId) {
        var a = accounts.findByOrganizationIdAndCustomerId(org, customerId)
                .orElseThrow(() -> new NotFoundException("Loyalty account not found"));
        var history = transactions.findAllByOrganizationIdAndAccountIdOrderByCreatedAtDesc(org, a.getId());
        return Map.of("customerId", customerId, "balance", a.getBalance(), "transactions", history.stream()
                .map(t -> Map.of("id", t.getId(), "pointsDelta", t.getPointsDelta(), "type", t.getType(),
                        "description", t.getDescription() == null ? "" : t.getDescription(), "createdAt", t.getCreatedAt())).toList());
    }
}
