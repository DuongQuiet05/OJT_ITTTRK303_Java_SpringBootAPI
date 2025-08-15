package com.ra.base_spring_boot.advice;

import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpForbiden;
import com.ra.base_spring_boot.exception.TokenRevokedException;
import jakarta.validation.ConstraintViolationException;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationException(MethodArgumentNotValidException ex) {
        List<Map<String, String>> errorList = ex.getFieldErrors().stream()
                .map(error -> Map.of("field", error.getField(), "message", error.getDefaultMessage()))
                .toList();

        ApiResponse<Object> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage("Dữ liệu không hợp lệ");
        response.setData(null);
        response.setErrors(new ArrayList<>(errorList)); // cast đúng chuẩn
        response.setTimestamp(LocalDateTime.now());

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiResponse<Object>> handleNotFound(NoSuchElementException ex) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage("Không tìm thấy tài nguyên");
        response.setData(null);
        response.setErrors(List.of(Map.of("message", ex.getMessage())));
        response.setTimestamp(LocalDateTime.now());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> handleInvalidJson(HttpMessageNotReadableException ex) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage("Dữ liệu JSON không hợp lệ");
        response.setData(null);
        response.setErrors(List.of(Map.of("message", ex.getMostSpecificCause().getMessage())));
        response.setTimestamp(LocalDateTime.now());

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleConstraintViolation(ConstraintViolationException ex) {
        List<Map<String, String>> violations = ex.getConstraintViolations().stream()
                .map(v -> Map.of("field", v.getPropertyPath().toString(), "message", v.getMessage()))
                .toList();

        ApiResponse<Object> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage("Vi phạm ràng buộc dữ liệu");
        response.setData(null);
        response.setErrors(new ArrayList<>(violations));
        response.setTimestamp(LocalDateTime.now());

        return ResponseEntity.badRequest().body(response);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGeneralError(Exception ex) {

        ApiResponse<Object> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage("Lỗi không xác định");
        response.setData(null);
        response.setErrors(List.of(Map.of("message", ex.getMessage())));
        response.setTimestamp(LocalDateTime.now());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(HttpForbiden.class)
    public ResponseEntity<ApiResponse<Object>> handleForbidden(HttpForbiden ex) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage("Không đủ quyền");
        response.setData(null);
        response.setErrors(List.of(Map.of("message", ex.getMessage())));
        response.setTimestamp(LocalDateTime.now());

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    @ExceptionHandler(HttpBadRequest.class)
    public ResponseEntity<ApiResponse<Object>> handleBadRequest(HttpBadRequest ex) {
        ApiResponse<Object> res = new ApiResponse<>();
        res.setSuccess(false);
        res.setMessage("Yêu cầu không hợp lệ");
        res.setErrors(List.of(Map.of("message", ex.getMessage())));
        res.setTimestamp(LocalDateTime.now());
        res.setData(null);

        return ResponseEntity.badRequest().body(res);
    }

//    @ExceptionHandler(TokenRevokedException.class)
//    public ResponseEntity<ApiResponse<Object>> handleTokenRevoked(TokenRevokedException ex) {
//        ApiResponse<Object> response = new ApiResponse<>();
//        response.setSuccess(false);
//        response.setMessage("Token không hợp lệ hoặc đã bị thu hồi");
//        response.setData(null);
//        response.setErrors(List.of(Map.of("message", ex.getMessage())));
//        response.setTimestamp(LocalDateTime.now());
//
//        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
//    }

}