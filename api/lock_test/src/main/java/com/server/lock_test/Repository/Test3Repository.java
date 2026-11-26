package com.server.lock_test.Repository;

import com.server.lock_test.entity.Test3;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Test3Repository extends JpaRepository<Test3, Long> {
    // 별도 락 메서드 불필요. @Version 이 커밋 시점에 자동으로 충돌을 감지한다.
}
