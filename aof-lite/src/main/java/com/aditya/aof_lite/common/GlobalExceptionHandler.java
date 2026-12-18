package com.aditya.aof_lite.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.aditya.aof_lite.lead.LeadClosedException;
import com.aditya.aof_lite.lead.LeadNotFoundException;

// One place that turns exceptions into clean JSON (RFC 9457 "problem details").
// Laravel equivalent: the render() callbacks in bootstrap/app.php withExceptions().
@RestControllerAdvice
public class GlobalExceptionHandler {

    // @Valid failed on a @RequestBody -> 400 with one message per field
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            // keep the first message per field (blank mobile fails @NotBlank AND @Pattern)
            errors.putIfAbsent(fe.getField(),
                    Objects.requireNonNullElse(fe.getDefaultMessage(), "Invalid value"));
        }
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                errors.size() + " field(s) are invalid");
        pd.setTitle("Validation failed");
        pd.setProperty("errors", errors);
        return pd;
    }

    // Body is not valid JSON, or a field has the wrong type
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadable(HttpMessageNotReadableException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Request body is missing or is not valid JSON");
        pd.setTitle("Malformed request");
        return pd;
    }

    @ExceptionHandler(LeadNotFoundException.class)
    public ProblemDetail handleNotFound(LeadNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Lead not found");
        pd.setProperty("leadId", ex.getId());
        return pd;
    }

    // Domain rule broken inside Lead's constructor (our last line of defence)
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        pd.setTitle("Invalid request");
        return pd;
    }

    @ExceptionHandler(LeadClosedException.class)
    public ProblemDetail handleClosed(LeadClosedException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setTitle("Lead is closed");
        return pd;
    }
}