package ma.enset.commonapi.events.inventory;

public record StockReleasedEvent(
        String productId,
        String orderId,
        int quantity) {
}
