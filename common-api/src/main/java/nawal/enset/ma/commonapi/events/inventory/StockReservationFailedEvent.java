package nawal.enset.ma.commonapi.events.inventory;

public record StockReservationFailedEvent(
        String productId,
        String orderId,
        int quantity,
        String reason) {
}
