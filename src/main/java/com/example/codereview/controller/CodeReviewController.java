package com.example.codereview.controller;

import com.example.codereview.dto.CodeReviewSubmission;
import com.example.codereview.model.CodeReviewRequest;
import com.example.codereview.model.CodeReviewResult;
import com.example.codereview.service.CodeReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;

/**
 * 代码审查控制器
 * 
 * 提供处理代码审查请求的REST API接口。
 * 包括本地代码审查和远程代码提交审查两种方式。
 */
@RestController
@RequestMapping("/api/review")
@CrossOrigin(origins = "*")
public class CodeReviewController {
    
    private static final Logger logger = LoggerFactory.getLogger(CodeReviewController.class);
    
    // 存储审查结果的内存存储（在实际生产环境中应使用数据库）
    private static final Map<String, CodeReviewResult> reviewResults = new ConcurrentHashMap<>();

    @Autowired
    private CodeReviewService codeReviewService;

    /**
     * 对本地Git仓库进行代码审查
     * 
     * 接收包含仓库路径和分支信息的请求，调用服务层执行代码审查，
     * 并返回审查结果。
     * 
     * @param request 包含仓库路径和分支信息的代码审查请求
     * @return 代码审查结果的响应实体
     */
    @PostMapping
    public ResponseEntity<CodeReviewResult> reviewCode(@RequestBody CodeReviewRequest request) {
        logger.info("Received code review request for repository: {}", request.getRepositoryPath());
        
        try {
            CodeReviewResult result = codeReviewService.performCodeReview(request);
            
            // 生成唯一ID并存储结果
            String resultId = UUID.randomUUID().toString();
            reviewResults.put(resultId, result);
            logger.info("Code review completed successfully with result ID: {}", resultId);
            
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid request parameters: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error during code review", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 接收客户端提交的代码变更进行审查
     * 
     * 客户端通过此端点提交代码变更内容，服务端处理后返回审查结果。
     * 
     * @param submission 包含代码变更的提交对象
     * @return 处理结果的响应实体
     */
    @PostMapping("/submit")
    public ResponseEntity<String> submitCodeReview(@RequestBody CodeReviewSubmission submission) {
        logger.info("Received code review submission for project: {}", submission.getProjectName());
        
        try {
            // 处理提交的代码变更
            CodeReviewResult result = codeReviewService.performRemoteCodeReview(submission);
            
            // 生成唯一ID并存储结果
            String resultId = UUID.randomUUID().toString();
            reviewResults.put(resultId, result);
            
            logger.info("Code review submission processed successfully with result ID: {}", resultId);
            return ResponseEntity.ok("Review submitted successfully. Result ID: " + resultId);
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid submission parameters: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Invalid submission parameters: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Error processing review submission", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Failed to process review: " + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取审查结果
     * 
     * 通过指定的ID查询之前提交的代码审查结果。
     * 
     * @param id 审查结果的唯一标识符
     * @return 审查结果的响应实体
     */
    @GetMapping("/result/{id}")
    public ResponseEntity<CodeReviewResult> getReviewResult(@PathVariable String id) {
        logger.info("Retrieving review result for ID: {}", id);
        
        // 从内存存储中检索审查结果
        CodeReviewResult result = reviewResults.get(id);
        if (result == null) {
            logger.warn("Review result not found for ID: {}", id);
            return ResponseEntity.notFound().build();
        }
        
        logger.info("Review result retrieved successfully");
        return ResponseEntity.ok(result);
    }
}