package org.ikigaidigital.application.port.in;

import org.ikigaidigital.domain.TimeDeposit;

import java.util.List;

/** Inbound port: read stored time deposits, one page at a time. */
public interface GetTimeDepositsUseCase {

    List<TimeDeposit> getTimeDeposits(int page, int size);
}
