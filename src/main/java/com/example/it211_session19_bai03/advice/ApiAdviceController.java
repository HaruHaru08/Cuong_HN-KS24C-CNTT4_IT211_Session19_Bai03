package com.example.it211_session19_bai03.advice;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.example.it211_session19_bai03.model.dto.response.ApiDataResponse;

@RestControllerAdvice
public class ApiAdviceController {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiDataResponse<String>> handleRuntimeException(RuntimeException ex) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                false,
                ex.getMessage(),
                null,
                null,
                HttpStatus.BAD_REQUEST
        ), HttpStatus.BAD_REQUEST);
    }
}
