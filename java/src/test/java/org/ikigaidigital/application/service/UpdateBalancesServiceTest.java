package org.ikigaidigital.application.service;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class UpdateBalancesServiceTest {

    private static final LocalDate OPENED = LocalDate.of(2024, 1, 1);
    private static final LocalDate TODAY = LocalDate.of(2024, 2, 20);
    private static final Clock CLOCK = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    @Test
    void appliesOneInterestRunToEveryStoredDepositAsOfTheGivenDate() {
        LocalDate asOfDate = LocalDate.of(2024, 2, 16);
        TimeDeposit basic = new TimeDeposit(1, "basic", 10000.00, OPENED);
        TimeDeposit premium = new TimeDeposit(2, "premium", 10000.00, OPENED);
        TimeDeposit unknown = new TimeDeposit(3, "gold", 10000.00, OPENED);
        var service = new UpdateBalancesService(
                new InMemoryTimeDepositRepository(basic, premium, unknown), new TimeDepositCalculator(), CLOCK);

        service.updateBalances(asOfDate);

        assertThat(basic.getBalance()).isEqualTo(10008.33);
        assertThat(premium.getBalance()).isEqualTo(10041.67);
        assertThat(unknown.getBalance()).isEqualTo(10000.00);
        assertThat(basic.getLastInterestAppliedDate()).isEqualTo(asOfDate);
        assertThat(unknown.getLastInterestAppliedDate()).isNull();
    }

    @Test
    void usesTodayFromTheClockWhenNoDateIsGiven() {
        TimeDeposit basic = new TimeDeposit(1, "basic", 10000.00, OPENED);
        var service = new UpdateBalancesService(
                new InMemoryTimeDepositRepository(basic), new TimeDepositCalculator(), CLOCK);

        service.updateBalances(null);

        assertThat(basic.getBalance()).isEqualTo(10008.33);
        assertThat(basic.getLastInterestAppliedDate()).isEqualTo(TODAY);
    }
}
