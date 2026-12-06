package nawal.enset.ma.inventory.query;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan(basePackages = {"nawal.enset.ma.inventory", "org.axonframework.eventhandling.tokenstore.jpa"})
public class InventoryQueryApplication {
    public static void main(String[] args) { SpringApplication.run(InventoryQueryApplication.class, args); }
}
