package org.ikigaidigital.application.service;

import org.ikigaidigital.domain.TimeDeposit;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class GetTimeDepositsServiceTest {

    @Test
    void returnsTheRequestedPage() {
        LocalDate opened = LocalDate.of(2024, 1, 1);
        var repository = new InMemoryTimeDepositRepository(
                new TimeDeposit(1, "basic", 100.00, opened),
                new TimeDeposit(2, "basic", 200.00, opened),
                new TimeDeposit(3, "basic", 300.00, opened));

        var page = new GetTimeDepositsService(repository).getTimeDeposits(1, 2);

        assertThat(page).extracting(TimeDeposit::getId).containsExactly(3);
    }
}
