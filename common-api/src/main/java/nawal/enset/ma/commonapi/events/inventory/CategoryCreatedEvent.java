package nawal.enset.ma.commonapi.events.inventory;

public record CategoryCreatedEvent(
        String categoryId,
        String name,
        String description) {
}
