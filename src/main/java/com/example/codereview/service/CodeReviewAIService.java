package com.example.codereview.service;

import com.example.codereview.model.CodeReviewResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

@Service
public class CodeReviewAIService {
    
    private static final Logger logger = LoggerFactory.getLogger(CodeReviewAIService.class);

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public CodeReviewAIService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Reviews code changes using AI and returns potential issues
     * In a real implementation, this would connect to a remote AI service
     */
    public CodeReviewResult reviewCode(String projectInfo, String codeChanges) {
        // 模拟AI代码审查结果
        CodeReviewResult result = new CodeReviewResult();
        result.setSummary("Code review completed with 3 suggestions");
        
        List<CodeReviewResult.Issue> issues = new ArrayList<>();
        
        // 检查代码变更中是否包含潜在问题的简单示例
        if (codeChanges.contains("System.out.println")) {
            CodeReviewResult.Issue issue = new CodeReviewResult.Issue();
            issue.setType("BUG");
            issue.setSeverity("MEDIUM");
            issue.setFilePath("Unknown");
            issue.setLineNumber(0);
            issue.setDescription("Use of System.out.println detected. Consider using a logging framework instead.");
            issue.setSuggestion("Replace System.out.println with a proper logging framework like SLF4J.");
            issues.add(issue);
        }
        
        if (codeChanges.contains("TODO")) {
            CodeReviewResult.Issue issue = new CodeReviewResult.Issue();
            issue.setType("IMPROVEMENT");
            issue.setSeverity("LOW");
            issue.setFilePath("Unknown");
            issue.setLineNumber(0);
            issue.setDescription("TODO comment found in code.");
            issue.setSuggestion("Address the TODO comment or create a proper task for it.");
            issues.add(issue);
        }
        
        if (codeChanges.contains("catch") && codeChanges.contains("Exception") && codeChanges.contains("printStackTrace")) {
            CodeReviewResult.Issue issue = new CodeReviewResult.Issue();
            issue.setType("BUG");
            issue.setSeverity("HIGH");
            issue.setFilePath("Unknown");
            issue.setLineNumber(0);
            issue.setDescription("Use of printStackTrace detected.");
            issue.setSuggestion("Replace printStackTrace with proper logging or exception handling.");
            issues.add(issue);
        }
        
        result.setIssues(issues);
        return result;
    }
    
    /**
     * 实际连接到远程AI服务的方法
     * 当与实际AI服务集成时使用此方法
     */
    private CodeReviewResult callRemoteAIService(String projectInfo, String codeChanges) throws Exception {
        // Prepare request payload
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("project_info", projectInfo);
        requestBody.put("code_changes", codeChanges);
        
        String jsonBody = objectMapper.writeValueAsString(requestBody);
        
        // Build HTTP request to AI service
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://your-ai-service.com/api/code-review")) // Replace with actual AI service URL
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        
        // Send request and get response
        HttpResponse<String> response = httpClient.send(request, 
                HttpResponse.BodyHandlers.ofString());
        
        // Parse response
        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), CodeReviewResult.class);
        } else {
            throw new RuntimeException("AI service error: " + response.statusCode());
        }
    }
}