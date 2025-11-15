package com.example.codereview.exception;

import com.example.codereview.model.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * 全局异常处理器
 * 
 * 处理应用程序中未被捕获的异常，并将其转换为统一的错误响应格式。
 * 提供对特定异常类型和通用异常的处理。
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理代码审查异常
     * 
     * 当抛出CodeReviewException时调用此方法，返回400状态码和错误信息。
     * 
     * @param ex 代码审查异常
     * @return 错误响应实体
     */
    @ExceptionHandler(CodeReviewException.class)
    public ResponseEntity<ErrorResponse> handleCodeReviewException(CodeReviewException ex) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setMessage(ex.getMessage());
        errorResponse.setStatus(HttpStatus.BAD_REQUEST.value());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * 处理通用异常
     * 
     * 当抛出未被特定处理方法捕获的异常时调用此方法，
     * 返回500状态码和错误信息。
     * 
     * @param ex 通用异常
     * @return 错误响应实体
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setMessage("An unexpected error occurred: " + ex.getMessage());
        errorResponse.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}