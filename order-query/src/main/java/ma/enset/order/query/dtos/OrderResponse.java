package ma.enset.order.query.dtos;

import ma.enset.commonapi.enumirations.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(String id, String customerId, LocalDateTime orderDate, LocalDateTime deliveryDate,
                            String deliveryAddress, OrderStatus status, BigDecimal totalAmount, List<OrderLineResponse> lines) { }
