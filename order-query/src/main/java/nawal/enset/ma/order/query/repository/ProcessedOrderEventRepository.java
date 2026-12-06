package nawal.enset.ma.order.query.repository;

import nawal.enset.ma.order.query.entity.ProcessedOrderEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedOrderEventRepository extends JpaRepository<ProcessedOrderEvent, String> { }
