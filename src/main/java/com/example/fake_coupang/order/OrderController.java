package com.example.fake_coupang.order;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // 주문 생성
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @AuthenticationPrincipal Long userId,
            @RequestBody OrderRequest request
    ) {
        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "주문 정보가 없습니다."
            );
        }

        // 프론트에서 전달된 userId는 사용하지 않음
        OrderRequest authenticatedRequest =
                new OrderRequest(
                        userId,
                        request.items()
                );

        return ResponseEntity.ok(
                orderService.createOrder(authenticatedRequest)
        );
    }

    // 내 주문 목록 조회
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders(
            @AuthenticationPrincipal Long userId
    ) {
        return ResponseEntity.ok(
                orderService.getOrdersByUserId(userId)
        );
    }

    // 내 주문 단건 조회
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id
    ) {
        OrderResponse order = orderService.getOrder(id);

        // 다른 사용자의 주문에 접근하는 것을 방지
        if (!Objects.equals(order.userId(), userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "주문 없음"
            );
        }

        return ResponseEntity.ok(order);
    }
}