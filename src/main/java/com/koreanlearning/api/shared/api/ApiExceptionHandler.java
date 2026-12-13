package com.koreanlearning.api.shared.api;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

/** Consistent API errors without exposing rejected credentials, tokens or SQL. */
@RestControllerAdvice(basePackages = "com.koreanlearning.api.features")
public class ApiExceptionHandler {
    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError invalidRequest(Exception error) {
        List<ApiError.FieldError> fields = error instanceof MethodArgumentNotValidException validation
                ? validation.getBindingResult().getFieldErrors().stream()
                    .map(field -> new ApiError.FieldError(field.getField(), field.getDefaultMessage())).toList()
                : List.of();
        return new ApiError("INVALID_REQUEST", "Invalid request", fields);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> rejected(ResponseStatusException error) {
        HttpStatus status = HttpStatus.resolve(error.getStatusCode().value());
        String code = status == null ? "REQUEST_REJECTED" : status.name();
        String message = error.getReason() == null ? "Request rejected" : error.getReason();
        return ResponseEntity.status(error.getStatusCode()).body(new ApiError(code, message));
    }

    @ExceptionHandler({DataIntegrityViolationException.class, ConcurrencyFailureException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError conflict() { return new ApiError("CONFLICT", "Data changed or violates a constraint; reload and retry"); }

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ApiError databaseUnavailable() { return new ApiError("DATABASE_UNAVAILABLE", "Database unavailable or schema not prepared"); }
}
