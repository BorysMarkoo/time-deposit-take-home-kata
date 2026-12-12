package org.ikigaidigital.application.port.in;

import java.time.LocalDate;

public interface UpdateBalancesUseCase {

    /** @param asOfDate the as-of date, or {@code null} for today */
    void updateBalances(LocalDate asOfDate);
}
