package nawal.enset.ma.order.query.repository;

import nawal.enset.ma.order.query.entity.OrderLine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderLineRepository extends JpaRepository<OrderLine, String> { }
