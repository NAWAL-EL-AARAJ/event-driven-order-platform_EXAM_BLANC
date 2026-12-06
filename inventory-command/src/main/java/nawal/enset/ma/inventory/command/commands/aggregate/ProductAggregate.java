package nawal.enset.ma.inventory.command.commands.aggregate;

import nawal.enset.ma.commonapi.commands.inventory.ChangeProductStatusCommand;
import nawal.enset.ma.commonapi.commands.inventory.CreateProductCommand;
import nawal.enset.ma.commonapi.commands.inventory.ReleaseStockCommand;
import nawal.enset.ma.commonapi.commands.inventory.ReserveStockCommand;
import nawal.enset.ma.commonapi.enumirations.ProductStatus;
import nawal.enset.ma.commonapi.events.inventory.ProductCreatedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReleasedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReservationFailedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReservedEvent;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class ProductAggregate {
    @AggregateIdentifier
    private String productId;
    private String name;
    private BigDecimal price;
    private int stock;
    private String categoryId;
    private ProductStatus status;
    private Map<String, Integer> reservations = new HashMap<>();

    protected ProductAggregate() { }

    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {
        requireText(command.getProductId(), "Product id");
        requireText(command.getName(), "Product name");
        requireText(command.getCategoryId(), "Category id");
        if (command.getPrice() == null || command.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InventoryException("Product price must be greater than zero.");
        }
        if (command.getStock() < 0) throw new InventoryException("Initial stock cannot be negative.");
        AggregateLifecycle.apply(new ProductCreatedEvent(command.getProductId(), command.getName().trim(),
                command.getPrice(), command.getStock(), command.getStock() == 0 ? ProductStatus.RUPTURE : ProductStatus.DISPONIBLE,
                command.getCategoryId()));
    }

    @CommandHandler
    public void handle(ReserveStockCommand command) {
        requireText(command.getOrderId(), "Order id");
        if (command.getQuantity() <= 0) throw new InventoryException("Reservation quantity must be positive.");
        Integer previous = reservations.get(command.getOrderId());
        if (previous != null) {
            if (previous == command.getQuantity()) return;
            throw new InventoryException("This order already has a different reservation for the product.");
        }
        if (status != ProductStatus.DISPONIBLE || stock < command.getQuantity()) {
            AggregateLifecycle.apply(new StockReservationFailedEvent(productId, command.getOrderId(), command.getQuantity(),
                    status != ProductStatus.DISPONIBLE ? "Product is not available." : "Insufficient stock."));
            return;
        }
        AggregateLifecycle.apply(new StockReservedEvent(productId, command.getOrderId(), command.getQuantity()));
    }

    @CommandHandler
    public void handle(ReleaseStockCommand command) {
        requireText(command.getOrderId(), "Order id");
        if (command.getQuantity() <= 0) throw new InventoryException("Release quantity must be positive.");
        Integer reserved = reservations.get(command.getOrderId());
        if (reserved == null || command.getQuantity() > reserved) {
            throw new InventoryException("Release quantity exceeds the reservation for this order.");
        }
        AggregateLifecycle.apply(new StockReleasedEvent(productId, command.getOrderId(), command.getQuantity()));
    }

    @CommandHandler
    public void handle(ChangeProductStatusCommand command) {
        if (command.getStatus() == null || command.getStatus() == ProductStatus.RUPTURE) {
            throw new InventoryException("Status must be selected; stock status is managed automatically.");
        }
        if (status == ProductStatus.ABANDON || status == ProductStatus.RUPTURE) {
            throw new InventoryException("An abandoned or out-of-stock product cannot change status manually.");
        }
        if (command.getStatus() == ProductStatus.DISPONIBLE && stock == 0) {
            throw new InventoryException("A product without stock cannot be made available.");
        }
        if (status == command.getStatus()) return;
        AggregateLifecycle.apply(new nawal.enset.ma.commonapi.events.inventory.ProductStatusChangedEvent(productId, command.getStatus()));
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        productId = event.productId(); name = event.name(); price = event.price(); stock = event.stock();
        status = event.status(); categoryId = event.categoryId(); reservations = new HashMap<>();
    }

    @EventSourcingHandler
    public void on(StockReservedEvent event) {
        stock -= event.quantity(); reservations.merge(event.orderId(), event.quantity(), Integer::sum);
        if (stock == 0) status = ProductStatus.RUPTURE;
    }

    @EventSourcingHandler
    public void on(StockReleasedEvent event) {
        stock += event.quantity();
        int remaining = reservations.getOrDefault(event.orderId(), 0) - event.quantity();
        if (remaining == 0) reservations.remove(event.orderId()); else reservations.put(event.orderId(), remaining);
        if (status == ProductStatus.RUPTURE) status = ProductStatus.DISPONIBLE;
    }

    @EventSourcingHandler
    public void on(nawal.enset.ma.commonapi.events.inventory.ProductStatusChangedEvent event) { status = event.status(); }

    private static void requireText(String value, String label) {
        if (value == null || value.isBlank()) throw new InventoryException(label + " is required.");
    }
}
