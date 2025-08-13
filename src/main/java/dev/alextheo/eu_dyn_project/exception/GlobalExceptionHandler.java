package dev.alextheo.eu_dyn_project.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.validation.ValidationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import jakarta.validation.ConstraintViolationException;

import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for the application.
 * This class uses the ControllerAdvice annotation to provide a centralized exception handling mechanism across all
 * RequestMapping methods. It defines specific handlers for various exceptions to return user-friendly error responses
 * to the client.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles exceptions thrown when method arguments annotated with @Valid fail validation.
     * @param ex the MethodArgumentNotValidException instance.
     * @return a ResponseEntity containing the exception message and a 400 Bad Request status.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            String fieldName = error.getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles exceptions thrown when constraints defined on a class are violated.
     * It extracts the constraint violations, formats them and returns a 400 Bad Request status.
     * @param ex the ConstraintViolationException instance.
     * @return a ResponseEntity containing the exception message and a 400 Bad Request status.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getConstraintViolations().forEach(violation -> {
            String fieldName = violation.getPropertyPath().toString();
            String errorMessage = violation.getMessage();
            errors.put(fieldName, errorMessage);
        });
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles exceptions that occur when the request body cannot be read due to an invalid format or data type.
     * It provides specific error messages for common issues like invalid enum values or date formats.
     * @param ex the HttpMessageNotReadableException instance.
     * @return a ResponseEntity containing the exception message and a 400 Bad Request status.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        String errorMessage = "Invalid JSON format or data type.";
        if (ex.getCause() instanceof InvalidFormatException) {
            InvalidFormatException ife = (InvalidFormatException) ex.getCause();
            if (ife.getTargetType().isEnum()) {
                String enumClassName = ife.getTargetType().getSimpleName();
                String allowedValues = Arrays.toString(ife.getTargetType().getEnumConstants());
                errorMessage = String.format(
                        "Invalid value for enum '%s'. Must be one of %s.",
                        enumClassName,
                        allowedValues
                );
            } else if (ife.getTargetType() == LocalDate.class) {
                errorMessage = "Invalid date format or value. Please use 'YYYY-MM-DD' format.";
            } else {
                errorMessage = "Invalid format for field.";
            }
        }
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", errorMessage);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles generic validation exceptions, often thrown manually from the service layer.
     * @param ex the ValidationException instance.
     * @return a ResponseEntity containing the exception message and a 400 Bad Request status.
     */
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<Object> handleValidationException(ValidationException ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", ex.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles custom exceptions for when a requested user is not found.
     * @param ex the UserNotFoundException instance.
     * @return a ResponseEntity containing the exception message and a 404 Not Found status.
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Object> handleUserNotFoundException(UserNotFoundException ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", ex.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Handles custom exceptions for when a requested address is not found.
     * @param ex the AddressNotFoundException instance.
     * @return a ResponseEntity containing the exception message and a 404 Not Found status.
     */
    @ExceptionHandler(AddressNotFoundException.class)
    public ResponseEntity<Object> handleAddressNotFoundException(AddressNotFoundException ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", ex.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Handles exceptions related to data integrity, such as unique constraint violations.
     * @param ex the DataIntegrityViolationException instance.
     * @return a ResponseEntity containing the exception message and a 400 Bad Request status.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        String errorMessage = "A data integrity violation occurred.";
        Throwable cause = ex.getRootCause();
        if (cause instanceof SQLIntegrityConstraintViolationException) {
            String sqlMessage = cause.getMessage();
            if (sqlMessage != null && sqlMessage.contains("Duplicate entry")) {
                errorMessage = "A user cannot have more than one address of a specific type (work/home).";
            }
        }
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", errorMessage);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
}