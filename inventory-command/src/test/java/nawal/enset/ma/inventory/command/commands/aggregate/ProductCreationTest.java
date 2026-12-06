package nawal.enset.ma.inventory.command.commands.aggregate;

import nawal.enset.ma.commonapi.commands.inventory.CreateProductCommand;
import nawal.enset.ma.commonapi.enumirations.ProductStatus;
import nawal.enset.ma.commonapi.events.inventory.ProductCreatedEvent;
import java.math.BigDecimal;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductCreationTest {
    private static final BigDecimal PRICE = new BigDecimal("9.99");
    private AggregateTestFixture<ProductAggregate> fixture;

    @BeforeEach
    void setUp() { fixture = new AggregateTestFixture<>(ProductAggregate.class); }

    @Test
    void productWithStockIsAvailableAndNameIsTrimmed() {
        fixture.givenNoPriorActivity().when(new CreateProductCommand("p-1", "  Widget ", PRICE, 4, "c-1"))
                .expectEvents(new ProductCreatedEvent("p-1", "Widget", PRICE, 4, ProductStatus.DISPONIBLE, "c-1"));
    }

    @Test
    void productWithoutStockStartsOutOfStock() {
        fixture.givenNoPriorActivity().when(new CreateProductCommand("p-1", "Widget", PRICE, 0, "c-1"))
                .expectEvents(new ProductCreatedEvent("p-1", "Widget", PRICE, 0, ProductStatus.RUPTURE, "c-1"));
    }

    @Test
    void negativeStockIsRejected() {
        fixture.givenNoPriorActivity().when(new CreateProductCommand("p-1", "Widget", PRICE, -1, "c-1"))
                .expectException(InventoryException.class);
    }

    @Test
    void negativePriceIsRejected() {
        fixture.givenNoPriorActivity().when(new CreateProductCommand("p-1", "Widget", new BigDecimal("-1"), 1, "c-1"))
                .expectException(InventoryException.class);
    }

    @Test
    void nullPriceIsRejected() {
        fixture.givenNoPriorActivity().when(new CreateProductCommand("p-1", "Widget", null, 1, "c-1"))
                .expectException(InventoryException.class);
    }

    @Test
    void blankNameIsRejected() {
        fixture.givenNoPriorActivity().when(new CreateProductCommand("p-1", " ", PRICE, 1, "c-1"))
                .expectException(InventoryException.class);
    }

    @Test
    void missingCategoryIsRejected() {
        fixture.givenNoPriorActivity().when(new CreateProductCommand("p-1", "Widget", PRICE, 1, null))
                .expectException(InventoryException.class);
    }
}
