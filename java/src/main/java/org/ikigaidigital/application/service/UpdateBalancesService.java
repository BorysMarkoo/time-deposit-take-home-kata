package org.ikigaidigital.application.service;

import org.ikigaidigital.application.port.in.UpdateBalancesUseCase;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDepositCalculator;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Runs the existing calculator over all deposits. The repository hands them over in chunks;
 * that is safe because every deposit is calculated on its own. Without a date, "today" comes from the clock.
 */
public class UpdateBalancesService implements UpdateBalancesUseCase {

    private final TimeDepositRepository repository;
    private final TimeDepositCalculator calculator;
    private final Clock clock;

    public UpdateBalancesService(TimeDepositRepository repository, TimeDepositCalculator calculator, Clock clock) {
        this.repository = repository;
        this.calculator = calculator;
        this.clock = clock;
    }

    @Override
    public void updateBalances(LocalDate asOfDate) {
        LocalDate date = asOfDate != null ? asOfDate : LocalDate.now(clock);
        repository.updateAll(chunk -> calculator.updateBalance(chunk, date));
    }
}
