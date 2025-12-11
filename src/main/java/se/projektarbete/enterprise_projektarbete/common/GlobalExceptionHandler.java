package se.projektarbete.enterprise_projektarbete.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

// ===============================
// Global hantering av fel i API:t
// ===============================
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Logger för att skriva ut fel i loggen
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ===============================
    // Skapar ett enkelt fel-svar
    // ===============================
    private Map<String, Object> errorBody(String error, String message, HttpStatus status) {
        return Map.of(
                "timestamp", Instant.now().toString(),
                "status", status.value(),
                "error", error,
                "message", message
        );
    }

    // ===============================
    // Fel: ogiltiga värden (@Valid)
    // ===============================
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {

        // Plockar ut första valideringsfelet
        var firstError = ex.getBindingResult()
                .getAllErrors()
                .get(0)
                .getDefaultMessage();

        log.warn("Validation error: {}", firstError, ex);
        HttpStatus status = HttpStatus.BAD_REQUEST;

        return ResponseEntity
                .status(status)
                .body(errorBody("Validation error", firstError, status));
    }

    // ===============================
    // Fel som kastas i koden (IllegalStateException)
    // ===============================
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<?> handleIllegalState(IllegalStateException ex) {

        log.warn("Illegal state: {}", ex.getMessage(), ex);
        HttpStatus status = HttpStatus.BAD_REQUEST;

        return ResponseEntity
                .status(status)
                .body(errorBody("Illegal state", ex.getMessage(), status));
    }

    // ===============================
    // Fel: användaren får inte göra detta
    // ===============================
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDenied(AccessDeniedException ex) {

        log.warn("Access denied: {}", ex.getMessage(), ex);
        HttpStatus status = HttpStatus.FORBIDDEN;

        return ResponseEntity
                .status(status)
                .body(errorBody(
                        "Access denied",
                        "You do not have permission to perform this action",
                        status
                ));
    }

    // ===============================
    // Fel: användare hittas inte
    // ===============================
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<?> handleUserNotFound(UsernameNotFoundException ex) {

        log.warn("User not found: {}", ex.getMessage(), ex);
        HttpStatus status = HttpStatus.NOT_FOUND;

        return ResponseEntity
                .status(status)
                .body(errorBody("User not found", ex.getMessage(), status));
    }

    // ===============================
    // Alla andra fel (oväntade fel)
    // ===============================
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleOther(Exception ex) {

        log.error("Unexpected error", ex);
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        return ResponseEntity
                .status(status)
                .body(errorBody(
                        "Internal server error",
                        "An unexpected error occurred",
                        status
                ));
    }
}
