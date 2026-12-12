package org.ikigaidigital.domain.plan;

import org.ikigaidigital.domain.TimeDeposit;

/**
 * Interest rule of one plan type. Add a new plan by implementing this interface
 * and registering it in {@link org.ikigaidigital.domain.TimeDepositCalculator}.
 */
public interface InterestPlan {

    /** Unrounded interest for one run; 0 when the deposit does not earn interest. */
    double monthlyInterest(TimeDeposit deposit, long ageInDays);
}
