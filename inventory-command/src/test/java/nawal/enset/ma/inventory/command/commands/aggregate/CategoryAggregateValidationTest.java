package nawal.enset.ma.inventory.command.commands.aggregate;

import nawal.enset.ma.commonapi.commands.inventory.CreateCategoryCommand;
import nawal.enset.ma.commonapi.events.inventory.CategoryCreatedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CategoryAggregateValidationTest {
    private AggregateTestFixture<CategoryAggregate> fixture;

    @BeforeEach
    void setUp() { fixture = new AggregateTestFixture<>(CategoryAggregate.class); }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void requiresCategoryId(String id) {
        fixture.givenNoPriorActivity().when(new CreateCategoryCommand(id, "Hardware", "Tools"))
                .expectException(InventoryException.class)
                .expectNoEvents();
    }

    @Test
    void requiresNonNullName() {
        fixture.givenNoPriorActivity().when(new CreateCategoryCommand("c-1", null, "Tools"))
                .expectException(InventoryException.class);
    }

    @Test
    void nullDescriptionBecomesEmpty() {
        fixture.givenNoPriorActivity().when(new CreateCategoryCommand("c-1", "Hardware", null))
                .expectEvents(new CategoryCreatedEvent("c-1", "Hardware", ""));
    }
}
