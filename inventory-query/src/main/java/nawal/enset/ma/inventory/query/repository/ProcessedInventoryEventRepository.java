package nawal.enset.ma.inventory.query.repository;

import nawal.enset.ma.inventory.query.entity.ProcessedInventoryEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedInventoryEventRepository extends JpaRepository<ProcessedInventoryEvent, String> { }
