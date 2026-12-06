package nawal.enset.ma.kafkapublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import nawal.enset.ma.commonapi.events.order.OrderCreatedEvent;
import nawal.enset.ma.commonapi.events.customer.CustomerCreatedEvent;
import nawal.enset.ma.commonapi.enumirations.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.eventhandling.GenericEventMessage;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

class KafkaDomainEventPublisherTest {
    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, Object> template = mock(KafkaTemplate.class);

    @Test
    void publishesMatchingEventsWithAggregateKeyAndMetadata() throws Exception {
        when(template.send(any(ProducerRecord.class))).thenReturn(CompletableFuture.completedFuture(null));
        KafkaDomainEventPublisher publisher = new KafkaDomainEventPublisher(template, "order");
        LocalDateTime now = LocalDateTime.parse("2026-01-01T10:00:00");
        OrderCreatedEvent payload = new OrderCreatedEvent("order-1", now, now.plusDays(1), "address", OrderStatus.CREE,
                "customer-1", List.of(), new BigDecimal("12.00"));
        EventMessage<OrderCreatedEvent> event = new GenericEventMessage<>("event-1", payload, java.util.Map.of(), java.time.Instant.EPOCH);

        publisher.on(event);

        org.mockito.ArgumentCaptor<ProducerRecord<String, Object>> record = org.mockito.ArgumentCaptor.forClass(ProducerRecord.class);
        verify(template).send(record.capture());
        assertThat(record.getValue().topic()).isEqualTo("order-events");
        assertThat(record.getValue().key()).isEqualTo("order-1");
        assertThat(record.getValue().value()).isEqualTo(payload);
        assertThat(record.getValue().headers().lastHeader("event-id").value()).isEqualTo("event-1".getBytes());
        assertThat(record.getValue().headers().lastHeader("event-type").value()).isEqualTo("OrderCreatedEvent".getBytes());
    }

    @Test
    void ignoresEventsFromOtherDomains() {
        KafkaDomainEventPublisher publisher = new KafkaDomainEventPublisher(template, "order");
        publisher.on(GenericEventMessage.asEventMessage(new CustomerCreatedEvent("customer-1", "Ada", "address", "a@example.com", "555")));
        verify(template, never()).send(any(ProducerRecord.class));
    }
}
