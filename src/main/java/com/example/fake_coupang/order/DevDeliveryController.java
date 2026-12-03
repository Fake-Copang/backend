
package com.example.fake_coupang.order;

import com.example.fake_coupang.user.User;
import com.example.fake_coupang.user.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/orders")
public class DevDeliveryController {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public DevDeliveryController(
            OrderRepository orderRepository,
            UserRepository userRepository
    ) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    // 개발자 전용 즉시 배송 API
    @Transactional
    @PatchMapping("/{id}/dev-deliver")
    public ResponseEntity<Void> deliverNow(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id
    ) {

        // 로그인 여부 확인
        if (userId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "로그인이 필요합니다."
            );
        }

        // 현재 사용자 조회 및 권한 확인
        User user = userRepository
                .findByIdForUpdate(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "사용자 정보가 없습니다."
                        )
                );

        // 일반 사용자의 접근 차단
        if (!user.isDeveloper()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "개발자 계정만 사용할 수 있는 기능입니다."
            );
        }

        // 본인의 주문만 조회
        Order order = orderRepository
                .findByIdAndUser_Id(id, userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "주문을 찾을 수 없습니다."
                        )
                );

        // 이미 배송 완료된 주문은 그대로 유지
        if (order.getStatus() == OrderStatus.DELIVERED) {
            return ResponseEntity.noContent().build();
        }

        // 즉시 배송 완료 처리
        order.setStatus(OrderStatus.DELIVERED);

        return ResponseEntity.noContent().build();
    }
}
