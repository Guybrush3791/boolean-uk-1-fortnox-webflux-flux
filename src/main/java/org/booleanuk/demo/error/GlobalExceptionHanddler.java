package org.booleanuk.demo.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.result.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.server.ServerWebExchange;

import java.time.Instant;

@Order(1)
@RestControllerAdvice
public class GlobalExceptionHanddler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHanddler.class);

@ExceptionHandler(CustomException.CargoNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleCargoNotFound(CustomException.CargoNotFoundException ex, ServerWebExchange exchange)
{
    ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());

    pd.setTitle("Resource not found");
    pd.setProperty("timestamp", Instant.now().toString());
    pd.setProperty("path", exchange.getRequest().getPath().value());

    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(pd);
}
    @ExceptionHandler(CustomException.UnknownNationException.class)
    public ResponseEntity handleCargoNotFound(CustomException.UnknownNationException ex, ServerWebExchange exchange)
    {
        log.error("This ship is of unknown origin", exchange.getRequest());
        return ResponseEntity.ok().build();
    }
}
