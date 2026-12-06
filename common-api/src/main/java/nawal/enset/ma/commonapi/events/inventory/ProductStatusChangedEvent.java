package nawal.enset.ma.commonapi.events.inventory;

import nawal.enset.ma.commonapi.enumirations.ProductStatus;

public record ProductStatusChangedEvent(String productId, ProductStatus status) {
}
