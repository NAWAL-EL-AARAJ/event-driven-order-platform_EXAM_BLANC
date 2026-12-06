package nawal.enset.ma.commonapi.events.customer;

public record CustomerUpdatedEvent(
        String customerId,
        String name,
        String address,
        String email,
        String phone) {
}
