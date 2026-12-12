package org.ikigaidigital.domain.plan;

import org.ikigaidigital.domain.TimeDeposit;

/** A new plan is a new implementation registered in {@link org.ikigaidigital.domain.TimeDepositCalculator}. */
public interface InterestPlan {

    /** Unrounded interest for one run; 0 when the deposit does not earn interest. */
    double monthlyInterest(TimeDeposit deposit, long ageInDays);
}
