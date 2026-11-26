package com.server.lock_test.Repository;

import com.server.lock_test.entity.Test2;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface Test2Repository extends JpaRepository<Test2, Long> {

    // 비관적 락: 조회 시점에 DB 행에 쓰기 락(SELECT ... FOR UPDATE)을 건다.
    // 락을 잡은 트랜잭션이 끝날 때까지 다른 트랜잭션은 이 행을 읽지/쓰지 못하고 대기한다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Test2 t where t.id = :id")
    Optional<Test2> findByIdWithPessimisticLock(@Param("id") Long id);
}
