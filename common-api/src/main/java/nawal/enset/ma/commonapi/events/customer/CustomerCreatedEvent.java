package nawal.enset.ma.commonapi.events.customer;

public record CustomerCreatedEvent(
        String customerId,
        String name,
        String address,
        String email,
        String phone) {
}
