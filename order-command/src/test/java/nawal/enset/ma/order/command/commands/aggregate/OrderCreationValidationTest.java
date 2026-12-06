package nawal.enset.ma.order.command.commands.aggregate;

import nawal.enset.ma.commonapi.commands.order.CreateOrderCommand;
import nawal.enset.ma.commonapi.enumirations.OrderStatus;
import nawal.enset.ma.commonapi.events.order.OrderCreatedEvent;
import nawal.enset.ma.commonapi.order.OrderLineData;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderCreationValidationTest {
    private static final LocalDateTime ORDER_DATE = LocalDateTime.parse("2026-01-01T10:00:00");
    private static final LocalDateTime DELIVERY_DATE = ORDER_DATE.plusDays(3);
    private AggregateTestFixture<OrderAggregate> fixture;

    @BeforeEach
    void setUp() { fixture = new AggregateTestFixture<>(OrderAggregate.class); }

    @Test
    void totalSumsAllLinesWithTheirDiscounts() {
        OrderLineData a = line("l-1", "p-1", 2, "15.50", "0");
        OrderLineData b = line("l-2", "p-2", 1, "100.00", "25");
        fixture.givenNoPriorActivity()
                .when(order(List.of(a, b)))
                .expectEvents(new OrderCreatedEvent("o-1", ORDER_DATE, DELIVERY_DATE, "1 Main St", OrderStatus.CREE,
                        "c-1", List.of(a, b), new BigDecimal("106.00")));
    }

    @Test
    void fullDiscountGivesZeroTotal() {
        OrderLineData free = line("l-1", "p-1", 3, "9.99", "100");
        fixture.givenNoPriorActivity()
                .when(order(List.of(free)))
                .expectEvents(new OrderCreatedEvent("o-1", ORDER_DATE, DELIVERY_DATE, "1 Main St", OrderStatus.CREE,
                        "c-1", List.of(free), new BigDecimal("0.00")));
    }

    @Test
    void deliveryDateMustBeAfterOrderDate() {
        fixture.givenNoPriorActivity()
                .when(new CreateOrderCommand("o-1", "c-1", ORDER_DATE, ORDER_DATE, "1 Main St", List.of(validLine())))
                .expectException(OrderBusinessException.class);
    }

    @Test
    void missingDatesAreRejected() {
        fixture.givenNoPriorActivity()
                .when(new CreateOrderCommand("o-1", "c-1", null, DELIVERY_DATE, "1 Main St", List.of(validLine())))
                .expectException(OrderBusinessException.class);
    }

    @Test
    void customerIsRequired() {
        fixture.givenNoPriorActivity()
                .when(new CreateOrderCommand("o-1", " ", ORDER_DATE, DELIVERY_DATE, "1 Main St", List.of(validLine())))
                .expectException(OrderBusinessException.class);
    }

    @Test
    void deliveryAddressIsRequired() {
        fixture.givenNoPriorActivity()
                .when(new CreateOrderCommand("o-1", "c-1", ORDER_DATE, DELIVERY_DATE, null, List.of(validLine())))
                .expectException(OrderBusinessException.class);
    }

    @Test
    void emptyOrderIsRejected() {
        fixture.givenNoPriorActivity()
                .when(order(List.of()))
                .expectException(OrderBusinessException.class);
    }

    @Test
    void nullLineIsRejected() {
        fixture.givenNoPriorActivity()
                .when(order(Arrays.asList(validLine(), null)))
                .expectException(OrderBusinessException.class);
    }

    @Test
    void nonPositiveQuantityIsRejected() {
        fixture.givenNoPriorActivity()
                .when(order(List.of(line("l-1", "p-1", 0, "10.00", "0"))))
                .expectException(OrderBusinessException.class);
    }

    @Test
    void nonPositiveUnitPriceIsRejected() {
        fixture.givenNoPriorActivity()
                .when(order(List.of(line("l-1", "p-1", 1, "0", "0"))))
                .expectException(OrderBusinessException.class);
    }

    @Test
    void discountAboveHundredIsRejected() {
        fixture.givenNoPriorActivity()
                .when(order(List.of(line("l-1", "p-1", 1, "10.00", "100.01"))))
                .expectException(OrderBusinessException.class);
    }

    @Test
    void negativeDiscountIsRejected() {
        fixture.givenNoPriorActivity()
                .when(order(List.of(line("l-1", "p-1", 1, "10.00", "-1"))))
                .expectException(OrderBusinessException.class);
    }

    private static CreateOrderCommand order(List<OrderLineData> lines) {
        return new CreateOrderCommand("o-1", "c-1", ORDER_DATE, DELIVERY_DATE, "1 Main St", lines);
    }

    private static OrderLineData validLine() {
        return line("l-1", "p-1", 1, "10.00", "0");
    }

    private static OrderLineData line(String id, String productId, int qty, String price, String discount) {
        return new OrderLineData(id, productId, qty, new BigDecimal(price), new BigDecimal(discount));
    }
}
