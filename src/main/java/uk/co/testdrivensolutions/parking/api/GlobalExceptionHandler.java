package uk.co.testdrivensolutions.parking.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import uk.co.testdrivensolutions.parking.exception.ParkingFullException;
import uk.co.testdrivensolutions.parking.exception.VehicleAlreadyParkedException;
import uk.co.testdrivensolutions.parking.exception.VehicleNotParkedException;

import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error",
                "An unexpected error occurred");
    }

    @ExceptionHandler(ParkingFullException.class)
    public ProblemDetail handleParkingFull(ParkingFullException ex) {
        log.info("Rejected: {}", ex.getMessage());
        return problem(HttpStatus.CONFLICT, "Car park full", ex.getMessage());
    }

    @ExceptionHandler(VehicleAlreadyParkedException.class)
    public ProblemDetail handleVehicleAlreadyParked(VehicleAlreadyParkedException ex) {
        log.info("Rejected: {}", ex.getMessage());
        return problem(HttpStatus.CONFLICT, "Vehicle already parked", ex.getMessage());
    }

    @ExceptionHandler(VehicleNotParkedException.class)
    public ProblemDetail handleVehicleNotParked(VehicleNotParkedException ex) {
        log.info("Rejected: {}", ex.getMessage());
        return problem(HttpStatus.NOT_FOUND, "Vehicle not parked", ex.getMessage());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        var body = problem(HttpStatus.BAD_REQUEST, "Invalid request", "Request validation failed");
        body.setProperty("errors", errors);
        log.info("Rejected invalid request: {}", errors);
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}
