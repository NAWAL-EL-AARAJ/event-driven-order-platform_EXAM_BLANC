package nawal.enset.ma.order.command.saga;

import static org.axonframework.test.matchers.Matchers.*;

import nawal.enset.ma.commonapi.commands.inventory.ReleaseStockCommand;
import nawal.enset.ma.commonapi.commands.inventory.ReserveStockCommand;
import nawal.enset.ma.commonapi.commands.order.AbandonOrderCommand;
import nawal.enset.ma.commonapi.commands.order.ConfirmOrderCommand;
import nawal.enset.ma.commonapi.enumirations.OrderStatus;
import nawal.enset.ma.commonapi.events.inventory.StockReservationFailedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReservedEvent;
import nawal.enset.ma.commonapi.events.order.OrderCreatedEvent;
import nawal.enset.ma.commonapi.order.OrderLineData;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.axonframework.test.saga.SagaTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderSagaTest {
    private SagaTestFixture<OrderSaga> fixture;
    private final OrderLineData first = new OrderLineData("l-1", "p-1", 2, BigDecimal.TEN, BigDecimal.ZERO);
    private final OrderLineData second = new OrderLineData("l-2", "p-2", 1, BigDecimal.TEN, BigDecimal.ZERO);

    @BeforeEach void setUp() { fixture = new SagaTestFixture<>(OrderSaga.class); }

    @Test
    void reservesEveryLineAndConfirmsWhenAllReservationsSucceed() {
        OrderCreatedEvent created = orderCreated();
        fixture.givenAPublished(created)
                .andThenAPublished(new StockReservedEvent("p-1", "o-1", 2))
                .whenPublishingA(new StockReservedEvent("p-2", "o-1", 1))
                .expectDispatchedCommands(new ConfirmOrderCommand("o-1"))
                .expectActiveSagas(1);
    }

    @Test
    void releasesReservedLinesAndAbandonsWhenAnyReservationFails() {
        fixture.givenAPublished(orderCreated())
                .andThenAPublished(new StockReservedEvent("p-1", "o-1", 2))
                .whenPublishingA(new StockReservationFailedEvent("p-2", "o-1", 1, "Insufficient stock."))
                .expectDispatchedCommands(new ReleaseStockCommand("p-1", "o-1", 2), new AbandonOrderCommand("o-1"))
                .expectActiveSagas(1);
    }

    @Test
    void deadlineCompensatesAndAbandonsAStalledOrder() {
        fixture.givenAPublished(orderCreated())
                .andThenAPublished(new StockReservedEvent("p-1", "o-1", 2))
                .whenTimeElapses(java.time.Duration.ofSeconds(30))
                .expectDispatchedCommands(new ReleaseStockCommand("p-1", "o-1", 2), new AbandonOrderCommand("o-1"));
    }

    private OrderCreatedEvent orderCreated() {
        LocalDateTime now = LocalDateTime.parse("2026-01-01T10:00:00");
        return new OrderCreatedEvent("o-1", now, now.plusDays(1), "1 Main St", OrderStatus.CREE,
                "c-1", List.of(first, second), new BigDecimal("30.00"));
    }
}
