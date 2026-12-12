package org.ikigaidigital.adapter.out.persistence;

import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDeposit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Component
class TimeDepositPersistenceAdapter implements TimeDepositRepository {

    private final SpringDataTimeDepositRepository depositRepository;
    private final SpringDataWithdrawalRepository withdrawalRepository;
    private final TransactionTemplate transaction;
    private final int chunkSize;

    TimeDepositPersistenceAdapter(SpringDataTimeDepositRepository depositRepository,
                                  SpringDataWithdrawalRepository withdrawalRepository,
                                  PlatformTransactionManager transactionManager,
                                  @Value("${time-deposits.balance-update.chunk-size}") int chunkSize) {
        this.depositRepository = depositRepository;
        this.withdrawalRepository = withdrawalRepository;
        this.transaction = new TransactionTemplate(transactionManager);
        this.chunkSize = chunkSize;
    }

    @Override
    public List<TimeDeposit> findPage(int page, int size) {
        return toDomain(depositRepository.findAllByOrderByIdAsc(PageRequest.of(page, size)));
    }

    @Override
    public void updateAll(Consumer<List<TimeDeposit>> update) {
        Integer lastId = Integer.MIN_VALUE;
        while (lastId != null) {
            int afterId = lastId;
            lastId = transaction.execute(status -> updateChunk(afterId, update));
        }
    }

    /**
     * Loads, updates and (on commit, as one JDBC batch) stores the next chunk.
     * Returns the id to continue after, or null when there is nothing left.
     */
    private Integer updateChunk(int afterId, Consumer<List<TimeDeposit>> update) {
        List<TimeDepositEntity> entities = depositRepository.findByIdGreaterThanOrderByIdAsc(afterId, Limit.of(chunkSize));
        if (entities.isEmpty()) {
            return null;
        }
        List<TimeDeposit> deposits = toDomain(entities);
        update.accept(deposits);
        for (int i = 0; i < entities.size(); i++) {
            TimeDepositMapper.copyInterestFields(deposits.get(i), entities.get(i));
        }
        return entities.size() < chunkSize ? null : entities.get(entities.size() - 1).getId();
    }

    /** Maps deposits in order, loading all their withdrawals with a single query. */
    private List<TimeDeposit> toDomain(List<TimeDepositEntity> entities) {
        if (entities.isEmpty()) {
            return List.of();
        }
        List<Integer> ids = entities.stream().map(TimeDepositEntity::getId).toList();
        Map<Integer, List<WithdrawalEntity>> withdrawalsByDeposit = withdrawalRepository
                .findByTimeDepositIdInOrderByIdAsc(ids).stream()
                .collect(Collectors.groupingBy(WithdrawalEntity::getTimeDepositId));
        return entities.stream()
                .map(entity -> TimeDepositMapper.toDomain(entity, withdrawalsByDeposit.getOrDefault(entity.getId(), List.of())))
                .toList();
    }
}
