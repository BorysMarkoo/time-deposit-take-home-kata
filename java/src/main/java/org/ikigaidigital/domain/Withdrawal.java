package org.ikigaidigital.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Money taken out of a time deposit. Stored and returned; not used by the interest calculation. */
public record Withdrawal(int id, BigDecimal amount, LocalDate date) {
}
