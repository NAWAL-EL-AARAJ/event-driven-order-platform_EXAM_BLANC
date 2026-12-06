package nawal.enset.ma.order.command.commands.aggregate;

import nawal.enset.ma.commonapi.commands.order.AbandonOrderCommand;
import nawal.enset.ma.commonapi.commands.order.ConfirmOrderCommand;
import nawal.enset.ma.commonapi.commands.order.CreateOrderCommand;
import nawal.enset.ma.commonapi.commands.order.DeliverOrderCommand;
import nawal.enset.ma.commonapi.commands.order.PrepareOrderCommand;
import nawal.enset.ma.commonapi.commands.order.ShipOrderCommand;
import nawal.enset.ma.commonapi.enumirations.OrderStatus;
import nawal.enset.ma.commonapi.events.order.OrderCreatedEvent;
import nawal.enset.ma.commonapi.events.order.OrderStatusChangedEvent;
import nawal.enset.ma.commonapi.order.OrderLineData;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class OrderAggregate {
    @AggregateIdentifier private String orderId;
    private OrderStatus status;

    protected OrderAggregate() { }

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        validate(command);
        List<OrderLineData> lines = List.copyOf(command.getLines());
        BigDecimal total = lines.stream().map(line -> line.unitPrice()
                        .multiply(BigDecimal.valueOf(line.quantity()))
                        .multiply(BigDecimal.ONE.subtract(line.discount().movePointLeft(2))))
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        AggregateLifecycle.apply(new OrderCreatedEvent(command.getOrderId(), command.getOrderDate(), command.getDeliveryDate(),
                command.getDeliveryAddress().trim(), OrderStatus.CREE, command.getCustomerId(), lines, total));
    }

    @CommandHandler public void handle(ConfirmOrderCommand command) { transition(OrderStatus.CREE, OrderStatus.ACTIVEE); }
    @CommandHandler public void handle(PrepareOrderCommand command) { transition(OrderStatus.ACTIVEE, OrderStatus.EN_PREPARATION); }
    @CommandHandler public void handle(ShipOrderCommand command) { transition(OrderStatus.EN_PREPARATION, OrderStatus.EXPEDIEE); }
    @CommandHandler public void handle(DeliverOrderCommand command) { transition(OrderStatus.EXPEDIEE, OrderStatus.LIVREE); }

    @CommandHandler
    public void handle(AbandonOrderCommand command) {
        if (status == OrderStatus.ABANDONNEE) return;
        if (status != OrderStatus.CREE && status != OrderStatus.ACTIVEE) {
            throw new OrderBusinessException("Only a new or active order can be abandoned.");
        }
        changeStatus(OrderStatus.ABANDONNEE);
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) { orderId = event.orderId(); status = event.status(); }

    @EventSourcingHandler
    public void on(OrderStatusChangedEvent event) { status = event.status(); }

    private void transition(OrderStatus expected, OrderStatus next) {
        if (status == next) return;
        if (status != expected) throw new OrderBusinessException("Cannot transition order from " + status + " to " + next + ".");
        changeStatus(next);
    }

    private void changeStatus(OrderStatus next) {
        AggregateLifecycle.apply(new OrderStatusChangedEvent(orderId, status, next, LocalDateTime.now()));
    }

    private static void validate(CreateOrderCommand command) {
        requireText(command.getOrderId(), "Order id");
        requireText(command.getCustomerId(), "Customer id");
        requireText(command.getDeliveryAddress(), "Delivery address");
        if (command.getOrderDate() == null || command.getDeliveryDate() == null
                || !command.getDeliveryDate().isAfter(command.getOrderDate())) {
            throw new OrderBusinessException("Delivery date must be after order date.");
        }
        if (command.getLines() == null || command.getLines().isEmpty()) throw new OrderBusinessException("An order needs at least one line.");
        Set<String> productIds = new HashSet<>();
        for (OrderLineData line : command.getLines()) {
            if (line == null) throw new OrderBusinessException("Order lines cannot be null.");
            requireText(line.productId(), "Product id");
            if (!productIds.add(line.productId())) throw new OrderBusinessException("An order cannot contain duplicate product lines.");
            if (line.quantity() <= 0) throw new OrderBusinessException("Line quantity must be positive.");
            if (line.unitPrice() == null || line.unitPrice().compareTo(BigDecimal.ZERO) <= 0) throw new OrderBusinessException("Unit price must be greater than zero.");
            if (line.discount() == null || line.discount().compareTo(BigDecimal.ZERO) < 0
                    || line.discount().compareTo(BigDecimal.valueOf(100)) > 0) throw new OrderBusinessException("Discount must be between 0 and 100 percent.");
        }
    }

    private static void requireText(String value, String label) {
        if (value == null || value.isBlank()) throw new OrderBusinessException(label + " is required.");
    }
}
