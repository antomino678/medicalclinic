package com.antomino678.medicalclinic.exception;

import com.antomino678.medicalclinic.dto.ErrorMessageDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
@Slf4j
@RestControllerAdvice
public class MedicalClinicExceptionHandler {

    @ExceptionHandler(MedicalClinicException.class)
    ResponseEntity<ErrorMessageDto> handleMedicalClinicException (MedicalClinicException exception) {
        log.warn("Request failed with status {}: {}", exception.getStatus(), exception.getMessage());
        return ResponseEntity.status(exception.getStatus()).body(new ErrorMessageDto(exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorMessageDto> handleValidationException(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldError().getDefaultMessage();
        log.warn("Validation failed: {}", message);
        return ResponseEntity.badRequest().body(new ErrorMessageDto(message));
    }
}
