package nawal.enset.ma.analytics.stream;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Properties;
import org.apache.kafka.clients.CommonClientConfigs;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StreamsConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaStreamsConfiguration {
    @Bean
    OrderAnalyticsTopology orderAnalyticsTopology(ObjectMapper objectMapper, OrderAnalyticsUpdates updates) {
        return new OrderAnalyticsTopology(objectMapper, updates);
    }

    @Bean(initMethod = "start", destroyMethod = "close")
    KafkaStreams kafkaStreams(OrderAnalyticsTopology topology,
                              @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers,
                              @Value("${spring.application.name}") String applicationId) {
        Properties properties = new Properties();
        properties.put(StreamsConfig.APPLICATION_ID_CONFIG, applicationId);
        properties.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        properties.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.StringSerde.class);
        properties.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, Serdes.ByteArraySerde.class);
        properties.put(StreamsConfig.PROCESSING_GUARANTEE_CONFIG, StreamsConfig.EXACTLY_ONCE_V2);
        properties.put(StreamsConfig.COMMIT_INTERVAL_MS_CONFIG, 1000);
        properties.put(CommonClientConfigs.RETRIES_CONFIG, 10);
        return new KafkaStreams(topology.build(), properties);
    }
}
