package ma.enset.commonapi.events.customer;

public record CustomerCreatedEvent(
        String customerId,
        String name,
        String address,
        String email,
        String phone) {
}
