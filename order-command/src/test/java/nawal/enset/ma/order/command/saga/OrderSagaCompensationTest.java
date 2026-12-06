package nawal.enset.ma.order.command.saga;

import nawal.enset.ma.commonapi.commands.inventory.ReleaseStockCommand;
import nawal.enset.ma.commonapi.commands.inventory.ReserveStockCommand;
import nawal.enset.ma.commonapi.commands.order.AbandonOrderCommand;
import nawal.enset.ma.commonapi.enumirations.OrderStatus;
import nawal.enset.ma.commonapi.events.inventory.StockReservationFailedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReservedEvent;
import nawal.enset.ma.commonapi.events.order.OrderCreatedEvent;
import nawal.enset.ma.commonapi.events.order.OrderStatusChangedEvent;
import nawal.enset.ma.commonapi.order.OrderLineData;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.axonframework.test.saga.SagaTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderSagaCompensationTest {
    private static final LocalDateTime NOW = LocalDateTime.parse("2026-01-01T10:00:00");
    private final OrderLineData first = new OrderLineData("l-1", "p-1", 2, BigDecimal.TEN, BigDecimal.ZERO);
    private final OrderLineData second = new OrderLineData("l-2", "p-2", 1, BigDecimal.TEN, BigDecimal.ZERO);
    private SagaTestFixture<OrderSaga> fixture;

    @BeforeEach
    void setUp() { fixture = new SagaTestFixture<>(OrderSaga.class); }

    @Test
    void orderCreationReservesStockForEachLine() {
        fixture.givenNoPriorActivity()
                .whenPublishingA(orderCreated())
                .expectActiveSagas(1)
                .expectDispatchedCommands(new ReserveStockCommand("p-1", "o-1", 2), new ReserveStockCommand("p-2", "o-1", 1));
    }

    @Test
    void sagaEndsOnceOrderIsActivated() {
        fixture.givenAPublished(orderCreated())
                .andThenAPublished(new StockReservedEvent("p-1", "o-1", 2))
                .andThenAPublished(new StockReservedEvent("p-2", "o-1", 1))
                .whenPublishingA(new OrderStatusChangedEvent("o-1", OrderStatus.CREE, OrderStatus.ACTIVEE, NOW))
                .expectActiveSagas(0)
                .expectNoDispatchedCommands();
    }

    @Test
    void lateReservationAfterFailureIsReleased() {
        fixture.givenAPublished(orderCreated())
                .andThenAPublished(new StockReservationFailedEvent("p-1", "o-1", 2, "Insufficient stock."))
                .whenPublishingA(new StockReservedEvent("p-2", "o-1", 1))
                .expectDispatchedCommands(new ReleaseStockCommand("p-2", "o-1", 1), new AbandonOrderCommand("o-1"));
    }

    @Test
    void duplicateReservationEventIsIgnored() {
        fixture.givenAPublished(orderCreated())
                .andThenAPublished(new StockReservedEvent("p-1", "o-1", 2))
                .whenPublishingA(new StockReservedEvent("p-1", "o-1", 2))
                .expectNoDispatchedCommands()
                .expectActiveSagas(1);
    }

    @Test
    void sagaEndsWhenFailedOrderIsAbandoned() {
        fixture.givenAPublished(orderCreated())
                .andThenAPublished(new StockReservedEvent("p-1", "o-1", 2))
                .andThenAPublished(new StockReservationFailedEvent("p-2", "o-1", 1, "Insufficient stock."))
                .whenPublishingA(new OrderStatusChangedEvent("o-1", OrderStatus.CREE, OrderStatus.ABANDONNEE, NOW))
                .expectActiveSagas(0)
                .expectNoDispatchedCommands();
    }

    @Test
    void finalDeadlineEndsTheSagaAfterTimeout() throws Exception {
        fixture.givenAPublished(orderCreated())
                .andThenTimeElapses(Duration.ofSeconds(30))
                .whenTimeElapses(Duration.ofSeconds(30))
                .expectActiveSagas(0);
    }

    private OrderCreatedEvent orderCreated() {
        return new OrderCreatedEvent("o-1", NOW, NOW.plusDays(1), "1 Main St", OrderStatus.CREE,
                "c-1", List.of(first, second), new BigDecimal("30.00"));
    }
}
