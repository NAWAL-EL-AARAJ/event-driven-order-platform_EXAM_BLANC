package ma.enset.inventory.query.repository;

import ma.enset.inventory.query.entity.ProcessedInventoryEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedInventoryEventRepository extends JpaRepository<ProcessedInventoryEvent, String> { }
