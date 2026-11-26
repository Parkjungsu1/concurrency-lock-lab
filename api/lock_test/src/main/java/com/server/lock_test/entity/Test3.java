package com.server.lock_test.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// test/3 - 낙관적 락 테스트용. 테이블명 test3.
// @Version 컬럼으로 커밋 시 충돌을 감지한다.
@Entity
@Table(name = "test3")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Test3 {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int quantity;

    // 수정될 때마다 JPA가 자동으로 1씩 올리고, update 시 WHERE version = ? 로 충돌을 감지한다.
    @Version
    private int version;

    public Test3(int quantity) { this.quantity = quantity; }

    public void change(int number) {
        if (quantity + number < 0) throw new IllegalStateException("재고 없음");
        quantity += number;
    }
}
