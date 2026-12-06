package nawal.enset.ma.kafkapublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import nawal.enset.ma.commonapi.enumirations.ProductStatus;
import nawal.enset.ma.commonapi.events.customer.CustomerUpdatedEvent;
import nawal.enset.ma.commonapi.events.inventory.ProductStatusChangedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReservedEvent;
import java.util.concurrent.CompletableFuture;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.axonframework.eventhandling.GenericEventMessage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;

class KafkaDomainRoutingTest {
    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, Object> template = mock(KafkaTemplate.class);

    @Test
    @SuppressWarnings("unchecked")
    void inventoryEventsAreKeyedByProduct() {
        when(template.send(any(ProducerRecord.class))).thenReturn(CompletableFuture.completedFuture(null));
        KafkaDomainEventPublisher publisher = new KafkaDomainEventPublisher(template, "inventory");

        publisher.on(GenericEventMessage.asEventMessage(new StockReservedEvent("p-1", "o-1", 2)));

        ArgumentCaptor<ProducerRecord<String, Object>> record = ArgumentCaptor.forClass(ProducerRecord.class);
        verify(template).send(record.capture());
        assertThat(record.getValue().topic()).isEqualTo("inventory-events");
        assertThat(record.getValue().key()).isEqualTo("p-1");
        assertThat(record.getValue().headers().lastHeader("content-type").value()).isEqualTo("application/json".getBytes());
    }

    @Test
    @SuppressWarnings("unchecked")
    void customerEventsAreKeyedByCustomer() {
        when(template.send(any(ProducerRecord.class))).thenReturn(CompletableFuture.completedFuture(null));
        KafkaDomainEventPublisher publisher = new KafkaDomainEventPublisher(template, "customer");

        publisher.on(GenericEventMessage.asEventMessage(
                new CustomerUpdatedEvent("c-1", "Ada", "1 Main St", "ada@example.com", "555")));

        ArgumentCaptor<ProducerRecord<String, Object>> record = ArgumentCaptor.forClass(ProducerRecord.class);
        verify(template).send(record.capture());
        assertThat(record.getValue().topic()).isEqualTo("customer-events");
        assertThat(record.getValue().key()).isEqualTo("c-1");
    }

    @Test
    void unknownPayloadsAreIgnored() {
        KafkaDomainEventPublisher publisher = new KafkaDomainEventPublisher(template, "order");

        publisher.on(GenericEventMessage.asEventMessage("not a domain event"));

        verify(template, never()).send(any(ProducerRecord.class));
    }

    @Test
    void sendFailureIsWrappedInPublicationException() {
        when(template.send(any(ProducerRecord.class)))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("broker down")));
        KafkaDomainEventPublisher publisher = new KafkaDomainEventPublisher(template, "inventory");

        assertThatThrownBy(() -> publisher.on(GenericEventMessage.asEventMessage(
                new ProductStatusChangedEvent("p-1", ProductStatus.PRODUCTION))))
                .isInstanceOf(KafkaEventPublicationException.class)
                .hasMessageContaining("ProductStatusChangedEvent");
    }
}
