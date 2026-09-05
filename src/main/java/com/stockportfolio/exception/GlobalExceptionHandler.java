package com.stockportfolio.exception;

import com.stockportfolio.dto.response.ResponseDTO;
import com.stockportfolio.util.MessageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler advice intercepting all exceptions thrown by REST controllers.
 * <p>
 * Standardizes error responses across the entire application into unified {@link ResponseDTO} structures
 * using {@link MessageUtil} to dynamically resolve error messages.
 * </p>
 */
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageUtil messageUtil;

    /**
     * Handles {@link ResourceNotFoundException} when an entity (User, Stock) is missing.
     *
     * @param ex the exception
     * @return 404 NOT_FOUND with error message wrapped in {@link ResponseDTO}
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ResponseDTO<Void>> handleResourceNotFound(ResourceNotFoundException ex) {
        /*
         * Maps ResourceNotFoundException to HTTP 404 NOT FOUND
         */
        return new ResponseEntity<>(new ResponseDTO<>(ex.getMessage(), null), HttpStatus.NOT_FOUND);
    }

    /**
     * Handles {@link BadRequestException} when business validation rules fail.
     *
     * @param ex the exception
     * @return 400 BAD_REQUEST with error message wrapped in {@link ResponseDTO}
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ResponseDTO<Void>> handleBadRequest(BadRequestException ex) {
        /*
         * Maps BadRequestException to HTTP 400 BAD REQUEST
         */
        return new ResponseEntity<>(new ResponseDTO<>(ex.getMessage(), null), HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles {@link DuplicateResourceException} when unique DB constraints fail (duplicate username/email).
     *
     * @param ex the exception
     * @return 409 CONFLICT with error message wrapped in {@link ResponseDTO}
     */
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ResponseDTO<Void>> handleDuplicateResource(DuplicateResourceException ex) {
        /*
         * Maps DuplicateResourceException to HTTP 409 CONFLICT
         */
        return new ResponseEntity<>(new ResponseDTO<>(ex.getMessage(), null), HttpStatus.CONFLICT);
    }

    /**
     * Handles {@link BadCredentialsException} when login credentials (username/password) are incorrect.
     *
     * @param ex the exception
     * @return 401 UNAUTHORIZED with message wrapped in {@link ResponseDTO}
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ResponseDTO<Void>> handleBadCredentials(BadCredentialsException ex) {
        /*
         * Maps BadCredentialsException to HTTP 401 UNAUTHORIZED
         */
        return new ResponseEntity<>(new ResponseDTO<>(messageUtil.getMessage("auth.bad.credentials"), null), HttpStatus.UNAUTHORIZED);
    }

    /**
     * Handles {@link UnauthorizedException} when JWT token is absent or invalid.
     *
     * @param ex the exception
     * @return 403 FORBIDDEN with message wrapped in {@link ResponseDTO}
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ResponseDTO<Void>> handleUnauthorized(UnauthorizedException ex) {
        /*
         * Maps UnauthorizedException to HTTP 403 FORBIDDEN
         */
        return new ResponseEntity<>(new ResponseDTO<>(ex.getMessage(), null), HttpStatus.FORBIDDEN);
    }

    /**
     * Handles Spring Security {@link AccessDeniedException} when user lacks required role permissions.
     *
     * @param ex the exception
     * @return 403 FORBIDDEN with message wrapped in {@link ResponseDTO}
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ResponseDTO<Void>> handleAccessDenied(AccessDeniedException ex) {
        /*
         * Maps AccessDeniedException to HTTP 403 FORBIDDEN
         */
        return new ResponseEntity<>(new ResponseDTO<>(messageUtil.getMessage("auth.access.denied"), null), HttpStatus.FORBIDDEN);
    }

    /**
     * Handles validation errors triggered by {@code @Valid} annotations on request body DTOs.
     *
     * @param ex {@link MethodArgumentNotValidException}
     * @return 400 BAD_REQUEST containing map of field-level validation error messages
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseDTO<Map<String, String>>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        /*
         * Collect field name -> validation failure message mapping from binding result
         */
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        return new ResponseEntity<>(new ResponseDTO<>(messageUtil.getMessage("validation.failed"), errors), HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles file upload size limits exceeded.
     *
     * @param ex {@link MaxUploadSizeExceededException}
     * @return 400 BAD_REQUEST with upload size limit error message
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ResponseDTO<Void>> handleMaxSizeException(MaxUploadSizeExceededException ex) {
        /*
         * Maps MaxUploadSizeExceededException to HTTP 400 BAD REQUEST
         */
        return new ResponseEntity<>(new ResponseDTO<>(messageUtil.getMessage("file.upload.size.exceeded"), null), HttpStatus.BAD_REQUEST);
    }

    /**
     * Catches any unhandled global exceptions.
     *
     * @param ex generic {@link Exception}
     * @return 500 INTERNAL_SERVER_ERROR
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseDTO<Void>> handleGenericException(Exception ex) {
        /*
         * Fallback catch-all returning HTTP 500 INTERNAL SERVER ERROR
         */
        return new ResponseEntity<>(new ResponseDTO<>(messageUtil.getMessage("error.unexpected", ex.getMessage()), null), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
