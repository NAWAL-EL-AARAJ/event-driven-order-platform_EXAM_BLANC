package nawal.enset.ma.inventory.query.handlers;

import static org.assertj.core.api.Assertions.assertThat;

import nawal.enset.ma.commonapi.enumirations.ProductStatus;
import nawal.enset.ma.commonapi.events.inventory.CategoryCreatedEvent;
import nawal.enset.ma.commonapi.events.inventory.ProductCreatedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReleasedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReservedEvent;
import nawal.enset.ma.inventory.query.entity.Product;
import nawal.enset.ma.inventory.query.repository.CategoryRepository;
import nawal.enset.ma.inventory.query.repository.ProductRepository;
import java.math.BigDecimal;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.eventhandling.GenericEventMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(InventoryProjection.class)
class InventoryProjectionTest {
    @Autowired private InventoryProjection projection;
    @Autowired private CategoryRepository categories;
    @Autowired private ProductRepository products;

    @Test
    void projectsCreationAndDeduplicatesStockEvents() {
        projection.onCategoryCreated(GenericEventMessage.asEventMessage(new CategoryCreatedEvent("c-1", "Tools", "Hand tools")));
        EventMessage<ProductCreatedEvent> created = GenericEventMessage.asEventMessage(new ProductCreatedEvent("p-1", "Hammer", new BigDecimal("12.50"), 2,
                ProductStatus.DISPONIBLE, "c-1"));
        projection.onProductCreated(created);
        EventMessage<StockReservedEvent> reserved = GenericEventMessage.asEventMessage(new StockReservedEvent("p-1", "o-1", 2));
        projection.onStockReserved(reserved);
        projection.onStockReserved(reserved);

        Product product = products.findById("p-1").orElseThrow();
        assertThat(categories.findById("c-1")).isPresent();
        assertThat(product.getStock()).isZero();
        assertThat(product.getStatus()).isEqualTo(ProductStatus.RUPTURE);
    }

    @Test
    void releasingStockRestoresAvailabilityAndResetClearsProjection() {
        projection.onProductCreated(GenericEventMessage.asEventMessage(new ProductCreatedEvent("p-1", "Hammer",
                new BigDecimal("12.50"), 2, ProductStatus.DISPONIBLE, "c-1")));
        projection.onStockReserved(GenericEventMessage.asEventMessage(new StockReservedEvent("p-1", "o-1", 2)));
        projection.onStockReleased(GenericEventMessage.asEventMessage(new StockReleasedEvent("p-1", "o-1", 2)));

        assertThat(products.findById("p-1").orElseThrow().getStatus()).isEqualTo(ProductStatus.DISPONIBLE);
        assertThat(products.findById("p-1").orElseThrow().getStock()).isEqualTo(2);

        projection.reset();
        assertThat(products.findAll()).isEmpty();
        assertThat(categories.findAll()).isEmpty();
    }
}
