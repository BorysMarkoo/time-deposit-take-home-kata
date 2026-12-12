package org.ikigaidigital.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.ikigaidigital.application.port.in.GetTimeDepositsUseCase;
import org.ikigaidigital.application.port.in.UpdateBalancesUseCase;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/time-deposits")
@Tag(name = "Time deposits")
class TimeDepositController {

    private final GetTimeDepositsUseCase getTimeDeposits;
    private final UpdateBalancesUseCase updateBalances;
    private final Clock clock;

    TimeDepositController(GetTimeDepositsUseCase getTimeDeposits, UpdateBalancesUseCase updateBalances, Clock clock) {
        this.getTimeDeposits = getTimeDeposits;
        this.updateBalances = updateBalances;
        this.clock = clock;
    }

    @GetMapping
    @Operation(summary = "List time deposits with their withdrawals",
            description = "Ordered by id. Paged so a response never holds the whole table.")
    @ApiResponse(responseCode = "200", description = "One page of deposits")
    @ApiResponse(responseCode = "400", description = "page or size out of range")
    List<TimeDepositResponse> getTimeDeposits(
            @Parameter(description = "Zero-based page number")
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Deposits per page (1 to 1000)")
            @RequestParam(defaultValue = "100") @Min(1) @Max(1000) int size) {
        return getTimeDeposits.getTimeDeposits(page, size).stream()
                .map(TimeDepositResponse::from)
                .toList();
    }

    @PostMapping("/balance-updates")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update the balances of all time deposits",
            description = "Adds one month of interest to every eligible deposit. Not idempotent: "
                    + "every call adds interest again, even for the same date.")
    @ApiResponse(responseCode = "204", description = "All balances updated")
    @ApiResponse(responseCode = "400", description = "asOfDate is not a YYYY-MM-DD date")
    void updateBalances(
            @Parameter(description = "As-of date (YYYY-MM-DD). Defaults to today on the server.", example = "2024-06-30")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate) {
        updateBalances.updateBalances(asOfDate != null ? asOfDate : LocalDate.now(clock));
    }
}
