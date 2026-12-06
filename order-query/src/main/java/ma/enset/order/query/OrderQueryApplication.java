package ma.enset.order.query;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan(basePackages = {"ma.enset.order", "org.axonframework.eventhandling.tokenstore.jpa"})
public class OrderQueryApplication {
    public static void main(String[] args) { SpringApplication.run(OrderQueryApplication.class, args); }
}
