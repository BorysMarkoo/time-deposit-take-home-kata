package org.ikigaidigital.domain.plan;

import org.ikigaidigital.domain.TimeDeposit;

/** 5% a year, once the deposit is older than 45 days. */
public class PremiumPlan implements InterestPlan {

    @Override
    public double monthlyInterest(TimeDeposit deposit, long ageInDays) {
        if (ageInDays > 45) {
            return deposit.getBalance() * 0.05 / 12;
        }
        return 0;
    }
}
