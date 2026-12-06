package nawal.enset.ma.inventory.command.commands.aggregate;

import nawal.enset.ma.commonapi.commands.inventory.CreateProductCommand;
import nawal.enset.ma.commonapi.commands.inventory.ReleaseStockCommand;
import nawal.enset.ma.commonapi.commands.inventory.ReserveStockCommand;
import nawal.enset.ma.commonapi.enumirations.ProductStatus;
import nawal.enset.ma.commonapi.events.inventory.ProductCreatedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReleasedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReservationFailedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReservedEvent;
import java.math.BigDecimal;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductAggregateTest {
    private AggregateTestFixture<ProductAggregate> fixture;

    @BeforeEach
    void setUp() { fixture = new AggregateTestFixture<>(ProductAggregate.class); }

    @Test
    void reservationDepletesStockAndReleaseRestoresIt() {
        fixture.givenCommands(new CreateProductCommand("p-1", "Widget", new BigDecimal("9.99"), 3, "c-1"))
                .when(new ReserveStockCommand("p-1", "o-1", 3))
                .expectEvents(new StockReservedEvent("p-1", "o-1", 3));

        fixture.given(new ProductCreatedEvent("p-1", "Widget", new BigDecimal("9.99"), 3, ProductStatus.DISPONIBLE, "c-1"),
                        new StockReservedEvent("p-1", "o-1", 3))
                .when(new ReleaseStockCommand("p-1", "o-1", 3))
                .expectEvents(new StockReleasedEvent("p-1", "o-1", 3));
    }

    @Test
    void insufficientStockEmitsFailureAndDoesNotReserve() {
        fixture.givenCommands(new CreateProductCommand("p-1", "Widget", new BigDecimal("9.99"), 2, "c-1"))
                .when(new ReserveStockCommand("p-1", "o-1", 3))
                .expectEvents(new StockReservationFailedEvent("p-1", "o-1", 3, "Insufficient stock."));
    }

    @Test
    void invalidPriceIsRejected() {
        fixture.givenNoPriorActivity().when(new CreateProductCommand("p-1", "Widget", BigDecimal.ZERO, 2, "c-1"))
                .expectException(InventoryException.class);
    }

    @Test
    void repeatedReservationForSameOrderIsIdempotent() {
        fixture.givenCommands(new CreateProductCommand("p-1", "Widget", new BigDecimal("9.99"), 5, "c-1"),
                        new ReserveStockCommand("p-1", "o-1", 2))
                .when(new ReserveStockCommand("p-1", "o-1", 2))
                .expectNoEvents();
    }
}
