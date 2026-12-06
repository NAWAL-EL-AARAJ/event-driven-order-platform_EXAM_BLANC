package nawal.enset.ma.inventory.query.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "processed_inventory_events")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProcessedInventoryEvent {
    @Id private String eventId;
    public ProcessedInventoryEvent(String eventId) { this.eventId = eventId; }
}
