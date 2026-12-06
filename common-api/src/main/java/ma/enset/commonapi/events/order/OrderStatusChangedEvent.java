package ma.enset.commonapi.events.order;

import ma.enset.commonapi.enumirations.OrderStatus;
import java.time.LocalDateTime;

public record OrderStatusChangedEvent(
        String orderId,
        OrderStatus previousStatus,
        OrderStatus status,
        LocalDateTime changedAt) {
}
