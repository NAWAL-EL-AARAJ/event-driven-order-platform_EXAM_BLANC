package nawal.enset.ma.customer.command;

import nawal.enset.ma.kafkapublisher.KafkaDomainEventPublisher;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@EntityScan(basePackages = {"nawal.enset.ma.customer", "org.axonframework.eventhandling.tokenstore.jpa"})
@Import(KafkaDomainEventPublisher.class)
public class CustomerCommandApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerCommandApplication.class, args);
    }
}
