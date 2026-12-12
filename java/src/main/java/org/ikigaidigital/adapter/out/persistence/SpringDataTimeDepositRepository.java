package org.ikigaidigital.adapter.out.persistence;

import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataTimeDepositRepository extends JpaRepository<TimeDepositEntity, Integer> {

    /** Returns a List rather than a Page, so no extra count query is run. */
    List<TimeDepositEntity> findAllByOrderByIdAsc(Pageable pageable);

    /** Keyset pagination: stays fast on deep pages, unlike OFFSET. */
    List<TimeDepositEntity> findByIdGreaterThanOrderByIdAsc(int id, Limit limit);
}
