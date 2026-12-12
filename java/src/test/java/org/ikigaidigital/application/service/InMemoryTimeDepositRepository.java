package org.ikigaidigital.application.service;

import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDeposit;

import java.util.List;
import java.util.function.Consumer;

/** Test double for the outbound port: keeps deposits in a list, ordered as given. */
class InMemoryTimeDepositRepository implements TimeDepositRepository {

    private final List<TimeDeposit> deposits;

    InMemoryTimeDepositRepository(TimeDeposit... deposits) {
        this.deposits = List.of(deposits);
    }

    @Override
    public List<TimeDeposit> findPage(int page, int size) {
        return deposits.stream().skip((long) page * size).limit(size).toList();
    }

    @Override
    public void updateAll(Consumer<List<TimeDeposit>> update) {
        update.accept(deposits);
    }
}
