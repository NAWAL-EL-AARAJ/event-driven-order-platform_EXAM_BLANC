package nawal.enset.ma.order.command.commands.aggregate;

import nawal.enset.ma.commonapi.commands.order.AbandonOrderCommand;
import nawal.enset.ma.commonapi.commands.order.ConfirmOrderCommand;
import nawal.enset.ma.commonapi.commands.order.PrepareOrderCommand;
import nawal.enset.ma.commonapi.commands.order.ShipOrderCommand;
import nawal.enset.ma.commonapi.enumirations.OrderStatus;
import nawal.enset.ma.commonapi.events.order.OrderCreatedEvent;
import nawal.enset.ma.commonapi.events.order.OrderStatusChangedEvent;
import nawal.enset.ma.commonapi.order.OrderLineData;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.matchers.Matchers;
import org.hamcrest.BaseMatcher;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderLifecycleTest {
    private static final LocalDateTime DATE = LocalDateTime.parse("2026-01-01T10:00:00");
    private static final OrderCreatedEvent CREATED = new OrderCreatedEvent("o-1", DATE, DATE.plusDays(1), "1 Main St",
            OrderStatus.CREE, "c-1", List.of(new OrderLineData("l-1", "p-1", 1, BigDecimal.TEN, BigDecimal.ZERO)),
            new BigDecimal("10.00"));
    private AggregateTestFixture<OrderAggregate> fixture;

    @BeforeEach
    void setUp() { fixture = new AggregateTestFixture<>(OrderAggregate.class); }

    @Test
    void newOrderCanBeAbandoned() {
        fixture.given(CREATED)
                .when(new AbandonOrderCommand("o-1"))
                .expectSuccessfulHandlerExecution()
                .expectEventsMatching(Matchers.payloadsMatching(Matchers.exactSequenceOf(
                        statusChangedTo(OrderStatus.ABANDONNEE), Matchers.andNoMore())));
    }

    @Test
    void activeOrderCanBeAbandoned() {
        fixture.given(CREATED, changed(OrderStatus.CREE, OrderStatus.ACTIVEE))
                .when(new AbandonOrderCommand("o-1"))
                .expectSuccessfulHandlerExecution();
    }

    @Test
    void abandoningTwiceIsIdempotent() {
        fixture.given(CREATED, changed(OrderStatus.CREE, OrderStatus.ABANDONNEE))
                .when(new AbandonOrderCommand("o-1"))
                .expectNoEvents();
    }

    @Test
    void orderInPreparationCannotBeAbandoned() {
        fixture.given(CREATED, changed(OrderStatus.CREE, OrderStatus.ACTIVEE),
                        changed(OrderStatus.ACTIVEE, OrderStatus.EN_PREPARATION))
                .when(new AbandonOrderCommand("o-1"))
                .expectException(OrderBusinessException.class);
    }

    @Test
    void confirmingAnActiveOrderAgainIsIdempotent() {
        fixture.given(CREATED, changed(OrderStatus.CREE, OrderStatus.ACTIVEE))
                .when(new ConfirmOrderCommand("o-1"))
                .expectNoEvents();
    }

    @Test
    void abandonedOrderCannotBeConfirmed() {
        fixture.given(CREATED, changed(OrderStatus.CREE, OrderStatus.ABANDONNEE))
                .when(new ConfirmOrderCommand("o-1"))
                .expectException(OrderBusinessException.class);
    }

    @Test
    void orderCannotBeShippedBeforePreparation() {
        fixture.given(CREATED, changed(OrderStatus.CREE, OrderStatus.ACTIVEE))
                .when(new ShipOrderCommand("o-1"))
                .expectException(OrderBusinessException.class);
    }

    @Test
    void newOrderCannotBePrepared() {
        fixture.given(CREATED)
                .when(new PrepareOrderCommand("o-1"))
                .expectException(OrderBusinessException.class);
    }

    private static OrderStatusChangedEvent changed(OrderStatus from, OrderStatus to) {
        return new OrderStatusChangedEvent("o-1", from, to, DATE);
    }

    private static Matcher<Object> statusChangedTo(OrderStatus expected) {
        return new BaseMatcher<>() {
            @Override public boolean matches(Object actual) {
                return actual instanceof OrderStatusChangedEvent event
                        && event.previousStatus() == OrderStatus.CREE && event.status() == expected;
            }
            @Override public void describeTo(Description description) {
                description.appendText("order status changed to " + expected);
            }
        };
    }
}
