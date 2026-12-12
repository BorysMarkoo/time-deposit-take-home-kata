package org.ikigaidigital.application.service;

import org.ikigaidigital.application.port.in.UpdateBalancesUseCase;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDepositCalculator;

import java.time.LocalDate;

/**
 * Runs the existing calculator over all deposits. The repository hands them over in chunks;
 * that is safe because every deposit is calculated on its own.
 */
public class UpdateBalancesService implements UpdateBalancesUseCase {

    private final TimeDepositRepository repository;
    private final TimeDepositCalculator calculator;

    public UpdateBalancesService(TimeDepositRepository repository, TimeDepositCalculator calculator) {
        this.repository = repository;
        this.calculator = calculator;
    }

    @Override
    public void updateBalances(LocalDate asOfDate) {
        repository.updateAll(chunk -> calculator.updateBalance(chunk, asOfDate));
    }
}
