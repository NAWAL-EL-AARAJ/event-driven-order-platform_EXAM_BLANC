package nawal.enset.ma.customer.command.commands.aggregate;

public class InvalidCustomerException extends RuntimeException {

    public InvalidCustomerException(String message) {
        super(message);
    }
}
