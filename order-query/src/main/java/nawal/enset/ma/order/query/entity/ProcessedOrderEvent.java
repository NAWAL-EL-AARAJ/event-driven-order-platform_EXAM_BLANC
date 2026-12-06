package nawal.enset.ma.order.query.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@Entity @Table(name = "processed_order_events")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProcessedOrderEvent {
    @Id private String eventId;
    public ProcessedOrderEvent(String eventId) { this.eventId = eventId; }
}
