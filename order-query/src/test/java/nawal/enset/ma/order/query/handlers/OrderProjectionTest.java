package nawal.enset.ma.order.query.handlers;

import static org.assertj.core.api.Assertions.assertThat;

import nawal.enset.ma.commonapi.enumirations.OrderStatus;
import nawal.enset.ma.commonapi.events.order.OrderCreatedEvent;
import nawal.enset.ma.commonapi.events.order.OrderStatusChangedEvent;
import nawal.enset.ma.commonapi.order.OrderLineData;
import nawal.enset.ma.order.query.repository.OrderRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.eventhandling.GenericEventMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(OrderProjection.class)
class OrderProjectionTest {
    @Autowired private OrderProjection projection;
    @Autowired private OrderRepository orders;

    @Test
    void projectsOrderLinesAndDeduplicatesEvents() {
        LocalDateTime date = LocalDateTime.parse("2026-01-01T10:00:00");
        OrderLineData line = new OrderLineData("l-1", "p-1", 3, new BigDecimal("10.00"), new BigDecimal("10.00"));
        EventMessage<OrderCreatedEvent> created = GenericEventMessage.asEventMessage(new OrderCreatedEvent("o-1", date,
                date.plusDays(1), "1 Main St", OrderStatus.CREE, "c-1", List.of(line), new BigDecimal("27.00")));
        projection.onCreated(created);
        projection.onCreated(created);

        var order = orders.findById("o-1").orElseThrow();
        assertThat(order.getTotalAmount()).isEqualByComparingTo("27.00");
        assertThat(order.getLines()).hasSize(1);
        assertThat(order.getLines().get(0).getProductId()).isEqualTo("p-1");

        EventMessage<OrderStatusChangedEvent> changed = GenericEventMessage.asEventMessage(new OrderStatusChangedEvent(
                "o-1", OrderStatus.CREE, OrderStatus.ACTIVEE, date.plusMinutes(1)));
        projection.onStatusChanged(changed);
        projection.onStatusChanged(changed);
        assertThat(orders.findById("o-1").orElseThrow().getStatus()).isEqualTo(OrderStatus.ACTIVEE);

        projection.reset();
        assertThat(orders.findAll()).isEmpty();
    }
}
