package nawal.enset.ma.analytics.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderWindowStats(Instant windowStart, Instant windowEnd, long orderCount, BigDecimal totalAmount) { }
