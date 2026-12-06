package nawal.enset.ma.order.query.dtos;

import java.math.BigDecimal;

public record OrderLineResponse(String id, String productId, int quantity, BigDecimal unitPrice, BigDecimal discount) { }
