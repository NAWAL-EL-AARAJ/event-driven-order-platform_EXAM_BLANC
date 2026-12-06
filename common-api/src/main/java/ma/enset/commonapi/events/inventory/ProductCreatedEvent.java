package ma.enset.commonapi.events.inventory;

import ma.enset.commonapi.enumirations.ProductStatus;
import java.math.BigDecimal;

public record ProductCreatedEvent(
        String productId,
        String name,
        BigDecimal price,
        int stock,
        ProductStatus status,
        String categoryId) {
}
