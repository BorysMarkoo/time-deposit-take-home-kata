package org.ikigaidigital.adapter.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Row of {@code withdrawals}. {@code timeDepositId} is a plain column, not a JPA association,
 * so withdrawals are only loaded when asked for (in one query per page or chunk).
 */
@Entity
@Table(name = "withdrawals")
class WithdrawalEntity {

    @Id
    private Integer id;
    private Integer timeDepositId;
    private BigDecimal amount;
    private LocalDate date;

    protected WithdrawalEntity() {
        // for JPA
    }

    Integer getId() {
        return id;
    }

    Integer getTimeDepositId() {
        return timeDepositId;
    }

    BigDecimal getAmount() {
        return amount;
    }

    LocalDate getDate() {
        return date;
    }
}
