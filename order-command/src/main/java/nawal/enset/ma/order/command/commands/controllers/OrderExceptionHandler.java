package nawal.enset.ma.order.command.commands.controllers;

import nawal.enset.ma.order.command.commands.aggregate.OrderBusinessException;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class OrderExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> invalidInput(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream().map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst().orElse("Invalid request.");
        return error(HttpStatus.BAD_REQUEST, message);
    }
    @ExceptionHandler(OrderBusinessException.class)
    public ResponseEntity<Map<String, Object>> businessRule(OrderBusinessException exception) {
        return error(HttpStatus.CONFLICT, exception.getMessage());
    }
    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("timestamp", Instant.now(), "status", status.value(), "error", message));
    }
}
