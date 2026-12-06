package nawal.enset.ma.analytics.stream;

import java.math.BigDecimal;

public record OrderFact(String orderId, String eventId, BigDecimal totalAmount) { }
