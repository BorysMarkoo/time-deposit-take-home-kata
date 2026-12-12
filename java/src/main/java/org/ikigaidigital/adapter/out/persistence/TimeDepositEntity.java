package org.ikigaidigital.adapter.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Field names are the quoted camelCase column names (see the naming settings in application.yml). */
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
