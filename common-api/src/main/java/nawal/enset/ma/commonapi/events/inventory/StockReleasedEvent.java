package nawal.enset.ma.commonapi.events.inventory;

public record StockReleasedEvent(
        String productId,
        String orderId,
        int quantity) {
}
