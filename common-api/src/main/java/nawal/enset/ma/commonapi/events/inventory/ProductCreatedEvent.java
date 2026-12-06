package nawal.enset.ma.commonapi.events.inventory;

import nawal.enset.ma.commonapi.enumirations.ProductStatus;
import java.math.BigDecimal;

public record ProductCreatedEvent(
        String productId,
        String name,
        BigDecimal price,
        int stock,
        ProductStatus status,
        String categoryId) {
}
