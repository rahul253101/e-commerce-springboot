package com.ecommerce.project.exception;

import com.ecommerce.project.payload.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice

public class MyGlobalExceptions {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,String>> myMethodArgumentNotValidException(MethodArgumentNotValidException e){

        Map<String,String> map = new HashMap<>();

        e.getBindingResult().getAllErrors().forEach( err -> {
            String fieldName  = ((FieldError)err).getField();
            String message = err.getDefaultMessage();
            map.put(fieldName,message);
        });

        return new ResponseEntity<>(map, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ResourcesNotFoundException.class)
    public ResponseEntity<ApiResponse> myResourcesNotFoundException(ResourcesNotFoundException e){
        ApiResponse response = new ApiResponse(e.getMessage(),false);
        return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiResponse> myApiException(ApiException e){
        ApiResponse response = new ApiResponse(e.getMessage(),false);
        return new ResponseEntity<>(response,HttpStatus.BAD_REQUEST);
    }
}
