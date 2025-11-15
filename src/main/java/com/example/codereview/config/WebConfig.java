package com.example.codereview.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类
 * 
 * 用于配置Web相关的设置，如CORS（跨域资源共享）等。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * 配置CORS（跨域资源共享）规则
     * 
     * 允许所有来源、所有HTTP方法和所有请求头访问/api/**路径下的API接口。
     * 在生产环境中，应该根据实际需求限制允许的来源以提高安全性。
     * 
     * @param registry CORS注册器
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("*");
    }
}