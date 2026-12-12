package org.ikigaidigital.adapter.out.persistence;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.ikigaidigital.TestcontainersConfiguration;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.ikigaidigital.domain.Withdrawal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
// The adapter commits its own chunks, so the test must not wrap it in a transaction.
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class TimeDepositPersistenceAdapterTest {

    private static final LocalDate AS_OF = LocalDate.of(2024, 2, 16);

    @Autowired
    private SpringDataTimeDepositRepository depositRepository;
    @Autowired
    private SpringDataWithdrawalRepository withdrawalRepository;
    @Autowired
    private PlatformTransactionManager transactionManager;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @BeforeEach
    void storeThreeDeposits() {
        jdbc.update("DELETE FROM \"withdrawals\"");
        jdbc.update("DELETE FROM \"timeDeposits\"");
        insertDeposit(1, "basic", "10000.00", "2024-01-01", null);
        insertDeposit(2, "student", "10000.00", "2024-01-01", "2023-12-31");
        insertDeposit(3, "premium", "10000.00", "2024-01-01", null);
        insertWithdrawal(10, 1, "100.00", "2024-01-10");
        insertWithdrawal(11, 1, "50.25", "2024-01-20");
        insertWithdrawal(12, 3, "1.10", "2024-01-15");
    }

    @Test
    void findPageMapsDepositsWithTheirWithdrawals() {
        List<TimeDeposit> deposits = adapter(500).findPage(0, 10);

        assertThat(deposits).extracting(TimeDeposit::getId).containsExactly(1, 2, 3);
        TimeDeposit basic = deposits.get(0);
        assertThat(basic.getPlanType()).isEqualTo("basic");
        assertThat(basic.getBalance()).isEqualTo(10000.00);
        assertThat(basic.getOpenedDate()).isEqualTo(LocalDate.of(2024, 1, 1));
        assertThat(basic.getLastInterestAppliedDate()).isNull();
        assertThat(basic.getWithdrawals()).containsExactly(
                new Withdrawal(10, new BigDecimal("100.00"), LocalDate.of(2024, 1, 10)),
                new Withdrawal(11, new BigDecimal("50.25"), LocalDate.of(2024, 1, 20)));
        assertThat(deposits.get(1).getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2023, 12, 31));
        assertThat(deposits.get(1).getWithdrawals()).isEmpty();
        assertThat(deposits.get(2).getWithdrawals()).extracting(Withdrawal::id).containsExactly(12);
    }

    @Test
    void findPageReturnsOnlyTheRequestedPage() {
        List<TimeDeposit> deposits = adapter(500).findPage(1, 2);

        assertThat(deposits).extracting(TimeDeposit::getId).containsExactly(3);
    }

    @Test
    void findPageLoadsWithdrawalsOfAllDepositsInOneQuery() {
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        adapter(500).findPage(0, 10);

        assertThat(statistics.getPrepareStatementCount())
                .as("one query for the deposits, one for all their withdrawals")
                .isEqualTo(2);
    }

    @ParameterizedTest(name = "chunk size {0}")
    @ValueSource(ints = {1, 2, 1000})
    void updateAllStoresTheSameResultsWhateverTheChunkSize(int chunkSize) {
        List<Integer> chunkSizes = new ArrayList<>();

        adapter(chunkSize).updateAll(chunk -> {
            chunkSizes.add(chunk.size());
            new TimeDepositCalculator().updateBalance(chunk, AS_OF);
        });

        assertThat(chunkSizes).allSatisfy(size -> assertThat(size).isLessThanOrEqualTo(chunkSize));
        assertThat(chunkSizes.stream().mapToInt(Integer::intValue).sum()).isEqualTo(3);
        assertThat(storedRow(1)).containsEntry("balance", new BigDecimal("10008.33"))
                .containsEntry("lastInterestAppliedDate", java.sql.Date.valueOf(AS_OF));
        assertThat(storedRow(2)).containsEntry("balance", new BigDecimal("10025.00"))
                .containsEntry("lastInterestAppliedDate", java.sql.Date.valueOf(AS_OF));
        assertThat(storedRow(3)).containsEntry("balance", new BigDecimal("10041.67"))
                .containsEntry("lastInterestAppliedDate", java.sql.Date.valueOf(AS_OF));
    }

    @Test
    void updateAllWritesAChunkAsOneJdbcBatch() {
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        adapter(1000).updateAll(chunk -> new TimeDepositCalculator().updateBalance(chunk, AS_OF));

        assertThat(statistics.getEntityUpdateCount()).isEqualTo(3);
        assertThat(statistics.getPrepareStatementCount())
                .as("select deposits, select withdrawals, one batched update for all 3 rows")
                .isEqualTo(3);
    }

    @Test
    void updateAllPassesWithdrawalsToTheUpdate() {
        List<Integer> withdrawalCounts = new ArrayList<>();

        adapter(500).updateAll(chunk -> chunk.forEach(d -> withdrawalCounts.add(d.getWithdrawals().size())));

        assertThat(withdrawalCounts).containsExactly(2, 0, 1);
    }

    @Test
    void updateAllStoresBalanceRoundedHalfUpToCents() {
        adapter(500).updateAll(chunk -> chunk.forEach(d -> d.setBalance(d.getBalance() + 0.005)));

        assertThat(storedRow(1)).containsEntry("balance", new BigDecimal("10000.01"));
    }

    private TimeDepositPersistenceAdapter adapter(int chunkSize) {
        return new TimeDepositPersistenceAdapter(depositRepository, withdrawalRepository, transactionManager, chunkSize);
    }

    private Map<String, Object> storedRow(int id) {
        return jdbc.queryForMap(
                "SELECT \"balance\", \"lastInterestAppliedDate\" FROM \"timeDeposits\" WHERE \"id\" = ?", id);
    }

    private void insertDeposit(int id, String planType, String balance, String openedDate, String lastInterestAppliedDate) {
        jdbc.update("INSERT INTO \"timeDeposits\" (\"id\", \"planType\", \"balance\", \"openedDate\", \"lastInterestAppliedDate\") "
                        + "VALUES (?, ?, ?, ?, ?)",
                id, planType, new BigDecimal(balance), LocalDate.parse(openedDate),
                lastInterestAppliedDate == null ? null : LocalDate.parse(lastInterestAppliedDate));
    }

    private void insertWithdrawal(int id, int timeDepositId, String amount, String date) {
        jdbc.update("INSERT INTO \"withdrawals\" (\"id\", \"timeDepositId\", \"amount\", \"date\") VALUES (?, ?, ?, ?)",
                id, timeDepositId, new BigDecimal(amount), LocalDate.parse(date));
    }
}
