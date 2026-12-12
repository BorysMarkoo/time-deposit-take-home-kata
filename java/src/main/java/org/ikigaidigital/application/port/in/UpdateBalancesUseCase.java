package org.ikigaidigital.application.port.in;

import java.time.LocalDate;

/** Inbound port: apply one interest run to every stored time deposit. */
public interface UpdateBalancesUseCase {

    void updateBalances(LocalDate asOfDate);
}
