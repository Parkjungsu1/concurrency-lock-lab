package com.server.lock_test.config;

import org.hibernate.dialect.DatabaseVersion;
import org.hibernate.dialect.MySQLDialect;
import org.hibernate.dialect.RowLockStrategy;

/**
 * Hibernate 7 의 MySQLDialect 는 비관적 락에 "... for update of t1_0" (별칭 지정)
 * 구문을 생성한다. 이 FOR UPDATE OF 문법은 MySQL 8.0.1+ 전용이라 5.7 에선 문법 에러가 난다.
 *
 * 아래에서 행 락 전략을 NONE 으로 돌려 별칭 없는 평범한 "... for update" 만 생성되게 하고,
 * 혹시 별칭 경로를 타더라도 별칭을 떼도록 getForUpdateString(aliases) 도 함께 오버라이드한다.
 */
public class MySQL57Dialect extends MySQLDialect {

    public MySQL57Dialect() {
        super(DatabaseVersion.make(5, 7));
    }

    @Override
    public RowLockStrategy getWriteRowLockStrategy() {
        return RowLockStrategy.NONE;
    }

    @Override
    public RowLockStrategy getReadRowLockStrategy() {
        return RowLockStrategy.NONE;
    }

    // 별칭 경로로 들어오더라도 "of <alias>" 를 떼고 평범한 for update 만 반환
    @Override
    public String getForUpdateString(String aliases) {
        return getForUpdateString();
    }
}
