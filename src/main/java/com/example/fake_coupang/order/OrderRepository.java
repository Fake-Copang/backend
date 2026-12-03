
package com.example.fake_coupang.order;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface OrderRepository
        extends JpaRepository<Order, Long> {

    // 사용자 주문 목록 조회
    List<Order> findByUser_Id(Long userId);

    // 자동 배송 상태 변경 대상 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Order> findByStatusIn(
            List<OrderStatus> statuses
    );

    // 본인의 특정 주문 조회 및 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Order> findByIdAndUser_Id(
            Long id,
            Long userId
    );
}
