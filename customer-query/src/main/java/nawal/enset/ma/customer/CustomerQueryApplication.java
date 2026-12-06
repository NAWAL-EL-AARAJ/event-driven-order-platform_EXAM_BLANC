package nawal.enset.ma.customer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan(basePackages = {
        "nawal.enset.ma.customer",
        "org.axonframework.eventhandling.tokenstore.jpa"
})
public class CustomerQueryApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerQueryApplication.class, args);
    }
}
