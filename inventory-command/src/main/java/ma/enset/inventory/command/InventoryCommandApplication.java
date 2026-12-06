package ma.enset.inventory.command;

import ma.enset.kafkapublisher.KafkaDomainEventPublisher;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@EntityScan(basePackages = {"ma.enset.inventory", "org.axonframework.eventhandling.tokenstore.jpa"})
@Import(KafkaDomainEventPublisher.class)
public class InventoryCommandApplication {
    public static void main(String[] args) {
        SpringApplication.run(InventoryCommandApplication.class, args);
    }
}
