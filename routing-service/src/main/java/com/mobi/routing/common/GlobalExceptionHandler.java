package com.mobi.routing.common;

import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

/**
 * GlobalExceptionHandler participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    /**
     * Executes the routing step of the routing service flow.
     *
     */
    @ExceptionHandler(RoutingException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse routing(RoutingException ex) {
        /**
         * Defines the ErrorResponse contract used by the routing service.
         *
         */
        return new ErrorResponse(Instant.now(), 400, "routing_error", List.of(ex.getMessage()));
    }

    /**
     * Executes the validation step of the routing service flow.
     *
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse validation(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        /**
         * Defines the ErrorResponse contract used by the routing service.
         *
         */
        return new ErrorResponse(Instant.now(), 400, "validation_error", details);
    }
}
