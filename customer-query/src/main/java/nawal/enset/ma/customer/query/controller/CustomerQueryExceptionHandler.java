package nawal.enset.ma.customer.query.controller;

import nawal.enset.ma.customer.query.handlers.CustomerNotFoundException;
import java.time.Instant;
import jakarta.validation.ConstraintViolationException;
import org.axonframework.queryhandling.QueryExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class CustomerQueryExceptionHandler {

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ApiError> handleMissingCustomer(CustomerNotFoundException exception) {
        return response(HttpStatus.NOT_FOUND, "CUSTOMER_NOT_FOUND", exception.getMessage());
    }

    @ExceptionHandler(QueryExecutionException.class)
    public ResponseEntity<ApiError> handleQueryFailure(QueryExecutionException exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof CustomerNotFoundException notFoundException) {
                return response(HttpStatus.NOT_FOUND, "CUSTOMER_NOT_FOUND", notFoundException.getMessage());
            }
            cause = cause.getCause();
        }
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "QUERY_FAILED", "The customer query could not be completed.");
    }

    @ExceptionHandler({ConstraintViolationException.class, HandlerMethodValidationException.class})
    public ResponseEntity<ApiError> handleInvalidQuery(Exception exception) {
        return response(HttpStatus.BAD_REQUEST, "INVALID_QUERY", "Query parameters are invalid.");
    }

    private ResponseEntity<ApiError> response(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(new ApiError(code, message, Instant.now()));
    }
}
