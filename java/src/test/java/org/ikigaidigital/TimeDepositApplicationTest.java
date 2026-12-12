package org.ikigaidigital;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/** The whole application against a real PostgreSQL holding the seed data of the local profile. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@Import(TestcontainersConfiguration.class)
class TimeDepositApplicationTest {

    @Autowired
    private TestRestTemplate http;

    @Test
    void updatesSeededBalancesAndReturnsThem() throws Exception {
        ResponseEntity<Void> update = http.postForEntity(
                "/api/time-deposits/balance-updates?asOfDate=2024-06-30", null, Void.class);
        String deposits = http.getForObject("/api/time-deposits", String.class);

        assertThat(update.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        JSONAssert.assertEquals("""
                [
                  {"id": 1, "planType": "basic",   "balance": 10008.33,   "openedDate": "2024-01-01",
                   "lastInterestAppliedDate": "2024-06-30",
                   "withdrawals": [{"id": 1, "amount": 500.00, "date": "2024-02-10"}]},
                  {"id": 2, "planType": "student", "balance": 5012.50,    "openedDate": "2024-03-01",
                   "lastInterestAppliedDate": "2024-06-30", "withdrawals": []},
                  {"id": 3, "planType": "premium", "balance": 25104.17,   "openedDate": "2024-01-15",
                   "lastInterestAppliedDate": "2024-06-30",
                   "withdrawals": [{"id": 2, "amount": 1000.00, "date": "2024-03-05"},
                                   {"id": 3, "amount": 250.50,  "date": "2024-04-20"}]},
                  {"id": 4, "planType": "premium", "balance": 1234567.00, "openedDate": "2024-06-01",
                   "lastInterestAppliedDate": null, "withdrawals": []},
                  {"id": 5, "planType": "student", "balance": 8000.00,    "openedDate": "2023-01-01",
                   "lastInterestAppliedDate": null, "withdrawals": []},
                  {"id": 6, "planType": "gold",    "balance": 7500.00,    "openedDate": "2024-01-01",
                   "lastInterestAppliedDate": null, "withdrawals": []}
                ]
                """, deposits, JSONCompareMode.STRICT);
    }

    @Test
    void documentsExactlyTheTwoEndpoints() {
        JsonNode paths = http.getForObject("/v3/api-docs", JsonNode.class).get("paths");

        assertThat(paths.properties()).extracting(entry -> entry.getKey()).containsExactlyInAnyOrder(
                "/api/time-deposits", "/api/time-deposits/balance-updates");
        assertThat(paths.get("/api/time-deposits").has("get")).isTrue();
        assertThat(paths.get("/api/time-deposits/balance-updates").has("post")).isTrue();
    }
}
