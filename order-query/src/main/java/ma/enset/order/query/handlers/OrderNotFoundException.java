package ma.enset.order.query.handlers;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String orderId) { super("Order not found: " + orderId); }
}
