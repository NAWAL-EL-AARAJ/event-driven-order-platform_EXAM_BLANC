package nawal.enset.ma.analytics.stream;

import java.math.BigDecimal;

public record OrderStatsAccumulator(long orderCount, BigDecimal totalAmount) {
    public static OrderStatsAccumulator empty() { return new OrderStatsAccumulator(0, BigDecimal.ZERO); }
    public OrderStatsAccumulator add(BigDecimal amount) { return new OrderStatsAccumulator(orderCount + 1, totalAmount.add(amount)); }
}
