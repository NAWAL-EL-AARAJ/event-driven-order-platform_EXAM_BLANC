package nawal.enset.ma.inventory.command.commands.aggregate;

import nawal.enset.ma.commonapi.commands.inventory.ReleaseStockCommand;
import nawal.enset.ma.commonapi.commands.inventory.ReserveStockCommand;
import nawal.enset.ma.commonapi.enumirations.ProductStatus;
import nawal.enset.ma.commonapi.events.inventory.ProductCreatedEvent;
import nawal.enset.ma.commonapi.events.inventory.ProductStatusChangedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReleasedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReservationFailedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReservedEvent;
import java.math.BigDecimal;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductStockReservationTest {
    private static final ProductCreatedEvent CREATED =
            new ProductCreatedEvent("p-1", "Widget", new BigDecimal("9.99"), 5, ProductStatus.DISPONIBLE, "c-1");
    private AggregateTestFixture<ProductAggregate> fixture;

    @BeforeEach
    void setUp() { fixture = new AggregateTestFixture<>(ProductAggregate.class); }

    @Test
    void reservationFailsWhenProductIsNotAvailable() {
        fixture.given(CREATED, new ProductStatusChangedEvent("p-1", ProductStatus.PRODUCTION))
                .when(new ReserveStockCommand("p-1", "o-1", 1))
                .expectEvents(new StockReservationFailedEvent("p-1", "o-1", 1, "Product is not available."));
    }

    @Test
    void reservationFailsOnceStockIsDepleted() {
        fixture.given(CREATED, new StockReservedEvent("p-1", "o-1", 5))
                .when(new ReserveStockCommand("p-1", "o-2", 1))
                .expectEvents(new StockReservationFailedEvent("p-1", "o-2", 1, "Product is not available."));
    }

    @Test
    void differentQuantityForSameOrderIsRejected() {
        fixture.given(CREATED, new StockReservedEvent("p-1", "o-1", 2))
                .when(new ReserveStockCommand("p-1", "o-1", 3))
                .expectException(InventoryException.class);
    }

    @Test
    void nonPositiveReservationQuantityIsRejected() {
        fixture.given(CREATED)
                .when(new ReserveStockCommand("p-1", "o-1", 0))
                .expectException(InventoryException.class);
    }

    @Test
    void reservationRequiresOrderId() {
        fixture.given(CREATED)
                .when(new ReserveStockCommand("p-1", " ", 1))
                .expectException(InventoryException.class);
    }

    @Test
    void releaseWithoutReservationIsRejected() {
        fixture.given(CREATED)
                .when(new ReleaseStockCommand("p-1", "o-1", 1))
                .expectException(InventoryException.class);
    }

    @Test
    void releaseAboveReservedQuantityIsRejected() {
        fixture.given(CREATED, new StockReservedEvent("p-1", "o-1", 2))
                .when(new ReleaseStockCommand("p-1", "o-1", 3))
                .expectException(InventoryException.class);
    }

    @Test
    void partialReleaseIsAllowed() {
        fixture.given(CREATED, new StockReservedEvent("p-1", "o-1", 3))
                .when(new ReleaseStockCommand("p-1", "o-1", 1))
                .expectEvents(new StockReleasedEvent("p-1", "o-1", 1));
    }

    @Test
    void releaseRestoresAvailabilityAfterRupture() {
        fixture.given(CREATED, new StockReservedEvent("p-1", "o-1", 5), new StockReleasedEvent("p-1", "o-1", 5))
                .when(new ReserveStockCommand("p-1", "o-2", 2))
                .expectEvents(new StockReservedEvent("p-1", "o-2", 2));
    }
}
