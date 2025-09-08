package org.booleanuk.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // cargo ship not found --> get back with error and close communication
    @ExceptionHandler(CargoShipNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(CargoShipNotFoundException ex, ServerWebExchange exchange) {

        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Cargo Ship was Not Found");
        pd.setProperty("timestamp", Instant.now().toString());
        pd.setProperty("path", exchange.getRequest().getPath().value());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(pd);
    }

    // cargo ship on empty location --> get back with error until problem is solved (location is not empty anymore)
    @ExceptionHandler(EmptyLocationException.class)
    public ResponseEntity<ProblemDetail> handleValidation(RuntimeException ex, ServerWebExchange exchange) {

        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Location empty");
        pd.setProperty("timestamp", Instant.now().toString());
        pd.setProperty("path", exchange.getRequest().getPath().value());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(pd);
    }

    // cargo ship is in nation unknown --> don't say anything to client, but log the event
    @ExceptionHandler(UnknownNationException.class)
    public ResponseEntity<ProblemDetail> handleNationUnknown(RuntimeException ex, ServerWebExchange exchange) {

        log.error("Unhandled exception for {} {}",
                exchange.getRequest().getMethod(),
                exchange.getRequest().getURI(), ex);

        return ResponseEntity.ok().build();
    }


    // EXCEPTIONS
    public static class CargoShipNotFoundException extends RuntimeException {
        public CargoShipNotFoundException(int id) {
            super("Cargo ship not found: " + id);
        }
    }

    public static class EmptyLocationException extends RuntimeException {
        public EmptyLocationException(String name) {
            super("Cargo ship " + name + " has empty location");
        }
    }

    public static class UnknownNationException extends RuntimeException {
        public UnknownNationException(String name) {
            super("Cargo ship " + name + " is in unknown nation");
        }
    }

}
