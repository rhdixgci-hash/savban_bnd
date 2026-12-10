package ir.savarban.business;

import com.fasterxml.jackson.databind.ObjectMapper;
import ir.savarban.business.organization.Organization;
import ir.savarban.business.organization.OrganizationRepository;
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

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrganizationBranchApiTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired OrganizationRepository organizations;

    private Organization newOrganization() {
        var slug = "org-" + UUID.randomUUID();
        return organizations.save(new Organization("کسب‌وکار نمونه", slug, "IRR"));
    }

    private String createBranch(UUID organizationId, String code) throws Exception {
        var response = mvc.perform(post("/api/v1/organizations/{o}/branches", organizationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("name", "شعبه " + code, "code", code))))
                .andExpect(status().isCreated())
                .andReturn();
        return json.readTree(response.getResponse().getContentAsString()).get("id").asText();
    }

    @Test
    void organizationProfileCanBeReadAndRenamed() throws Exception {
        var org = newOrganization();

        mvc.perform(get("/api/v1/organizations/{o}", org.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("کسب‌وکار نمونه"))
                .andExpect(jsonPath("$.currency").value("IRR"));

        mvc.perform(put("/api/v1/organizations/{o}", org.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("name", "نام تازه", "currency", "USD"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("نام تازه"))
                .andExpect(jsonPath("$.currency").value("USD"));
    }

    @Test
    void branchCodesAreUniqueWithinOrganization() throws Exception {
        var org = newOrganization();
        createBranch(org.getId(), "MAIN");

        mvc.perform(post("/api/v1/organizations/{o}/branches", org.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("name", "تکراری", "code", "MAIN"))))
                .andExpect(status().isConflict());

        mvc.perform(get("/api/v1/organizations/{o}/branches", org.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void branchOfAnotherOrganizationIsNotVisible() throws Exception {
        var orgA = newOrganization();
        var orgB = newOrganization();
        var branchA = createBranch(orgA.getId(), "MAIN");

        mvc.perform(get("/api/v1/organizations/{o}/branches/{b}", orgB.getId(), branchA))
                .andExpect(status().isNotFound());
    }

    @Test
    void customerCannotBeAssignedToForeignBranch() throws Exception {
        var orgA = newOrganization();
        var orgB = newOrganization();
        var branchA = createBranch(orgA.getId(), "MAIN");

        mvc.perform(post("/api/v1/organizations/{o}/customers", orgB.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.<String, Object>of(
                                "fullName", "مشتری", "branchId", branchA))))
                .andExpect(status().isNotFound());
    }

    @Test
    void branchCanBeDeactivated() throws Exception {
        var org = newOrganization();
        var branchId = createBranch(org.getId(), "MAIN");

        mvc.perform(put("/api/v1/organizations/{o}/branches/{b}", org.getId(), branchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.<String, Object>of(
                                "name", "شعبه قدیمی", "active", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.code").value("MAIN"));
    }
}
