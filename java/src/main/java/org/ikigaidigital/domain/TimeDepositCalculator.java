package org.ikigaidigital.domain;

import org.ikigaidigital.domain.plan.BasicPlan;
import org.ikigaidigital.domain.plan.InterestPlan;
import org.ikigaidigital.domain.plan.PremiumPlan;
import org.ikigaidigital.domain.plan.StudentPlan;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

/**
 * Adds one month of interest to each deposit. The interest rule is chosen by plan type;
 * unknown plan types (matched case-sensitively) earn nothing.
 */
public class TimeDepositCalculator {

    private static final InterestPlan NO_INTEREST = (deposit, ageInDays) -> 0;

    private final Map<String, InterestPlan> plans = Map.of(
            "basic", new BasicPlan(),
            "student", new StudentPlan(),
            "premium", new PremiumPlan());

    public void updateBalance(List<TimeDeposit> deposits, LocalDate asOfDate) {
        for (TimeDeposit deposit : deposits) {
            long age = ChronoUnit.DAYS.between(deposit.getOpenedDate(), asOfDate);
            double interest = plans.getOrDefault(deposit.getPlanType(), NO_INTEREST)
                    .monthlyInterest(deposit, age);

            double roundedInterest = new BigDecimal(interest).setScale(2, RoundingMode.HALF_UP).doubleValue();
            deposit.setBalance(deposit.getBalance() + roundedInterest);
            if (interest > 0) {
                deposit.setLastInterestAppliedDate(asOfDate);
            }
        }
    }
}
