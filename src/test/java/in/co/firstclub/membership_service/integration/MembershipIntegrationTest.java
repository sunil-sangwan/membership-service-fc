package in.co.firstclub.membership_service.integration;

import tools.jackson.databind.ObjectMapper;
import in.co.firstclub.membership_service.dto.request.SubscribeRequest;
import in.co.firstclub.membership_service.dto.request.TierChangeRequest;
import in.co.firstclub.membership_service.entity.MembershipPlan;
import in.co.firstclub.membership_service.entity.MembershipTier;
import in.co.firstclub.membership_service.repository.MembershipPlanRepository;
import in.co.firstclub.membership_service.repository.MembershipTierRepository;
import in.co.firstclub.membership_service.repository.UserMembershipRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MembershipIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired MembershipPlanRepository planRepository;
    @Autowired MembershipTierRepository tierRepository;
    @Autowired UserMembershipRepository membershipRepository;

    @BeforeEach
    void cleanSubscriptions() {
        membershipRepository.deleteAll();
    }

    @Test
    void shouldReturnSeededPlans() throws Exception {
        mockMvc.perform(get("/api/v1/plans"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(3)))
            .andExpect(jsonPath("$[*].name", containsInAnyOrder("MONTHLY", "QUARTERLY", "YEARLY")));
    }

    @Test
    void shouldReturnSeededTiersWithBenefits() throws Exception {
        mockMvc.perform(get("/api/v1/tiers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(3)))
            .andExpect(jsonPath("$[0].name", is("SILVER")))
            .andExpect(jsonPath("$[2].name", is("PLATINUM")));
    }

    @Test
    void fullSubscriptionLifecycle() throws Exception {
        MembershipPlan plan = planRepository.findByActiveTrue().get(0);
        MembershipTier silverTier = tierRepository.findAllByActiveTrueOrderByDisplayOrderAsc().get(0);
        MembershipTier goldTier = tierRepository.findAllByActiveTrueOrderByDisplayOrderAsc().get(1);

        String userId = "test-user-" + UUID.randomUUID();

        // Subscribe
        SubscribeRequest subReq = new SubscribeRequest();
        subReq.setUserId(userId);
        subReq.setPlanId(plan.getId());
        subReq.setTierId(silverTier.getId());

        MvcResult result = mockMvc.perform(post("/api/v1/subscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(subReq)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status", is("ACTIVE")))
            .andExpect(jsonPath("$.tierName", is("SILVER")))
            .andReturn();

        String subscriptionId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();

        // Get membership
        mockMvc.perform(get("/api/v1/subscriptions/user/" + userId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status", is("ACTIVE")));

        // Get benefits
        mockMvc.perform(get("/api/v1/subscriptions/user/" + userId + "/benefits"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.hasFreeDelivery", is(true)));

        // Upgrade to Gold
        TierChangeRequest upgradeReq = new TierChangeRequest();
        upgradeReq.setTargetTierId(goldTier.getId());

        mockMvc.perform(put("/api/v1/subscriptions/" + subscriptionId + "/upgrade")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(upgradeReq)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tierName", is("GOLD")));

        // Cancel
        mockMvc.perform(put("/api/v1/subscriptions/" + subscriptionId + "/cancel"))
            .andExpect(status().isNoContent());

        // Get membership should now be 404
        mockMvc.perform(get("/api/v1/subscriptions/user/" + userId))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn409WhenAlreadySubscribed() throws Exception {
        MembershipPlan plan = planRepository.findByActiveTrue().get(0);
        MembershipTier tier = tierRepository.findAllByActiveTrueOrderByDisplayOrderAsc().get(0);
        String userId = "dup-user-" + UUID.randomUUID();

        SubscribeRequest req = new SubscribeRequest();
        req.setUserId(userId);
        req.setPlanId(plan.getId());
        req.setTierId(tier.getId());

        mockMvc.perform(post("/api/v1/subscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/subscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isConflict());
    }
}
