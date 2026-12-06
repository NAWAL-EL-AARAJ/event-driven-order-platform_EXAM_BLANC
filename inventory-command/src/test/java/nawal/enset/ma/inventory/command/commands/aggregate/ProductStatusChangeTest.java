package nawal.enset.ma.inventory.command.commands.aggregate;

import nawal.enset.ma.commonapi.commands.inventory.ChangeProductStatusCommand;
import nawal.enset.ma.commonapi.enumirations.ProductStatus;
import nawal.enset.ma.commonapi.events.inventory.ProductCreatedEvent;
import nawal.enset.ma.commonapi.events.inventory.ProductStatusChangedEvent;
import java.math.BigDecimal;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductStatusChangeTest {
    private static final BigDecimal PRICE = new BigDecimal("9.99");
    private static final ProductCreatedEvent AVAILABLE =
            new ProductCreatedEvent("p-1", "Widget", PRICE, 5, ProductStatus.DISPONIBLE, "c-1");
    private AggregateTestFixture<ProductAggregate> fixture;

    @BeforeEach
    void setUp() { fixture = new AggregateTestFixture<>(ProductAggregate.class); }

    @Test
    void availableProductCanMoveToProduction() {
        fixture.given(AVAILABLE)
                .when(new ChangeProductStatusCommand("p-1", ProductStatus.PRODUCTION))
                .expectEvents(new ProductStatusChangedEvent("p-1", ProductStatus.PRODUCTION));
    }

    @Test
    void sameStatusProducesNoEvent() {
        fixture.given(AVAILABLE)
                .when(new ChangeProductStatusCommand("p-1", ProductStatus.DISPONIBLE))
                .expectNoEvents();
    }

    @Test
    void ruptureCannotBeSetManually() {
        fixture.given(AVAILABLE)
                .when(new ChangeProductStatusCommand("p-1", ProductStatus.RUPTURE))
                .expectException(InventoryException.class);
    }

    @Test
    void nullStatusIsRejected() {
        fixture.given(AVAILABLE)
                .when(new ChangeProductStatusCommand("p-1", null))
                .expectException(InventoryException.class);
    }

    @Test
    void abandonedProductCannotChangeStatus() {
        fixture.given(AVAILABLE, new ProductStatusChangedEvent("p-1", ProductStatus.ABANDON))
                .when(new ChangeProductStatusCommand("p-1", ProductStatus.DISPONIBLE))
                .expectException(InventoryException.class);
    }

    @Test
    void outOfStockProductCannotChangeStatus() {
        fixture.given(new ProductCreatedEvent("p-1", "Widget", PRICE, 0, ProductStatus.RUPTURE, "c-1"))
                .when(new ChangeProductStatusCommand("p-1", ProductStatus.PRODUCTION))
                .expectException(InventoryException.class);
    }

    @Test
    void productInProductionCanBecomeAvailableAgain() {
        fixture.given(AVAILABLE, new ProductStatusChangedEvent("p-1", ProductStatus.PRODUCTION))
                .when(new ChangeProductStatusCommand("p-1", ProductStatus.DISPONIBLE))
                .expectEvents(new ProductStatusChangedEvent("p-1", ProductStatus.DISPONIBLE));
    }
}
