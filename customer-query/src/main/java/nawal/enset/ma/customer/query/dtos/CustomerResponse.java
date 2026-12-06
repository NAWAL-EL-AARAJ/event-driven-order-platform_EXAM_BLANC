package nawal.enset.ma.customer.query.dtos;

public record CustomerResponse(
        String id,
        String name,
        String address,
        String email,
        String phone) {
}
