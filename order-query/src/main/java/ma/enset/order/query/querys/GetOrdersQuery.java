package ma.enset.order.query.querys;

public record GetOrdersQuery(String customerId, int page, int size) { }
