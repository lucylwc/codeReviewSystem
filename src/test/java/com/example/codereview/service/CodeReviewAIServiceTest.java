package com.example.codereview.service;

import com.example.codereview.model.CodeReviewResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CodeReviewAIService的单元测试类
 */
class CodeReviewAIServiceTest {

    private CodeReviewAIService aiService;

    @BeforeEach
    void setUp() {
        aiService = new CodeReviewAIService();
    }

    @Test
    void testReviewCode() {
        // 准备测试数据
        String projectInfo = "Test Project";
        String codeChanges = "public class Test {}";

        // 执行测试
        CodeReviewResult result = aiService.reviewCode(projectInfo, codeChanges);

        // 验证结果
        assertNotNull(result);
    }

    @Test
    void testReviewCodeWithNullProjectInfo() {
        String codeChanges = "public class Test {}";
        
        // 执行测试
        CodeReviewResult result = aiService.reviewCode(null, codeChanges);
        
        // 验证结果
        assertNotNull(result);
    }

    @Test
    void testReviewCodeWithNullCodeChanges() {
        String projectInfo = "Test Project";
        
        // 执行测试
        CodeReviewResult result = aiService.reviewCode(projectInfo, null);
        
        // 验证结果
        assertNotNull(result);
    }
}