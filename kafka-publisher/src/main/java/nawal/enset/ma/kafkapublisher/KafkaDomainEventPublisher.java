package nawal.enset.ma.kafkapublisher;

import nawal.enset.ma.commonapi.events.customer.CustomerCreatedEvent;
import nawal.enset.ma.commonapi.events.customer.CustomerUpdatedEvent;
import nawal.enset.ma.commonapi.events.inventory.CategoryCreatedEvent;
import nawal.enset.ma.commonapi.events.inventory.ProductCreatedEvent;
import nawal.enset.ma.commonapi.events.inventory.ProductStatusChangedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReleasedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReservationFailedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReservedEvent;
import nawal.enset.ma.commonapi.events.order.OrderCreatedEvent;
import nawal.enset.ma.commonapi.events.order.OrderStatusChangedEvent;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.config.ProcessingGroup;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;

@ProcessingGroup("kafka-publisher")
public class KafkaDomainEventPublisher {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String domain;

    public KafkaDomainEventPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                                     @Value("${app.kafka.domain}") String domain) {
        this.kafkaTemplate = kafkaTemplate;
        this.domain = domain;
    }

    @EventHandler(payloadType = Object.class)
    public void on(EventMessage<?> message) {
        Object event = message.getPayload();
        String eventDomain = domainFor(event);
        if (!domain.equals(eventDomain)) return;
        String key = aggregateId(event);
        if (key == null) return;
        ProducerRecord<String, Object> record = new ProducerRecord<>(domain + "-events", key, event);
        record.headers().add("event-id", message.getIdentifier().getBytes(StandardCharsets.UTF_8));
        record.headers().add("event-type", event.getClass().getSimpleName().getBytes(StandardCharsets.UTF_8));
        record.headers().add("content-type", "application/json".getBytes(StandardCharsets.UTF_8));
        try {
            kafkaTemplate.send(record).get(10, TimeUnit.SECONDS);
        } catch (Exception exception) {
            throw new KafkaEventPublicationException("Could not publish " + event.getClass().getSimpleName() + " to Kafka", exception);
        }
    }

    private String domainFor(Object event) {
        if (event instanceof CustomerCreatedEvent || event instanceof CustomerUpdatedEvent) return "customer";
        if (event instanceof CategoryCreatedEvent || event instanceof ProductCreatedEvent || event instanceof ProductStatusChangedEvent
                || event instanceof StockReservedEvent || event instanceof StockReleasedEvent || event instanceof StockReservationFailedEvent) return "inventory";
        if (event instanceof OrderCreatedEvent || event instanceof OrderStatusChangedEvent) return "order";
        return "";
    }

    private String aggregateId(Object event) {
        if (event instanceof CustomerCreatedEvent value) return value.customerId();
        if (event instanceof CustomerUpdatedEvent value) return value.customerId();
        if (event instanceof CategoryCreatedEvent value) return value.categoryId();
        if (event instanceof ProductCreatedEvent value) return value.productId();
        if (event instanceof ProductStatusChangedEvent value) return value.productId();
        if (event instanceof StockReservedEvent value) return value.productId();
        if (event instanceof StockReleasedEvent value) return value.productId();
        if (event instanceof StockReservationFailedEvent value) return value.productId();
        if (event instanceof OrderCreatedEvent value) return value.orderId();
        if (event instanceof OrderStatusChangedEvent value) return value.orderId();
        return null;
    }
}
