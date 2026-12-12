package org.ikigaidigital.adapter.in.web;

import org.ikigaidigital.application.port.in.GetTimeDepositsUseCase;
import org.ikigaidigital.application.port.in.UpdateBalancesUseCase;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.Withdrawal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TimeDepositController.class)
@Import(TimeDepositControllerTest.Fakes.class)
class TimeDepositControllerTest {

    private static final LocalDate TODAY = LocalDate.of(2024, 7, 1);

    @Autowired
    private MockMvc mvc;
    @Autowired
    private FakeGetTimeDeposits getTimeDeposits;
    @Autowired
    private FakeUpdateBalances updateBalances;

    @Test
    void listsDepositsWithTheirWithdrawals() throws Exception {
        mvc.perform(get("/api/time-deposits"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [
                          {
                            "id": 1,
                            "planType": "basic",
                            "balance": 10008.33,
                            "openedDate": "2024-01-01",
                            "lastInterestAppliedDate": "2024-02-16",
                            "withdrawals": [ { "id": 7, "amount": 100.50, "date": "2024-01-10" } ]
                          },
                          {
                            "id": 2,
                            "planType": "gold",
                            "balance": 500.00,
                            "openedDate": "2024-03-01",
                            "lastInterestAppliedDate": null,
                            "withdrawals": []
                          }
                        ]
                        """, true));
    }

    @Test
    void writesMoneyWithTwoDecimals() throws Exception {
        String body = mvc.perform(get("/api/time-deposits")).andReturn().getResponse().getContentAsString();

        assertThat(body).contains("\"balance\":500.00").contains("\"amount\":100.50");
    }

    @Test
    void listsFirstHundredDepositsByDefault() throws Exception {
        mvc.perform(get("/api/time-deposits")).andExpect(status().isOk());

        assertThat(getTimeDeposits.page).isZero();
        assertThat(getTimeDeposits.size).isEqualTo(100);
    }

    @Test
    void passesRequestedPageAndSize() throws Exception {
        mvc.perform(get("/api/time-deposits").param("page", "3").param("size", "1000"))
                .andExpect(status().isOk());

        assertThat(getTimeDeposits.page).isEqualTo(3);
        assertThat(getTimeDeposits.size).isEqualTo(1000);
    }

    @ParameterizedTest(name = "{0} is rejected")
    @ValueSource(strings = {"page=-1", "size=0", "size=1001"})
    void rejectsPagingOutsideTheLimits(String query) throws Exception {
        mvc.perform(get("/api/time-deposits?" + query)).andExpect(status().isBadRequest());
    }

    @Test
    void updatesBalancesAsOfTheGivenDate() throws Exception {
        mvc.perform(post("/api/time-deposits/balance-updates").param("asOfDate", "2024-06-30"))
                .andExpect(status().isNoContent());

        assertThat(updateBalances.asOfDate).isEqualTo(LocalDate.of(2024, 6, 30));
    }

    @Test
    void updatesBalancesAsOfTodayWhenNoDateIsGiven() throws Exception {
        mvc.perform(post("/api/time-deposits/balance-updates"))
                .andExpect(status().isNoContent());

        assertThat(updateBalances.asOfDate).isEqualTo(TODAY);
    }

    @Test
    void rejectsADateThatIsNotIsoFormatted() throws Exception {
        mvc.perform(post("/api/time-deposits/balance-updates").param("asOfDate", "30/06/2024"))
                .andExpect(status().isBadRequest());
    }

    static class FakeGetTimeDeposits implements GetTimeDepositsUseCase {
        int page;
        int size;

        @Override
        public List<TimeDeposit> getTimeDeposits(int page, int size) {
            this.page = page;
            this.size = size;
            return List.of(
                    new TimeDeposit(1, "basic", 10008.33, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 2, 16),
                            List.of(new Withdrawal(7, new BigDecimal("100.50"), LocalDate.of(2024, 1, 10)))),
                    new TimeDeposit(2, "gold", 500.0, LocalDate.of(2024, 3, 1)));
        }
    }

    static class FakeUpdateBalances implements UpdateBalancesUseCase {
        LocalDate asOfDate;

        @Override
        public void updateBalances(LocalDate asOfDate) {
            this.asOfDate = asOfDate;
        }
    }

    @TestConfiguration
    static class Fakes {

        @Bean
        Clock clock() {
            return Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        }

        @Bean
        FakeGetTimeDeposits getTimeDeposits() {
            return new FakeGetTimeDeposits();
        }

        @Bean
        FakeUpdateBalances updateBalances() {
            return new FakeUpdateBalances();
        }
    }
}
