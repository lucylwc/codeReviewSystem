package com.example.codereview.model;

/**
 * 错误响应模型类
 * 
 * 用于封装错误信息，包括错误消息和HTTP状态码。
 * 通常在发生异常时返回给客户端。
 */
public class ErrorResponse {
    /**
     * 错误消息
     */
    private String message;
    
    /**
     * HTTP状态码
     */
    private int status;

    /**
     * 获取错误消息
     * 
     * @return 错误消息
     */
    public String getMessage() {
        return message;
    }

    /**
     * 设置错误消息
     * 
     * @param message 错误消息
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * 获取HTTP状态码
     * 
     * @return HTTP状态码
     */
    public int getStatus() {
        return status;
    }

    /**
     * 设置HTTP状态码
     * 
     * @param status HTTP状态码
     */
    public void setStatus(int status) {
        this.status = status;
    }
}