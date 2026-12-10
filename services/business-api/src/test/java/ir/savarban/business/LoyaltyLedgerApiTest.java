package ir.savarban.business;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Loyalty is a ledger: every change is an immutable transaction and the cached
 * balance must always equal the sum of its transactions.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LoyaltyLedgerApiTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private String createCustomer(UUID organizationId) throws Exception {
        var response = mvc.perform(post("/api/v1/organizations/{o}/customers", organizationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("fullName", "مشتری امتیاز"))))
                .andExpect(status().isCreated())
                .andReturn();
        return json.readTree(response.getResponse().getContentAsString()).get("id").asText();
    }

    private org.springframework.test.web.servlet.ResultActions postTransaction(
            UUID organizationId, String customerId, long delta, String type) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("pointsDelta", delta);
        body.put("type", type);
        return mvc.perform(post("/api/v1/organizations/{o}/customers/{c}/loyalty/transactions",
                        organizationId, customerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(body)));
    }

    @Test
    void earnAndRedeemAccumulateInTheLedger() throws Exception {
        var org = UUID.randomUUID();
        var customer = createCustomer(org);

        postTransaction(org, customer, 100, "EARN").andExpect(status().isCreated());
        postTransaction(org, customer, -40, "REDEEM").andExpect(status().isCreated());

        mvc.perform(get("/api/v1/organizations/{o}/customers/{c}/loyalty", org, customer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(60))
                .andExpect(jsonPath("$.transactions.length()").value(2));
    }

    @Test
    void redemptionCannotMakeTheBalanceNegative() throws Exception {
        var org = UUID.randomUUID();
        var customer = createCustomer(org);

        postTransaction(org, customer, 25, "EARN").andExpect(status().isCreated());
        postTransaction(org, customer, -100, "REDEEM").andExpect(status().isBadRequest());

        mvc.perform(get("/api/v1/organizations/{o}/customers/{c}/loyalty", org, customer))
                .andExpect(jsonPath("$.balance").value(25));
    }

    @Test
    void zeroPointTransactionIsRejected() throws Exception {
        var org = UUID.randomUUID();
        var customer = createCustomer(org);

        postTransaction(org, customer, 0, "ADJUST").andExpect(status().isBadRequest());
    }

    @Test
    void lowercaseLedgerTypeIsRejectedBeforeItReachesTheDatabase() throws Exception {
        var org = UUID.randomUUID();
        var customer = createCustomer(org);

        postTransaction(org, customer, 10, "earn").andExpect(status().isBadRequest());
    }

    @Test
    void loyaltyOfUnknownCustomerIsNotFound() throws Exception {
        var org = UUID.randomUUID();

        mvc.perform(get("/api/v1/organizations/{o}/customers/{c}/loyalty", org, UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}
