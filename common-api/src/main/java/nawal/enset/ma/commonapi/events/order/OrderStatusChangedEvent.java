package nawal.enset.ma.commonapi.events.order;

import nawal.enset.ma.commonapi.enumirations.OrderStatus;
import java.time.LocalDateTime;

public record OrderStatusChangedEvent(
        String orderId,
        OrderStatus previousStatus,
        OrderStatus status,
        LocalDateTime changedAt) {
}
