package nawal.enset.ma.inventory.command.commands.aggregate;

import nawal.enset.ma.commonapi.commands.inventory.CreateCategoryCommand;
import nawal.enset.ma.commonapi.events.inventory.CategoryCreatedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CategoryAggregateTest {
    private AggregateTestFixture<CategoryAggregate> fixture;
    @BeforeEach void setUp() { fixture = new AggregateTestFixture<>(CategoryAggregate.class); }

    @Test
    void createsCategory() {
        fixture.givenNoPriorActivity().when(new CreateCategoryCommand("c-1", " Hardware ", " Tools "))
                .expectEvents(new CategoryCreatedEvent("c-1", "Hardware", "Tools"));
    }

    @Test
    void requiresCategoryName() {
        fixture.givenNoPriorActivity().when(new CreateCategoryCommand("c-1", " ", "desc"))
                .expectException(InventoryException.class);
    }
}
