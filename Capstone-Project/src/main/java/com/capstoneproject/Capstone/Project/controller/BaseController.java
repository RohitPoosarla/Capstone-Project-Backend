package com.capstoneproject.Capstone.Project.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.capstoneproject.Capstone.Project.exception.ResourceNotFoundException;
import com.capstoneproject.Capstone.Project.model.ApiResponse;

public abstract class BaseController {

    protected <T> ResponseEntity<ApiResponse<T>> handleError(Exception e) {
        if (e instanceof IllegalArgumentException) {
            // 400 Bad Request
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, null, e.getMessage()));
        } else if (e instanceof ResourceNotFoundException) {
            // 404 Not Found
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, null, e.getMessage()));
        } else {
            // 500 Internal Server Error
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, null, "Internal Server Error: " + e.getMessage()));
        }
    }
}
