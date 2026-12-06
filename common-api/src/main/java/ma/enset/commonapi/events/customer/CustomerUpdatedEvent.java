package ma.enset.commonapi.events.customer;

public record CustomerUpdatedEvent(
        String customerId,
        String name,
        String address,
        String email,
        String phone) {
}
