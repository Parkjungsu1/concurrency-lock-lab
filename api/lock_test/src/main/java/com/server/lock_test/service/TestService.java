package com.server.lock_test.service;

import com.server.lock_test.Repository.Test1Repository;
import com.server.lock_test.Repository.Test2Repository;
import com.server.lock_test.Repository.Test3Repository;
import com.server.lock_test.dto.TestRequest;
import com.server.lock_test.entity.Test1;
import com.server.lock_test.entity.Test2;
import com.server.lock_test.entity.Test3;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TestService {

    private final Test1Repository test1Repository;
    private final Test2Repository test2Repository;
    private final Test3Repository test3Repository;

    // test/1 - 락 없음 (test1 테이블)
    // 그냥 조회 후 변경. 동시에 여러 요청이 들어오면 같은 수량을 읽고 각자 계산해
    // 덮어쓰기 때문에 갱신 손실(lost update)이 발생한다.
    @Transactional
    public void test1(TestRequest req) {
        Test1 product = test1Repository.findById(req.getId().longValue())
                .orElseThrow(() -> new IllegalArgumentException("상품 없음"));
        product.change(req.getNumber());
    }

    // test/2 - 비관적 락 (test2 테이블)
    // 조회 시점에 DB 행 락(SELECT ... FOR UPDATE)을 걸어 동시 요청을 순차 처리한다.
    // 락을 먼저 잡은 트랜잭션이 끝날 때까지 나머지는 대기하므로 갱신 손실이 없다.
    @Transactional
    public void test2(TestRequest req) {
        Test2 product = test2Repository.findByIdWithPessimisticLock(req.getId().longValue())
                .orElseThrow(() -> new IllegalArgumentException("상품 없음"));
        product.change(req.getNumber());
    }

    // test/3 - 낙관적 락 (test3 테이블, @Version)
    // 락을 걸지 않고 조회한 뒤, 커밋 시 version 값으로 충돌을 감지한다.
    // 중간에 다른 트랜잭션이 먼저 수정했다면 version이 달라져
    // ObjectOptimisticLockingFailureException이 발생한다. (DB 락은 사용하지 않음)
    @Transactional
    public void test3(TestRequest req) {
        Test3 product = test3Repository.findById(req.getId().longValue())
                .orElseThrow(() -> new IllegalArgumentException("상품 없음"));
        product.change(req.getNumber());
    }
}
