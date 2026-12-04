package com.example.vms.exception;

import com.example.vms.exception.custom.*;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Handles application exceptions and converts them into consistent
 * RFC 9457 Problem Details responses.
 */
@Slf4j
@RestControllerAdvice
public class GlobalRestApiExceptionHandler {

    /**
     * Handles requests for resources that do not exist.
     */
    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFoundException(NotFoundException exception) {
        log.warn("Resource not found: {}", exception.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
        problem.setTitle("Resource Not Found");
        return problem;
    }

    /**
     * Handles attempts to create or update a resource
     * that conflicts with an existing resource.
     */
    @ExceptionHandler(DuplicateResourceException.class)
    public ProblemDetail handleDuplicateResourceException(
            DuplicateResourceException exception
    ) {
        log.warn("Duplicate resource: {}", exception.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
        problem.setTitle("Duplicate Resource");
        return problem;
    }

    /**
     * Handles application-level validation failures.
     */
    @ExceptionHandler(BadRequestException.class)
    public ProblemDetail handleBadRequestException(
            BadRequestException exception
    ) {
        log.warn("Invalid request: {}", exception.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
        problem.setTitle("Invalid Input");
        return problem;
    }

    /**
     * Handles invalid values supplied for path, query, or enum parameters.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException exception
    ) {
        log.warn(
                "Invalid parameter value for {}: {}",
                exception.getName(),
                exception.getValue()
        );

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Invalid value for parameter: " + exception.getName()
        );
        problem.setTitle("Invalid Input Type");
        return problem;
    }

    /**
     * Handles Bean Validation failures on request DTOs.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationExceptions(
            MethodArgumentNotValidException exception
    ) {
        Map<String, String> errors = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        error -> error.getField(),
                        error -> error.getDefaultMessage() == null
                                ? "Invalid value"
                                : error.getDefaultMessage(),
                        (first, duplicate) -> first
                ));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Validation failed for one or more fields."
        );
        problem.setTitle("Invalid Input");
        problem.setProperty("errors", errors);
        return problem;
    }

    /**
     * Handles validation failures on controller method parameters, such as
     * non-positive vehicle and document IDs.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolationException(
            ConstraintViolationException exception
    ) {
        Map<String, String> errors = exception.getConstraintViolations()
                .stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        ConstraintViolation::getMessage,
                        (first, duplicate) -> first
                ));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "One or more request parameters are invalid."
        );
        problem.setTitle("Invalid Request Parameter");
        problem.setProperty("errors", errors);
        return problem;
    }

    /**
     * Handles missing required query parameters.
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingRequestParameter(
            MissingServletRequestParameterException exception
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Required request parameter is missing: "
                        + exception.getParameterName()
        );
        problem.setTitle("Missing Request Parameter");
        return problem;
    }

    /**
     * Handles missing required multipart parts, such as the uploaded file.
     */
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ProblemDetail handleMissingRequestPart(
            MissingServletRequestPartException exception
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Required multipart part is missing: "
                        + exception.getRequestPartName()
        );
        problem.setTitle("Missing Multipart Part");
        return problem;
    }

    /**
     * Handles uploads rejected because they exceed the configured request
     * or multipart file-size limit.
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail handleMaxUploadSizeExceeded(
            MaxUploadSizeExceededException exception
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "Uploaded file exceeds the maximum allowed size."
        );
        problem.setTitle("File Too Large");
        return problem;
    }

    /**
     * Handles invalid login credentials.
     */
    @ExceptionHandler(InvalidCredentialsException.class)
    public ProblemDetail handleInvalidCredentials(
            InvalidCredentialsException exception
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                exception.getMessage()
        );
        problem.setTitle("Authentication Failed");
        return problem;
    }

    /**
     * Handles cases where a database record references a file that cannot
     * be found in physical storage.
     */
    @ExceptionHandler(StorageFileNotFoundException.class)
    public ProblemDetail handleStorageFileNotFound(
            StorageFileNotFoundException exception
    ) {
        log.warn("Stored file not found: {}", exception.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
        problem.setTitle("Stored File Not Found");
        return problem;
    }

    /**
     * Handles unexpected file-storage failures without exposing internal
     * filesystem details to API clients.
     */
    @ExceptionHandler(StorageException.class)
    public ProblemDetail handleStorageException(
            StorageException exception
    ) {
        log.error("File storage operation failed", exception);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "A file storage operation could not be completed."
        );
        problem.setTitle("File Storage Error");
        return problem;
    }
}
