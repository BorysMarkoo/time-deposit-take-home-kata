package org.ikigaidigital.application.port.out;

import org.ikigaidigital.domain.TimeDeposit;

import java.util.List;
import java.util.function.Consumer;

/** Outbound port: where time deposits are stored. */
public interface TimeDepositRepository {

    /** One page of deposits ordered by id, each with its withdrawals. */
    List<TimeDeposit> findPage(int page, int size);

    /**
     * Passes every stored deposit, in chunks ordered by id, to {@code update} and stores the
     * changed balances and interest dates. Each chunk is committed on its own, so memory use
     * does not depend on the number of deposits.
     */
    void updateAll(Consumer<List<TimeDeposit>> update);
}
