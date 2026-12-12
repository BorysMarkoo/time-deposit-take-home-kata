package org.ikigaidigital.adapter.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Row of {@code timeDeposits}. Field names equal the column names. */
@Entity
@Table(name = "timeDeposits")
class TimeDepositEntity {

    @Id
    private Integer id;
    private String planType;
    private LocalDate openedDate;
    private LocalDate lastInterestAppliedDate;
    private BigDecimal balance;

    protected TimeDepositEntity() {
        // for JPA
    }

    Integer getId() {
        return id;
    }

    String getPlanType() {
        return planType;
    }

    LocalDate getOpenedDate() {
        return openedDate;
    }

    LocalDate getLastInterestAppliedDate() {
        return lastInterestAppliedDate;
    }

    BigDecimal getBalance() {
        return balance;
    }

    void setLastInterestAppliedDate(LocalDate lastInterestAppliedDate) {
        this.lastInterestAppliedDate = lastInterestAppliedDate;
    }

    void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
