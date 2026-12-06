package ma.enset.inventory.query.handlers;

import ma.enset.commonapi.events.inventory.CategoryCreatedEvent;
import ma.enset.commonapi.events.inventory.ProductCreatedEvent;
import ma.enset.commonapi.events.inventory.ProductStatusChangedEvent;
import ma.enset.commonapi.events.inventory.StockReleasedEvent;
import ma.enset.commonapi.events.inventory.StockReservedEvent;
import ma.enset.inventory.query.entity.Category;
import ma.enset.inventory.query.entity.ProcessedInventoryEvent;
import ma.enset.inventory.query.entity.Product;
import ma.enset.inventory.query.repository.CategoryRepository;
import ma.enset.inventory.query.repository.ProcessedInventoryEventRepository;
import ma.enset.inventory.query.repository.ProductRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
public class InventoryProjection {
    private final CategoryRepository categories;
    private final ProductRepository products;
    private final ProcessedInventoryEventRepository processed;

    public InventoryProjection(CategoryRepository categories, ProductRepository products,
                               ProcessedInventoryEventRepository processed) {
        this.categories = categories; this.products = products; this.processed = processed;
    }

    @EventHandler(payloadType = CategoryCreatedEvent.class)
    public void onCategoryCreated(EventMessage<CategoryCreatedEvent> message) {
        if (!claim(message)) return;
        CategoryCreatedEvent event = message.getPayload();
        categories.save(Category.builder().id(event.categoryId()).name(event.name()).description(event.description()).build());
    }

    @EventHandler(payloadType = ProductCreatedEvent.class)
    public void onProductCreated(EventMessage<ProductCreatedEvent> message) {
        if (!claim(message)) return;
        ProductCreatedEvent event = message.getPayload();
        products.save(Product.builder().id(event.productId()).name(event.name()).price(event.price()).stock(event.stock())
                .status(event.status()).categoryId(event.categoryId()).build());
    }

    @EventHandler(payloadType = StockReservedEvent.class)
    public void onStockReserved(EventMessage<StockReservedEvent> message) {
        if (!claim(message)) return;
        StockReservedEvent event = message.getPayload();
        products.findById(event.productId()).ifPresent(product -> products.save(product.toBuilder()
                .stock(product.getStock() - event.quantity())
                .status(product.getStock() == event.quantity() ? ma.enset.commonapi.enumirations.ProductStatus.RUPTURE : product.getStatus())
                .build()));
    }

    @EventHandler(payloadType = StockReleasedEvent.class)
    public void onStockReleased(EventMessage<StockReleasedEvent> message) {
        if (!claim(message)) return;
        StockReleasedEvent event = message.getPayload();
        products.findById(event.productId()).ifPresent(product -> products.save(product.toBuilder()
                .stock(product.getStock() + event.quantity())
                .status(product.getStatus() == ma.enset.commonapi.enumirations.ProductStatus.RUPTURE
                        ? ma.enset.commonapi.enumirations.ProductStatus.DISPONIBLE : product.getStatus())
                .build()));
    }

    @EventHandler(payloadType = ProductStatusChangedEvent.class)
    public void onProductStatusChanged(EventMessage<ProductStatusChangedEvent> message) {
        if (!claim(message)) return;
        ProductStatusChangedEvent event = message.getPayload();
        products.findById(event.productId()).ifPresent(product -> products.save(product.toBuilder().status(event.status()).build()));
    }

    @ResetHandler
    public void reset() {
        processed.deleteAllInBatch();
        products.deleteAllInBatch();
        categories.deleteAllInBatch();
    }

    private boolean claim(EventMessage<?> message) {
        if (processed.existsById(message.getIdentifier())) return false;
        processed.saveAndFlush(new ProcessedInventoryEvent(message.getIdentifier()));
        return true;
    }
}
