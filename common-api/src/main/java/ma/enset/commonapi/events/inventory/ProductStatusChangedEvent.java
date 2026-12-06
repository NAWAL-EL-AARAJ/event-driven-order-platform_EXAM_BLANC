package ma.enset.commonapi.events.inventory;

import ma.enset.commonapi.enumirations.ProductStatus;

public record ProductStatusChangedEvent(String productId, ProductStatus status) {
}
