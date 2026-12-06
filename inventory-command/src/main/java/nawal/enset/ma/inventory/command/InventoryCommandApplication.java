package nawal.enset.ma.inventory.command;

import nawal.enset.ma.kafkapublisher.KafkaDomainEventPublisher;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@EntityScan(basePackages = {"nawal.enset.ma.inventory", "org.axonframework.eventhandling.tokenstore.jpa"})
@Import(KafkaDomainEventPublisher.class)
public class InventoryCommandApplication {
    public static void main(String[] args) {
        SpringApplication.run(InventoryCommandApplication.class, args);
    }
}
