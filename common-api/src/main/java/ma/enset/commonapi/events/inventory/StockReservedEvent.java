package ma.enset.commonapi.events.inventory;

public record StockReservedEvent(
        String productId,
        String orderId,
        int quantity) {
}
