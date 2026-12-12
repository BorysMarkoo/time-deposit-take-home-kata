package org.ikigaidigital.domain.plan;

import org.ikigaidigital.domain.TimeDeposit;

/** 1% a year, once the deposit is older than 30 days. */
public class BasicPlan implements InterestPlan {

    @Override
    public double monthlyInterest(TimeDeposit deposit, long ageInDays) {
        if (ageInDays > 30) {
            return deposit.getBalance() * 0.01 / 12;
        }
        return 0;
    }
}
