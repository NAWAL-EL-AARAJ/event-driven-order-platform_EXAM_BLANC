package ma.enset.inventory.query.handlers;

public class InventoryNotFoundException extends RuntimeException {
    public InventoryNotFoundException(String type, String id) { super(type + " not found: " + id); }
}
