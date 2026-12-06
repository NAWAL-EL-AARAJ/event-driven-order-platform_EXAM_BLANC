package nawal.enset.ma.customer.query.repository;

import nawal.enset.ma.customer.query.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, String> {
}
