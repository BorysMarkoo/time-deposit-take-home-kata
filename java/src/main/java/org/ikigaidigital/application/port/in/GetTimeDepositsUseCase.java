package org.ikigaidigital.application.port.in;

import java.util.List;
import org.ikigaidigital.domain.TimeDeposit;

public interface GetTimeDepositsUseCase {

    List<TimeDeposit> getTimeDeposits(int page, int size);
}
