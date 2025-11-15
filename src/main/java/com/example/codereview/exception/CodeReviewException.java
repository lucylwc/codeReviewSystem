package com.example.codereview.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * 代码审查自定义异常类
 * 
 * 用于表示代码审查过程中发生的业务异常。
 * 当抛出此异常时，HTTP响应状态码将被设置为400（BAD_REQUEST）。
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class CodeReviewException extends RuntimeException {
    
    /**
     * 构造一个带有指定详细消息的代码审查异常
     * 
     * @param message 详细消息
     */
    public CodeReviewException(String message) {
        super(message);
    }
    
    /**
     * 构造一个带有指定详细消息和原因的代码审查异常
     * 
     * @param message 详细消息
     * @param cause 原因异常
     */
    public CodeReviewException(String message, Throwable cause) {
        super(message, cause);
    }
}