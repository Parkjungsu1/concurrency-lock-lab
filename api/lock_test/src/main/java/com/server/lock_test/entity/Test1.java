package com.server.lock_test.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// test/1 - 락 없음 테스트용. 테이블명 test1.
// @Version 이 없어야 갱신 손실(lost update)을 재현할 수 있다.
@Entity
@Table(name = "test1")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Test1 {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int quantity;

    public Test1(int quantity) { this.quantity = quantity; }

    // number 만큼 수량 변경. 양수면 증가, 음수면 감소.
    public void change(int number) {
        if (quantity + number < 0) throw new IllegalStateException("재고 없음");
        quantity += number;
    }
}
