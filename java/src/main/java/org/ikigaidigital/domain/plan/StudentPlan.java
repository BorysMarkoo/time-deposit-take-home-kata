package org.ikigaidigital.domain.plan;

import org.ikigaidigital.domain.TimeDeposit;

/** 3% a year, while the deposit is older than 30 days and younger than 366 days. */
public class StudentPlan implements InterestPlan {

    @Override
    public double monthlyInterest(TimeDeposit deposit, long ageInDays) {
        if (ageInDays > 30 && ageInDays < 366) {
            return deposit.getBalance() * 0.03 / 12;
        }
        return 0;
    }
}
