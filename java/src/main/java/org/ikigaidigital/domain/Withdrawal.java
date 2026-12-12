package org.ikigaidigital.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Not used by the interest calculation, which ignores withdrawals. */
public record Withdrawal(int id, BigDecimal amount, LocalDate date) {
}
