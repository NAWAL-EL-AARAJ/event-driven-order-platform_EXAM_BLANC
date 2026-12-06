package nawal.enset.ma.analytics.stream;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import nawal.enset.ma.analytics.dto.OrderWindowStats;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Properties;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.TestInputTopic;
import org.apache.kafka.streams.TopologyTestDriver;
import org.apache.kafka.streams.test.TestRecord;
import org.junit.jupiter.api.Test;

class OrderAnalyticsTopologyTest {
    @Test
    void countsOrdersAndTotalsInTumblingFiveSecondWindowsWithoutDuplicates() throws Exception {
        OrderAnalyticsUpdates updates = new OrderAnalyticsUpdates();
        OrderAnalyticsTopology topology = new OrderAnalyticsTopology(new ObjectMapper(), updates);
        Properties properties = new Properties();
        properties.put(StreamsConfig.APPLICATION_ID_CONFIG, "analytics-test");
        properties.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "dummy:9092");

        try (TopologyTestDriver driver = new TopologyTestDriver(topology.build(), properties)) {
            TestInputTopic<String, byte[]> input = driver.createInputTopic(OrderAnalyticsTopology.INPUT_TOPIC,
                    Serdes.String().serializer(), Serdes.ByteArray().serializer());
            pipeOrder(input, "order-1", "event-1", "10.00", Instant.parse("2026-01-01T00:00:00Z"));
            pipeOrder(input, "order-1", "event-1", "10.00", Instant.parse("2026-01-01T00:00:01Z"));
            pipeOrder(input, "order-2", "event-2", "20.00", Instant.parse("2026-01-01T00:00:03Z"));
            pipe(input, "order-2", "event-3", "OrderStatusChangedEvent", "{\"orderId\":\"order-2\",\"status\":\"ACTIVEE\"}",
                    Instant.parse("2026-01-01T00:00:04Z"));
            pipeOrder(input, "order-3", "event-4", "5.00", Instant.parse("2026-01-01T00:00:05Z"));
        }

        List<OrderWindowStats> windows = updates.latest(20);
        assertThat(windows).hasSize(2);
        assertThat(windows.get(0).orderCount()).isEqualTo(2);
        assertThat(windows.get(0).totalAmount()).isEqualByComparingTo("30.00");
        assertThat(Duration.between(windows.get(0).windowStart(), windows.get(0).windowEnd())).isEqualTo(Duration.ofSeconds(5));
        assertThat(windows.get(1).orderCount()).isEqualTo(1);
        assertThat(windows.get(1).totalAmount()).isEqualByComparingTo("5.00");
    }

    private void pipeOrder(TestInputTopic<String, byte[]> input, String orderId, String eventId,
                           String total, Instant timestamp) throws Exception {
        pipe(input, orderId, eventId, "OrderCreatedEvent",
                "{\"orderId\":\"" + orderId + "\",\"totalAmount\":" + total + ",\"lines\":[]}", timestamp);
    }

    private void pipe(TestInputTopic<String, byte[]> input, String key, String eventId, String eventType,
                      String json, Instant timestamp) {
        RecordHeaders headers = new RecordHeaders();
        headers.add("event-id", eventId.getBytes(StandardCharsets.UTF_8));
        headers.add("event-type", eventType.getBytes(StandardCharsets.UTF_8));
        input.pipeInput(new TestRecord<>(key, json.getBytes(StandardCharsets.UTF_8), headers, timestamp));
    }
}
