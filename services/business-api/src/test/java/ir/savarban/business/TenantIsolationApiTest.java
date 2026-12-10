package ir.savarban.business;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * The URL organization id is a scoping key, so isolation must come from the query
 * layer and the schema. These tests prove a tenant cannot see or reference another
 * tenant's rows even when it knows the id.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TenantIsolationApiTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private String createCustomer(UUID organizationId, String fullName) throws Exception {
        var response = mvc.perform(post("/api/v1/organizations/{o}/customers", organizationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("fullName", fullName))))
                .andExpect(status().isCreated())
                .andReturn();
        return json.readTree(response.getResponse().getContentAsString()).get("id").asText();
    }

    @Test
    void customerListOnlyReturnsOwnOrganizationRows() throws Exception {
        var orgA = UUID.randomUUID();
        var orgB = UUID.randomUUID();
        createCustomer(orgA, "مشتری الف");
        createCustomer(orgB, "مشتری ب");

        mvc.perform(get("/api/v1/organizations/{o}/customers", orgA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].fullName").value("مشتری الف"));
    }

    @Test
    void customerFromAnotherOrganizationIsNotReadable() throws Exception {
        var orgA = UUID.randomUUID();
        var orgB = UUID.randomUUID();
        var foreignCustomerId = createCustomer(orgB, "مشتری ب");

        mvc.perform(get("/api/v1/organizations/{o}/customers/{c}", orgA, foreignCustomerId))
                .andExpect(status().isNotFound());
    }

    @Test
    void serviceOrderCannotReferenceForeignCustomer() throws Exception {
        var orgA = UUID.randomUUID();
        var orgB = UUID.randomUUID();
        var foreignCustomerId = createCustomer(orgB, "مشتری ب");

        mvc.perform(post("/api/v1/organizations/{o}/service-orders", orgA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("customerId", foreignCustomerId))))
                .andExpect(status().isNotFound());
    }

    @Test
    void dashboardCountsOnlyOwnOrganization() throws Exception {
        var orgA = UUID.randomUUID();
        var orgB = UUID.randomUUID();
        createCustomer(orgA, "مشتری الف");
        createCustomer(orgB, "مشتری ب");
        createCustomer(orgB, "مشتری ج");

        mvc.perform(get("/api/v1/organizations/{o}/dashboard", orgA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customers").value(1));
    }
}
