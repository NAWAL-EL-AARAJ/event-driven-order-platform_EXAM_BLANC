package nawal.enset.ma.commonapi.events.order;

import nawal.enset.ma.commonapi.enumirations.OrderStatus;
import nawal.enset.ma.commonapi.order.OrderLineData;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderCreatedEvent(
        String orderId,
        LocalDateTime orderDate,
        LocalDateTime deliveryDate,
        String deliveryAddress,
        OrderStatus status,
        String customerId,
        List<OrderLineData> lines,
        BigDecimal totalAmount) {
}
