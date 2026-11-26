package com.server.lock_test.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// test/2 - 비관적 락 테스트용. 테이블명 test2.
// 락은 조회 쿼리(SELECT ... FOR UPDATE)로 걸므로 엔티티에는 version 이 필요 없다.
@Entity
@Table(name = "test2")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Test2 {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int quantity;

    public Test2(int quantity) { this.quantity = quantity; }

    public void change(int number) {
        if (quantity + number < 0) throw new IllegalStateException("재고 없음");
        quantity += number;
    }
}
