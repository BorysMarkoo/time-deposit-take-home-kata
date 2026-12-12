package org.ikigaidigital.adapter.out.persistence;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface SpringDataTimeDepositRepository extends JpaRepository<TimeDepositEntity, Integer> {

    /** One page ordered by id; returns a List, so no extra count query is run. */
    List<TimeDepositEntity> findAllByOrderByIdAsc(Pageable pageable);

    /** Keyset pagination: the next {@code limit} deposits after {@code id}. */
    List<TimeDepositEntity> findByIdGreaterThanOrderByIdAsc(int id, Limit limit);
}
