package com.server.lock_test.Repository;

import com.server.lock_test.entity.Test1;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Test1Repository extends JpaRepository<Test1, Long> {
    // 락 없음. 기본 findById 만 사용한다.
}
