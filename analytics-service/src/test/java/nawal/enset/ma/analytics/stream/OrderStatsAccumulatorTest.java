package nawal.enset.ma.analytics.stream;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class OrderStatsAccumulatorTest {

    @Test
    void emptyAccumulatorStartsAtZero() {
        OrderStatsAccumulator empty = OrderStatsAccumulator.empty();

        assertThat(empty.orderCount()).isZero();
        assertThat(empty.totalAmount()).isEqualByComparingTo("0");
    }

    @Test
    void addingAmountsIncrementsCountAndSumsTotals() {
        OrderStatsAccumulator result = OrderStatsAccumulator.empty()
                .add(new BigDecimal("10.50"))
                .add(new BigDecimal("4.50"))
                .add(new BigDecimal("0.00"));

        assertThat(result.orderCount()).isEqualTo(3);
        assertThat(result.totalAmount()).isEqualByComparingTo("15.00");
    }

    @Test
    void accumulatorIsImmutable() {
        OrderStatsAccumulator empty = OrderStatsAccumulator.empty();

        empty.add(BigDecimal.TEN);

        assertThat(empty).isEqualTo(OrderStatsAccumulator.empty());
    }
}
