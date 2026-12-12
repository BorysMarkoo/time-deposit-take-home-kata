package org.ikigaidigital.domain.plan;

import org.ikigaidigital.domain.TimeDeposit;

public class StudentPlan implements InterestPlan {

    @Override
    public double monthlyInterest(TimeDeposit deposit, long ageInDays) {
        if (ageInDays > 30 && ageInDays < 366) {
            return deposit.getBalance() * 0.03 / 12;
        }
        return 0;
    }
}
