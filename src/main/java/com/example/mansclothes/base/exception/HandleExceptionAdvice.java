package com.example.mansclothes.base.exception;


import jakarta.validation.ValidationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.http.HttpStatus.OK;

@ControllerAdvice
public class HandleExceptionAdvice {
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<?> handleIllegalArgumentException(IllegalArgumentException ex) {
        Map<String, Object> body = Map.of("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(body);
    }
    @ExceptionHandler(EmptyResultDataAccessException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<?> handleEmptyResultDataAccessException(EmptyResultDataAccessException ex) {
        Map<String, Object> body = Map.of("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(body);
    }
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<?> handleException(Exception ex) {
        Map<String, Object> body = Map.of("message",ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR.value()).body(body);
    }

    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ResponseEntity<?> handleUnauthorizedException(UnauthorizedException ex) {
        Map<String, Object> body = Map.of("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED.value()).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    /**
     * InternalAuthenticationServiceException là một exception trong Spring Security,
     *  thường được ném ra khi có sự cố bên trong hệ thống xác thực,
     *  nhưng không liên quan đến thông tin đăng nhập của người dùng như tên đăng nhập hoặc mật khẩu.
     *
     *  Exception này có thể xảy ra khi:
     * Có vấn đề với các dịch vụ nội bộ như cơ sở dữ liệu không truy cập được, dịch vụ xác thực bị lỗi hoặc bị ngắt kết nối.
     * Cấu hình không đúng hoặc không nhất quán trong Spring Security.
     * Các dịch vụ phụ trợ cần thiết cho xác thực (như UserDetailsService hoặc AuthenticationProvider) gặp sự cố hoặc không hoạt động đúng cách.
     *
     */

    @ExceptionHandler(InternalAuthenticationServiceException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<?> handleInternalAuthenticationServiceException(InternalAuthenticationServiceException ex) {
        Map<String, Object> body = Map.of("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR.value()).body(body);
    }

    /**
     * BadCredentialsException là một exception trong Spring Security, một framework bảo mật phổ biến của Java.
     * Exception này được ném ra khi quá trình xác thực (authentication) thất bại, do thông tin đăng nhập không hợp lệ.
     * Thường, điều này xảy ra khi người dùng cung cấp sai tên đăng nhập hoặc mật khẩu trong quá trình đăng nhập.
     */
    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ResponseEntity<?> handleBadCredentialsException(BadCredentialsException ex) {
        Map<String, Object> body = Map.of("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED.value()).body(body);
    }

}
