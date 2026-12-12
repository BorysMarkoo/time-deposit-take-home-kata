package org.ikigaidigital.application.port.in;

import org.ikigaidigital.domain.TimeDeposit;

import java.util.List;

public interface GetTimeDepositsUseCase {

    List<TimeDeposit> getTimeDeposits(int page, int size);
}
