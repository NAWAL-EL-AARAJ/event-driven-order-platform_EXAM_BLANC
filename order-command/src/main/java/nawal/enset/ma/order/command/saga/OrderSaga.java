package nawal.enset.ma.order.command.saga;

import nawal.enset.ma.commonapi.commands.inventory.ReleaseStockCommand;
import nawal.enset.ma.commonapi.commands.inventory.ReserveStockCommand;
import nawal.enset.ma.commonapi.commands.order.AbandonOrderCommand;
import nawal.enset.ma.commonapi.commands.order.ConfirmOrderCommand;
import nawal.enset.ma.commonapi.enumirations.OrderStatus;
import nawal.enset.ma.commonapi.events.inventory.StockReservationFailedEvent;
import nawal.enset.ma.commonapi.events.inventory.StockReservedEvent;
import nawal.enset.ma.commonapi.events.order.OrderCreatedEvent;
import nawal.enset.ma.commonapi.events.order.OrderStatusChangedEvent;
import nawal.enset.ma.commonapi.order.OrderLineData;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.deadline.DeadlineManager;
import org.axonframework.deadline.annotation.DeadlineHandler;
import org.axonframework.modelling.saga.EndSaga;
import org.axonframework.modelling.saga.SagaEventHandler;
import org.axonframework.modelling.saga.SagaLifecycle;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.spring.stereotype.Saga;
import org.springframework.beans.factory.annotation.Autowired;

@Saga
public class OrderSaga {
    private static final String DEADLINE_NAME = "order-reservation-timeout";

    @Autowired private transient CommandGateway commandGateway;
    @Autowired private transient DeadlineManager deadlineManager;

    private String orderId;
    private List<OrderLineData> lines = new ArrayList<>();
    private Set<String> responses = new HashSet<>();
    private List<OrderLineData> reserved = new ArrayList<>();
    private boolean reservationFailed;
    private boolean abandoned;
    private boolean compensationSent;
    private String deadlineToken;
    private String finalDeadlineToken;

    @StartSaga
    @SagaEventHandler(associationProperty = "orderId")
    public void on(OrderCreatedEvent event) {
        orderId = event.orderId();
        lines = new ArrayList<>(event.lines());
        deadlineToken = deadlineManager.schedule(Duration.ofSeconds(30), DEADLINE_NAME, orderId);
        for (OrderLineData line : lines) {
            commandGateway.send(new ReserveStockCommand(line.productId(), orderId, line.quantity()));
        }
    }

    @SagaEventHandler(associationProperty = "orderId")
    public void on(StockReservedEvent event) {
        if (!responses.add(event.productId())) return;
        OrderLineData line = lineFor(event.productId());
        if (line == null) return;
        if (reservationFailed) {
            release(line);
        } else {
            reserved.add(line);
        }
        completeIfReady();
    }

    @SagaEventHandler(associationProperty = "orderId")
    public void on(StockReservationFailedEvent event) {
        if (!responses.add(event.productId())) return;
        reservationFailed = true;
        completeIfReady();
    }

    @SagaEventHandler(associationProperty = "orderId")
    public void on(OrderStatusChangedEvent event) {
        if (event.status() == OrderStatus.ACTIVEE) {
            cancelDeadline();
            SagaLifecycle.end();
        } else if (event.status() == OrderStatus.ABANDONNEE) {
            abandoned = true;
            endIfComplete();
        }
    }

    @DeadlineHandler(deadlineName = DEADLINE_NAME)
    public void onReservationTimeout(String timedOutOrderId) {
        if (!orderId.equals(timedOutOrderId)) return;
        reservationFailed = true;
        compensate();
        commandGateway.send(new AbandonOrderCommand(orderId));
        finalDeadlineToken = deadlineManager.schedule(Duration.ofSeconds(30), "order-reservation-timeout-final", orderId);
    }

    @DeadlineHandler(deadlineName = "order-reservation-timeout-final")
    public void onFinalTimeout(String timedOutOrderId) {
        if (orderId.equals(timedOutOrderId)) SagaLifecycle.end();
    }

    private void completeIfReady() {
        if (responses.size() < lines.size()) return;
        cancelDeadline();
        if (reservationFailed) {
            compensate();
            if (!abandoned) commandGateway.send(new AbandonOrderCommand(orderId));
            else endIfComplete();
        } else {
            commandGateway.send(new ConfirmOrderCommand(orderId));
        }
    }

    private void compensate() {
        if (compensationSent) return;
        compensationSent = true;
        for (OrderLineData line : reserved) release(line);
    }

    private void endIfComplete() {
        if (abandoned && responses.size() >= lines.size()) {
            cancelDeadline();
            if (finalDeadlineToken != null) deadlineManager.cancelSchedule("order-reservation-timeout-final", finalDeadlineToken);
            SagaLifecycle.end();
        }
    }

    private void release(OrderLineData line) {
        commandGateway.send(new ReleaseStockCommand(line.productId(), orderId, line.quantity()));
    }

    private OrderLineData lineFor(String productId) {
        return lines.stream().filter(line -> line.productId().equals(productId)).findFirst().orElse(null);
    }

    private void cancelDeadline() {
        if (deadlineToken != null) {
            deadlineManager.cancelSchedule(DEADLINE_NAME, deadlineToken);
            deadlineToken = null;
        }
    }
}
