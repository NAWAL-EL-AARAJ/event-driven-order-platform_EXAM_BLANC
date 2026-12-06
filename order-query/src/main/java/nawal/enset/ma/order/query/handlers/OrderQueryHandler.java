package nawal.enset.ma.order.query.handlers;

import nawal.enset.ma.order.query.dtos.OrderLineResponse;
import nawal.enset.ma.order.query.dtos.OrderResponse;
import nawal.enset.ma.order.query.entity.Order;
import nawal.enset.ma.order.query.entity.OrderLine;
import nawal.enset.ma.order.query.querys.CountOrdersQuery;
import nawal.enset.ma.order.query.querys.GetOrderByIdQuery;
import nawal.enset.ma.order.query.querys.GetOrdersQuery;
import nawal.enset.ma.order.query.repository.OrderRepository;
import java.util.List;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(readOnly = true)
public class OrderQueryHandler {
    private final OrderRepository repository;
    public OrderQueryHandler(OrderRepository repository) { this.repository = repository; }

    @QueryHandler
    public List<OrderResponse> handle(GetOrdersQuery query) {
        PageRequest pageable = PageRequest.of(query.page(), query.size(), Sort.by(Sort.Direction.DESC, "orderDate"));
        Page<Order> page = query.customerId() == null ? repository.findAll(pageable) : repository.findByCustomerId(query.customerId(), pageable);
        return page.map(this::toResponse).getContent();
    }

    @QueryHandler
    public Long handle(CountOrdersQuery query) {
        return query.customerId() == null ? repository.count() : repository.countByCustomerId(query.customerId());
    }

    @QueryHandler
    public OrderResponse handle(GetOrderByIdQuery query) {
        return repository.findById(query.orderId()).map(this::toResponse)
                .orElseThrow(() -> new OrderNotFoundException(query.orderId()));
    }

    private OrderResponse toResponse(Order order) {
        List<OrderLineResponse> lines = order.getLines().stream().map(this::toResponse).toList();
        return new OrderResponse(order.getId(), order.getCustomerId(), order.getOrderDate(), order.getDeliveryDate(),
                order.getDeliveryAddress(), order.getStatus(), order.getTotalAmount(), lines);
    }

    private OrderLineResponse toResponse(OrderLine line) {
        return new OrderLineResponse(line.getId(), line.getProductId(), line.getQuantity(), line.getUnitPrice(), line.getDiscount());
    }
}
