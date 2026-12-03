
package com.example.fake_coupang.order;

import java.time.OffsetDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long userId,
        Long totalPrice,
        OffsetDateTime orderedAt,
        Integer estimatedDeliveryHours,
        OrderStatus status,
        List<OrderItemResponse> items
) {

    public record OrderItemResponse(
            Long id,
            Long productId,
            String productName,
            Integer orderCount,
            Long unitPrice
    ) {}
}
