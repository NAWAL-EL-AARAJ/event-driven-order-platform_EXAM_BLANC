package ma.enset.order.query.repository;

import ma.enset.order.query.entity.OrderLine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderLineRepository extends JpaRepository<OrderLine, String> { }
