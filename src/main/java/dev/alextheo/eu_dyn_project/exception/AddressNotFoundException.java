package dev.alextheo.eu_dyn_project.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception to be thrown when a requested {@link dev.alextheo.eu_dyn_project.Address} is not found.
 * It is annotated to automatically trigger an HTTP 404 Not Found response.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class AddressNotFoundException extends RuntimeException {
    public AddressNotFoundException(String message) {
        // pass the message to RuntimeException's constructor
        super(message);
    }
}
