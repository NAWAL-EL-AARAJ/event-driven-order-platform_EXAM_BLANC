package nawal.enset.ma.order.query.handlers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.axonframework.eventhandling.GenericEventMessage.asEventMessage;

import nawal.enset.ma.commonapi.enumirations.OrderStatus;
import nawal.enset.ma.commonapi.events.order.OrderCreatedEvent;
import nawal.enset.ma.commonapi.order.OrderLineData;
import nawal.enset.ma.order.query.dtos.OrderResponse;
import nawal.enset.ma.order.query.querys.CountOrdersQuery;
import nawal.enset.ma.order.query.querys.GetOrderByIdQuery;
import nawal.enset.ma.order.query.querys.GetOrdersQuery;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import({OrderProjection.class, OrderQueryHandler.class})
class OrderQueryHandlerTest {
    private static final LocalDateTime BASE = LocalDateTime.parse("2026-01-01T10:00:00");
    @Autowired private OrderProjection projection;
    @Autowired private OrderQueryHandler handler;

    @BeforeEach
    void seed() {
        projection.onCreated(asEventMessage(order("o-1", "c-1", BASE)));
        projection.onCreated(asEventMessage(order("o-2", "c-1", BASE.plusDays(1))));
        projection.onCreated(asEventMessage(order("o-3", "c-2", BASE.plusDays(2))));
    }

    @Test
    void listsOrdersMostRecentFirst() {
        assertThat(handler.handle(new GetOrdersQuery(null, 0, 10)))
                .extracting(OrderResponse::id).containsExactly("o-3", "o-2", "o-1");
    }

    @Test
    void filtersOrdersByCustomer() {
        assertThat(handler.handle(new GetOrdersQuery("c-1", 0, 10)))
                .extracting(OrderResponse::id).containsExactly("o-2", "o-1");
        assertThat(handler.handle(new GetOrdersQuery("c-1", 1, 1)))
                .extracting(OrderResponse::id).containsExactly("o-1");
    }

    @Test
    void countsOrdersGloballyAndPerCustomer() {
        assertThat(handler.handle(new CountOrdersQuery(null))).isEqualTo(3L);
        assertThat(handler.handle(new CountOrdersQuery("c-2"))).isEqualTo(1L);
        assertThat(handler.handle(new CountOrdersQuery("unknown"))).isZero();
    }

    @Test
    void returnsOrderWithItsLines() {
        OrderResponse response = handler.handle(new GetOrderByIdQuery("o-1"));

        assertThat(response.customerId()).isEqualTo("c-1");
        assertThat(response.status()).isEqualTo(OrderStatus.CREE);
        assertThat(response.totalAmount()).isEqualByComparingTo("20.00");
        assertThat(response.lines()).singleElement()
                .satisfies(line -> {
                    assertThat(line.productId()).isEqualTo("p-1");
                    assertThat(line.quantity()).isEqualTo(2);
                });
    }

    @Test
    void unknownOrderThrowsNotFound() {
        assertThatThrownBy(() -> handler.handle(new GetOrderByIdQuery("missing")))
                .isInstanceOf(OrderNotFoundException.class);
    }

    private static OrderCreatedEvent order(String id, String customerId, LocalDateTime date) {
        OrderLineData line = new OrderLineData(id + "-l1", "p-1", 2, new BigDecimal("10.00"), BigDecimal.ZERO);
        return new OrderCreatedEvent(id, date, date.plusDays(1), "1 Main St", OrderStatus.CREE, customerId,
                List.of(line), new BigDecimal("20.00"));
    }
}
