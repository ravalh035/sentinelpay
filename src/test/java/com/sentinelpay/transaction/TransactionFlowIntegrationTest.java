package com.sentinelpay.transaction;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end slice over the real application context (H2 + Flyway + security):
 * log in with a seeded user, then submit transactions and assert the fraud
 * engine's decisions and the 401 on anonymous access.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TransactionFlowIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    private String login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("token").asText();
    }

    @Test
    void anonymousAccessIsRejected() throws Exception {
        mockMvc.perform(get("/api/transactions?accountNumber=ACCT1000000001"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void cleanDomesticTransactionIsApproved() throws Exception {
        String token = login("user@sentinelpay.dev", "user12345");
        mockMvc.perform(post("/api/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"accountNumber":"ACCT1000000001","amount":750.00,
                                 "originCountry":"IN","merchantId":"MERCH-GROCERY","merchantCategory":"grocery"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.decision").value("APPROVE"))
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void blacklistedForeignTransactionIsDeclined() throws Exception {
        String token = login("user@sentinelpay.dev", "user12345");
        MvcResult result = mockMvc.perform(post("/api/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"accountNumber":"ACCT1000000002","amount":250000.00,
                                 "originCountry":"RU","merchantId":"MERCH-DARKBAZAAR","merchantCategory":"gambling"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.decision").value("DECLINE"))
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(body.get("riskScore").asInt()).isGreaterThanOrEqualTo(80);
        assertThat(body.get("triggeredRules").toString()).contains("BLACKLISTED_MERCHANT");
    }

    @Test
    void validationErrorReturnsProblemDetail() throws Exception {
        String token = login("user@sentinelpay.dev", "user12345");
        mockMvc.perform(post("/api/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"accountNumber":"","amount":-5,"originCountry":"India","merchantId":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"));
    }
}
