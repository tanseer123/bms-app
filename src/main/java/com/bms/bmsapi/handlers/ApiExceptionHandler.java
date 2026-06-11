package com.bms.bmsapi.handlers;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.bms.bmsapi.dto.ErrorResponse;
import com.bms.service.BMSServiceException;
import com.bms.service.NoDataFoundException;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@ControllerAdvice
@Slf4j
public class ApiExceptionHandler {

    @ExceptionHandler({NoDataFoundException.class})
    public ResponseEntity<ErrorResponse> handleNoHandlerFoundException(
    		NoDataFoundException ex, HttpServletRequest httpServletRequest) {
    	log.error("No data found exception.",ex);
    	ErrorResponse apiErrorResponse = new ErrorResponse("404", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_JSON).body(apiErrorResponse);
    }
    
    @ExceptionHandler({BMSServiceException.class})
    public ResponseEntity<ErrorResponse> handleBMSServiceException(
    		BMSServiceException ex, HttpServletRequest httpServletRequest) {
    	log.error("service exception.",ex);
    	ErrorResponse apiErrorResponse = new ErrorResponse("500", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).contentType(MediaType.APPLICATION_JSON).body(apiErrorResponse);
    }
    
    @ExceptionHandler({Exception.class})
    public ResponseEntity<ErrorResponse> handleException(
    		Exception ex, HttpServletRequest httpServletRequest) {
    	log.error("service exception.",ex);
    	ErrorResponse apiErrorResponse = new ErrorResponse("500", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).contentType(MediaType.APPLICATION_JSON).body(apiErrorResponse);
    }
}