package org.ikigaidigital.application.port.in;

import java.time.LocalDate;

/** Inbound port: apply one interest run to every stored time deposit. */
public interface UpdateBalancesUseCase {

    /** @param asOfDate the as-of date, or {@code null} for today */
    void updateBalances(LocalDate asOfDate);
}
