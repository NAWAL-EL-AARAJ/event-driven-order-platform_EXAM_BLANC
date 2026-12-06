package nawal.enset.ma.commonapi.events.inventory;

public record StockReservedEvent(
        String productId,
        String orderId,
        int quantity) {
}
