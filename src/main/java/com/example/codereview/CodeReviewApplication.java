package com.example.codereview;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 代码审查应用的主启动类
 * 
 * 这是基于Spring Boot的代码审查服务的入口点。
 * 应用启动后将提供REST API接口用于代码审查功能。
 * 
 * @author Your Name
 * @version 1.0
 */
@SpringBootApplication
public class CodeReviewApplication {

    /**
     * 应用程序的主入口方法
     * 
     * 启动Spring Boot应用程序，初始化所有配置和服务。
     * 
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(CodeReviewApplication.class, args);
    }

}