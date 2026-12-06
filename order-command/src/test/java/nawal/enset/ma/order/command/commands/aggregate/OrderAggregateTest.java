package nawal.enset.ma.order.command.commands.aggregate;

import static org.axonframework.test.matchers.Matchers.payloadsMatching;

import nawal.enset.ma.commonapi.commands.order.ConfirmOrderCommand;
import nawal.enset.ma.commonapi.commands.order.CreateOrderCommand;
import nawal.enset.ma.commonapi.commands.order.DeliverOrderCommand;
import nawal.enset.ma.commonapi.commands.order.PrepareOrderCommand;
import nawal.enset.ma.commonapi.commands.order.ShipOrderCommand;
import nawal.enset.ma.commonapi.enumirations.OrderStatus;
import nawal.enset.ma.commonapi.events.order.OrderCreatedEvent;
import nawal.enset.ma.commonapi.events.order.OrderStatusChangedEvent;
import nawal.enset.ma.commonapi.order.OrderLineData;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.hamcrest.BaseMatcher;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderAggregateTest {
    private AggregateTestFixture<OrderAggregate> fixture;
    private final LocalDateTime orderDate = LocalDateTime.parse("2026-01-01T10:00:00");
    private final LocalDateTime deliveryDate = orderDate.plusDays(2);
    private final OrderLineData line = new OrderLineData("l-1", "p-1", 3, new BigDecimal("10.00"), new BigDecimal("10"));

    @BeforeEach void setUp() { fixture = new AggregateTestFixture<>(OrderAggregate.class); }

    @Test
    void createsOrderAndCalculatesDiscountedTotal() {
        fixture.givenNoPriorActivity().when(createOrder())
                .expectEvents(new OrderCreatedEvent("o-1", orderDate, deliveryDate, "1 Main St", OrderStatus.CREE,
                        "c-1", List.of(line), new BigDecimal("27.00")))
                .expectSuccessfulHandlerExecution();
    }

    @Test
    void allowsOnlyTheNextStatusTransition() {
        fixture.given(new OrderCreatedEvent("o-1", orderDate, deliveryDate, "1 Main St", OrderStatus.CREE,
                        "c-1", List.of(line), new BigDecimal("27.00")))
                .when(new ConfirmOrderCommand("o-1"))
                .expectEventsMatching(payloadsMatching(statusChanged()))
                .expectSuccessfulHandlerExecution();

        fixture.given(new OrderCreatedEvent("o-1", orderDate, deliveryDate, "1 Main St", OrderStatus.CREE,
                        "c-1", List.of(line), new BigDecimal("27.00")))
                .when(new DeliverOrderCommand("o-1"))
                .expectException(OrderBusinessException.class);
    }

    @Test
    void completesTheFulfillmentLifecycle() {
        fixture.given(new OrderCreatedEvent("o-1", orderDate, deliveryDate, "1 Main St", OrderStatus.CREE,
                        "c-1", List.of(line), new BigDecimal("27.00")),
                        status(OrderStatus.CREE, OrderStatus.ACTIVEE), status(OrderStatus.ACTIVEE, OrderStatus.EN_PREPARATION),
                        status(OrderStatus.EN_PREPARATION, OrderStatus.EXPEDIEE))
                .when(new DeliverOrderCommand("o-1"))
                .expectEventsMatching(payloadsMatching(statusChanged()))
                .expectSuccessfulHandlerExecution();
    }

    @Test
    void rejectsDuplicateProductsInOrder() {
        OrderLineData duplicate = new OrderLineData("l-2", "p-1", 1, BigDecimal.ONE, BigDecimal.ZERO);
        fixture.givenNoPriorActivity().when(new CreateOrderCommand("o-1", "c-1", orderDate, deliveryDate,
                        "1 Main St", List.of(line, duplicate)))
                .expectException(OrderBusinessException.class);
    }

    private CreateOrderCommand createOrder() {
        return new CreateOrderCommand("o-1", "c-1", orderDate, deliveryDate, " 1 Main St ", List.of(line));
    }
    private OrderStatusChangedEvent status(OrderStatus oldStatus, OrderStatus newStatus) {
        return new OrderStatusChangedEvent("o-1", oldStatus, newStatus, orderDate);
    }

    private Matcher<List<?>> statusChanged() {
        return new BaseMatcher<>() {
            @Override public boolean matches(Object actual) {
                return actual instanceof List<?> events && events.stream().anyMatch(OrderStatusChangedEvent.class::isInstance);
            }
            @Override public void describeTo(Description description) { description.appendText("an order status changed event"); }
        };
    }
}
