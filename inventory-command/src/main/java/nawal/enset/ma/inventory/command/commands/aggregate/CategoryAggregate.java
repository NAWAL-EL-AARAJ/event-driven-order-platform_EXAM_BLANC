package nawal.enset.ma.inventory.command.commands.aggregate;

import nawal.enset.ma.commonapi.commands.inventory.CreateCategoryCommand;
import nawal.enset.ma.commonapi.events.inventory.CategoryCreatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class CategoryAggregate {
    @AggregateIdentifier
    private String categoryId;
    private String name;

    protected CategoryAggregate() { }

    @CommandHandler
    public CategoryAggregate(CreateCategoryCommand command) {
        if (command.getCategoryId() == null || command.getCategoryId().isBlank()
                || command.getName() == null || command.getName().isBlank()) {
            throw new InventoryException("Category id and name are required.");
        }
        AggregateLifecycle.apply(new CategoryCreatedEvent(command.getCategoryId(), command.getName().trim(),
                command.getDescription() == null ? "" : command.getDescription().trim()));
    }

    @EventSourcingHandler
    public void on(CategoryCreatedEvent event) {
        categoryId = event.categoryId();
        name = event.name();
    }
}
