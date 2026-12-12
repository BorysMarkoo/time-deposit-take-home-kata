package org.ikigaidigital.application.service;

import org.ikigaidigital.application.port.in.GetTimeDepositsUseCase;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDeposit;

import java.util.List;

public class GetTimeDepositsService implements GetTimeDepositsUseCase {

    private final TimeDepositRepository repository;

    public GetTimeDepositsService(TimeDepositRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<TimeDeposit> getTimeDeposits(int page, int size) {
        return repository.findPage(page, size);
    }
}
