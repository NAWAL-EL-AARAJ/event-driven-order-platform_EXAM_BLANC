package nawal.enset.ma.analytics.stream;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import nawal.enset.ma.analytics.dto.OrderWindowStats;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.serialization.Serde;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.TimeWindows;
import org.apache.kafka.streams.kstream.Transformer;
import org.apache.kafka.streams.kstream.Windowed;
import org.apache.kafka.streams.processor.ProcessorContext;
import org.apache.kafka.streams.state.KeyValueStore;
import org.apache.kafka.streams.state.Stores;
import org.apache.kafka.streams.state.WindowStore;

public class OrderAnalyticsTopology {
    public static final String INPUT_TOPIC = "order-events";
    public static final String WINDOW_STORE = "order-stats-5s";
    private static final String DEDUPE_STORE = "seen-order-event-ids";
    private static final String AGGREGATE_KEY = "all-orders";
    private final ObjectMapper objectMapper;
    private final OrderAnalyticsUpdates updates;

    public OrderAnalyticsTopology(ObjectMapper objectMapper, OrderAnalyticsUpdates updates) {
        this.objectMapper = objectMapper; this.updates = updates;
    }

    public Topology build() {
        StreamsBuilder builder = new StreamsBuilder();
        builder.addStateStore(Stores.keyValueStoreBuilder(Stores.persistentKeyValueStore(DEDUPE_STORE),
                Serdes.String(), Serdes.Long()));

        Serde<BigDecimal> decimalSerde = Serdes.serdeFrom(
                (topic, value) -> value.toPlainString().getBytes(StandardCharsets.UTF_8),
                (topic, bytes) -> new BigDecimal(new String(bytes, StandardCharsets.UTF_8)));
        Serde<OrderStatsAccumulator> statsSerde = Serdes.serdeFrom(
                (topic, value) -> write(value),
                (topic, bytes) -> read(bytes));

        builder.stream(INPUT_TOPIC, Consumed.with(Serdes.String(), Serdes.ByteArray()))
                .transform(() -> new OrderFactTransformer(objectMapper), DEDUPE_STORE)
                .filter((key, fact) -> fact != null)
                .selectKey((key, fact) -> AGGREGATE_KEY)
                .mapValues(OrderFact::totalAmount)
                .groupByKey(Grouped.with(Serdes.String(), decimalSerde))
                .windowedBy(TimeWindows.ofSizeAndGrace(Duration.ofSeconds(5), Duration.ofSeconds(30)))
                .aggregate(OrderStatsAccumulator::empty, (key, amount, stats) -> stats.add(amount),
                        Materialized.<String, OrderStatsAccumulator, WindowStore<Bytes, byte[]>>as(WINDOW_STORE)
                                .withKeySerde(Serdes.String()).withValueSerde(statsSerde))
                .toStream()
                .foreach(this::publish);
        return builder.build();
    }

    private void publish(Windowed<String> window, OrderStatsAccumulator stats) {
        updates.publish(new OrderWindowStats(Instant.ofEpochMilli(window.window().start()),
                Instant.ofEpochMilli(window.window().end()), stats.orderCount(), stats.totalAmount()));
    }

    private byte[] write(OrderStatsAccumulator value) {
        try { return objectMapper.writeValueAsBytes(value); }
        catch (Exception exception) { throw new IllegalStateException("Could not serialize order statistics", exception); }
    }

    private OrderStatsAccumulator read(byte[] bytes) {
        try { return objectMapper.readValue(bytes, OrderStatsAccumulator.class); }
        catch (Exception exception) { throw new IllegalStateException("Could not deserialize order statistics", exception); }
    }

    private static final class OrderFactTransformer implements Transformer<String, byte[], KeyValue<String, OrderFact>> {
        private final ObjectMapper objectMapper;
        private ProcessorContext context;
        private KeyValueStore<String, Long> seenEvents;

        private OrderFactTransformer(ObjectMapper objectMapper) { this.objectMapper = objectMapper; }

        @Override public void init(ProcessorContext context) {
            this.context = context;
            this.seenEvents = context.getStateStore(DEDUPE_STORE);
        }

        @Override public KeyValue<String, OrderFact> transform(String key, byte[] payload) {
            if (payload == null || !isOrderCreated()) return null;
            try {
                JsonNode json = objectMapper.readTree(payload);
                JsonNode total = json.get("totalAmount");
                JsonNode orderIdNode = json.get("orderId");
                if (total == null || total.isNull() || orderIdNode == null || orderIdNode.isNull()) return null;
                Header idHeader = context.headers().lastHeader("event-id");
                String eventId = idHeader == null ? key + ":" + context.timestamp() : new String(idHeader.value(), StandardCharsets.UTF_8);
                if (seenEvents.get(eventId) != null) return null;
                seenEvents.put(eventId, context.timestamp());
                return KeyValue.pair(AGGREGATE_KEY, new OrderFact(orderIdNode.asText(), eventId, total.decimalValue()));
            } catch (Exception exception) {
                throw new IllegalArgumentException("Invalid order event JSON", exception);
            }
        }

        private boolean isOrderCreated() {
            Header typeHeader = context.headers().lastHeader("event-type");
            return typeHeader != null && "OrderCreatedEvent".equals(new String(typeHeader.value(), StandardCharsets.UTF_8));
        }

        @Override public void close() { }
    }
}
