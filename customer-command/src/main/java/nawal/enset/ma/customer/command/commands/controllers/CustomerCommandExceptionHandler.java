package nawal.enset.ma.customer.command.commands.controllers;

import nawal.enset.ma.customer.command.commands.aggregate.InvalidCustomerException;
import java.time.Instant;
import java.util.Locale;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class CustomerCommandExceptionHandler {

    @ExceptionHandler(InvalidCustomerException.class)
    public ResponseEntity<ApiError> handleInvalidCustomer(InvalidCustomerException exception) {
        return response(HttpStatus.BAD_REQUEST, "INVALID_CUSTOMER", exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleInvalidRequest(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("Request validation failed.");
        return response(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", message);
    }

    @ExceptionHandler(AggregateNotFoundException.class)
    public ResponseEntity<ApiError> handleMissingCustomer(AggregateNotFoundException exception) {
        return response(HttpStatus.NOT_FOUND, "CUSTOMER_NOT_FOUND", "Customer was not found.");
    }

    @ExceptionHandler(CommandExecutionException.class)
    public ResponseEntity<ApiError> handleCommandFailure(CommandExecutionException exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof InvalidCustomerException invalidCustomerException) {
                return response(HttpStatus.BAD_REQUEST, "INVALID_CUSTOMER", invalidCustomerException.getMessage());
            }
            if (cause instanceof AggregateNotFoundException) {
                return response(HttpStatus.NOT_FOUND, "CUSTOMER_NOT_FOUND", "Customer was not found.");
            }
            String message = cause.getMessage();
            if (message != null && message.toLowerCase(Locale.ROOT).contains("already exists")) {
                return response(HttpStatus.CONFLICT, "CUSTOMER_ALREADY_EXISTS", "Customer already exists.");
            }
            cause = cause.getCause();
        }
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "COMMAND_FAILED", "The customer command could not be completed.");
    }

    private ResponseEntity<ApiError> response(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(new ApiError(code, message, Instant.now()));
    }
}
