package com.example.codereview.service;

import com.example.codereview.dto.CodeReviewSubmission;
import com.example.codereview.model.CodeChange;
import com.example.codereview.model.CodeReviewRequest;
import com.example.codereview.model.CodeReviewResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * CodeReviewService的单元测试类
 */
class CodeReviewServiceTest {

    @Mock
    private GitService gitService;

    @Mock
    private CodeReviewAIService aiService;

    @InjectMocks
    private CodeReviewService codeReviewService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testPerformCodeReviewWithValidRequest() throws Exception {
        // 准备测试数据
        CodeReviewRequest request = new CodeReviewRequest();
        request.setRepositoryPath("/test/repo");
        request.setBaseBranch("main");
        request.setTargetBranch("feature");

        List<CodeChange> changes = new ArrayList<>();
        CodeChange change = new CodeChange();
        change.setFilePath("src/main/java/Test.java");
        change.setChangeType(CodeChange.ChangeType.MODIFIED);
        change.setOldContent("public class Test {}");
        change.setNewContent("public class Test { public void method() {} }");
        changes.add(change);

        when(gitService.getCodeChanges(anyString(), anyString(), anyString())).thenReturn(changes);

        CodeReviewResult mockResult = new CodeReviewResult();
        when(aiService.reviewCode(anyString(), anyString())).thenReturn(mockResult);

        // 执行测试
        CodeReviewResult result = codeReviewService.performCodeReview(request);

        // 验证结果
        assertNotNull(result);
    }

    @Test
    void testPerformCodeReviewWithNullRequest() {
        assertThrows(RuntimeException.class, () -> {
            codeReviewService.performCodeReview(null);
        });
    }

    @Test
    void testPerformRemoteCodeReviewWithValidSubmission() {
        // 准备测试数据
        CodeReviewSubmission submission = new CodeReviewSubmission();
        submission.setProjectName("Test Project");

        List<CodeChange> changes = new ArrayList<>();
        CodeChange change = new CodeChange();
        change.setFilePath("src/main/java/Test.java");
        change.setChangeType(CodeChange.ChangeType.MODIFIED);
        change.setOldContent("public class Test {}");
        change.setNewContent("public class Test { public void method() {} }");
        changes.add(change);
        submission.setChanges(changes);

        CodeReviewResult mockResult = new CodeReviewResult();
        when(aiService.reviewCode(anyString(), anyString())).thenReturn(mockResult);

        // 执行测试
        CodeReviewResult result = codeReviewService.performRemoteCodeReview(submission);

        // 验证结果
        assertNotNull(result);
    }

    @Test
    void testPerformRemoteCodeReviewWithNullSubmission() {
        assertThrows(RuntimeException.class, () -> {
            codeReviewService.performRemoteCodeReview(null);
        });
    }

    @Test
    void testFilterUnnecessaryFiles() {
        List<CodeChange> changes = new ArrayList<>();
        
        // 添加需要过滤的文件
        CodeChange cssChange = new CodeChange();
        cssChange.setFilePath("styles/style.css");
        cssChange.setChangeType(CodeChange.ChangeType.MODIFIED);
        changes.add(cssChange);
        
        // 添加需要保留的文件
        CodeChange javaChange = new CodeChange();
        javaChange.setFilePath("src/main/java/Test.java");
        javaChange.setChangeType(CodeChange.ChangeType.MODIFIED);
        changes.add(javaChange);
        
        // 执行测试
        List<CodeChange> filteredChanges = codeReviewService.filterUnnecessaryFiles(changes);
        
        // 验证结果
        assertEquals(1, filteredChanges.size());
        assertEquals("src/main/java/Test.java", filteredChanges.get(0).getFilePath());
    }
}