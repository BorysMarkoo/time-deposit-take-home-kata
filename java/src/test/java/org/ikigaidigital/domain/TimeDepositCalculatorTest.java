package org.ikigaidigital.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Characterization tests: they pin the behaviour of the calculator as it runs in production.
 * Every expected value is a literal taken from running the original, unmodified code.
 */
class TimeDepositCalculatorTest {

    private static final LocalDate OPENED = LocalDate.of(2024, 1, 1);

    private final TimeDepositCalculator calculator = new TimeDepositCalculator();

    @ParameterizedTest(name = "{0} plan, {1} days old -> {2}")
    @CsvSource({
            "basic,    29,  10000.00",
            "basic,    30,  10000.00",
            "basic,    31,  10008.33",
            "basic,   366,  10008.33",
            "student,  29,  10000.00",
            "student,  30,  10000.00",
            "student,  31,  10025.00",
            "student, 365,  10025.00",
            "student, 366,  10000.00",
            "student, 367,  10000.00",
            "premium,  29,  10000.00",
            "premium,  30,  10000.00",
            "premium,  31,  10000.00",
            "premium,  45,  10000.00",
            "premium,  46,  10041.67",
            "premium,  47,  10041.67",
    })
    void appliesOneMonthOfInterestDependingOnPlanAndAge(String planType, int ageInDays, double expectedBalance) {
        TimeDeposit deposit = new TimeDeposit(1, planType, 10000.00, OPENED);

        calculator.updateBalance(List.of(deposit), OPENED.plusDays(ageInDays));

        assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
    }

    @ParameterizedTest(name = "plan type \"{0}\" earns nothing")
    @CsvSource({"gold", "BASIC", "Premium", "''"})
    void unknownPlanTypeEarnsNothing(String planType) {
        LocalDate previous = LocalDate.of(2024, 3, 1);
        TimeDeposit deposit = new TimeDeposit(1, planType, 10000.00, OPENED, previous);

        calculator.updateBalance(List.of(deposit), OPENED.plusDays(400));

        assertThat(deposit.getBalance()).isEqualTo(10000.00);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(previous);
    }

    @ParameterizedTest(name = "{0} plan: interest of exactly 0.125 rounds half-up to 0.13")
    @CsvSource({
            "basic,   150.00, 31, 150.13",
            "student,  50.00, 31,  50.13",
            "premium,  30.00, 46,  30.13",
    })
    void roundsInterestHalfUpToTwoDecimals(String planType, double balance, int ageInDays, double expectedBalance) {
        TimeDeposit deposit = new TimeDeposit(1, planType, balance, OPENED);

        calculator.updateBalance(List.of(deposit), OPENED.plusDays(ageInDays));

        assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
    }

    @Test
    void recordsAsOfDateWhenInterestIsApplied() {
        LocalDate asOfDate = LocalDate.of(2024, 2, 15);
        TimeDeposit deposit = new TimeDeposit(1, "basic", 1234567.00, OPENED, LocalDate.of(2024, 1, 31));

        calculator.updateBalance(List.of(deposit), asOfDate);

        assertThat(deposit.getBalance()).isEqualTo(1235595.81);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(asOfDate);
    }

    @Test
    void keepsLastInterestAppliedDateWhenNoInterestIsEarned() {
        LocalDate previous = LocalDate.of(2024, 12, 1);
        TimeDeposit deposit = new TimeDeposit(1, "student", 10000.00, OPENED, previous);

        calculator.updateBalance(List.of(deposit), OPENED.plusDays(366));

        assertThat(deposit.getBalance()).isEqualTo(10000.00);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(previous);
    }

    @Test
    void leavesLastInterestAppliedDateEmptyForYoungDeposit() {
        TimeDeposit deposit = new TimeDeposit(1, "basic", 10000.00, OPENED);

        calculator.updateBalance(List.of(deposit), OPENED.plusDays(30));

        assertThat(deposit.getLastInterestAppliedDate()).isNull();
    }

    @Test
    void recordsDateEvenWhenInterestRoundsToZero() {
        LocalDate asOfDate = OPENED.plusDays(31);
        TimeDeposit deposit = new TimeDeposit(1, "basic", 0.50, OPENED);

        calculator.updateBalance(List.of(deposit), asOfDate);

        assertThat(deposit.getBalance()).isEqualTo(0.50);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(asOfDate);
    }

    @Test
    void updatesEveryDepositInOneCall() {
        LocalDate asOfDate = LocalDate.of(2024, 2, 16);
        TimeDeposit basic = new TimeDeposit(1, "basic", 10000.00, OPENED);
        TimeDeposit student = new TimeDeposit(2, "student", 10000.00, OPENED);
        TimeDeposit premium = new TimeDeposit(3, "premium", 10000.00, OPENED);
        TimeDeposit unknown = new TimeDeposit(4, "gold", 10000.00, OPENED);

        calculator.updateBalance(List.of(basic, student, premium, unknown), asOfDate);

        assertThat(basic.getBalance()).isEqualTo(10008.33);
        assertThat(student.getBalance()).isEqualTo(10025.00);
        assertThat(premium.getBalance()).isEqualTo(10041.67);
        assertThat(unknown.getBalance()).isEqualTo(10000.00);
    }

    /**
     * Known behaviour, kept on purpose: the calculator never reads lastInterestAppliedDate,
     * so a second run for the same date adds interest again (see ASSUMPTIONS.md).
     */
    @Test
    void secondRunForTheSameDateCompoundsInterestAgain() {
        LocalDate asOfDate = OPENED.plusDays(60);
        TimeDeposit deposit = new TimeDeposit(1, "premium", 10000.00, OPENED);

        calculator.updateBalance(List.of(deposit), asOfDate);
        calculator.updateBalance(List.of(deposit), asOfDate);

        assertThat(deposit.getBalance()).isEqualTo(10083.51);
    }
}
