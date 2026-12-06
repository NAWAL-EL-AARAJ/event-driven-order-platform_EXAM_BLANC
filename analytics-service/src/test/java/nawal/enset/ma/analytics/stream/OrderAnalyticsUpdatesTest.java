package nawal.enset.ma.analytics.stream;

import static org.assertj.core.api.Assertions.assertThat;

import nawal.enset.ma.analytics.dto.OrderWindowStats;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

class OrderAnalyticsUpdatesTest {
    private static final Instant START = Instant.parse("2026-01-01T00:00:00Z");

    @Test
    void latestReturnsMostRecentWindowsInChronologicalOrder() {
        OrderAnalyticsUpdates updates = new OrderAnalyticsUpdates();
        updates.publish(window(2, 1));
        updates.publish(window(0, 3));
        updates.publish(window(1, 2));

        List<OrderWindowStats> latest = updates.latest(2);

        assertThat(latest).extracting(OrderWindowStats::windowStart)
                .containsExactly(START.plusSeconds(5), START.plusSeconds(10));
    }

    @Test
    void republishingSameWindowReplacesPreviousStats() {
        OrderAnalyticsUpdates updates = new OrderAnalyticsUpdates();
        updates.publish(window(0, 1));
        updates.publish(window(0, 4));

        assertThat(updates.latest(10)).singleElement()
                .extracting(OrderWindowStats::orderCount).isEqualTo(4L);
    }

    @Test
    void keepsAtMostFiveHundredWindows() {
        OrderAnalyticsUpdates updates = new OrderAnalyticsUpdates();
        for (int i = 0; i < 510; i++) updates.publish(window(i, 1));

        List<OrderWindowStats> latest = updates.latest(1000);

        assertThat(latest).hasSize(500);
        assertThat(latest.get(0).windowStart()).isEqualTo(START.plusSeconds(10L * 5));
    }

    @Test
    void subscribeReturnsAnOpenEmitter() {
        OrderAnalyticsUpdates updates = new OrderAnalyticsUpdates();
        updates.publish(window(0, 1));

        SseEmitter emitter = updates.subscribe();

        assertThat(emitter).isNotNull();
        assertThat(emitter.getTimeout()).isZero();
    }

    private static OrderWindowStats window(int index, long count) {
        Instant start = START.plusSeconds(index * 5L);
        return new OrderWindowStats(start, start.plusSeconds(5), count, BigDecimal.valueOf(count * 10));
    }
}
