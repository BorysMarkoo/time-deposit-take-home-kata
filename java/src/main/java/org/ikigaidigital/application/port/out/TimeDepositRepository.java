package org.ikigaidigital.application.port.out;

import java.util.List;
import java.util.function.Consumer;
import org.ikigaidigital.domain.TimeDeposit;

public interface TimeDepositRepository {

    List<TimeDeposit> findPage(int page, int size);

    /** Applies {@code update} chunk by chunk; each chunk commits on its own, so memory stays bounded. */
    void updateAll(Consumer<List<TimeDeposit>> update);
}
