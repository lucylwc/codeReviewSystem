package com.example.codereview.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CodeReviewResult的单元测试类
 */
class CodeReviewResultTest {

    @Test
    void testDefaultConstructor() {
        CodeReviewResult result = new CodeReviewResult();
        
        assertNotNull(result.getIssues());
        assertEquals(0, result.getIssues().size());
        assertEquals("", result.getSummary());
    }

    @Test
    void testConstructorWithParameters() {
        List<CodeReviewResult.Issue> issues = new ArrayList<>();
        CodeReviewResult.Issue issue = new CodeReviewResult.Issue();
        issue.setType("BUG");
        issue.setSeverity("HIGH");
        issue.setFilePath("src/main/java/Test.java");
        issue.setLineNumber(10);
        issue.setDescription("Test issue");
        issue.setSuggestion("Fix the issue");
        issues.add(issue);
        
        String summary = "Test summary";
        
        CodeReviewResult result = new CodeReviewResult(issues, summary);
        
        assertEquals(1, result.getIssues().size());
        assertEquals(summary, result.getSummary());
        assertEquals("BUG", result.getIssues().get(0).getType());
        assertEquals("HIGH", result.getIssues().get(0).getSeverity());
    }

    @Test
    void testSettersAndGetters() {
        CodeReviewResult result = new CodeReviewResult();
        
        List<CodeReviewResult.Issue> issues = new ArrayList<>();
        result.setIssues(issues);
        assertEquals(issues, result.getIssues());
        
        String summary = "Test summary";
        result.setSummary(summary);
        assertEquals(summary, result.getSummary());
    }

    @Test
    void testIssueDefaultConstructor() {
        CodeReviewResult.Issue issue = new CodeReviewResult.Issue();
        
        assertEquals("", issue.getType());
        assertEquals("", issue.getSeverity());
        assertEquals("", issue.getFilePath());
        assertEquals(0, issue.getLineNumber());
        assertEquals("", issue.getDescription());
        assertEquals("", issue.getSuggestion());
    }

    @Test
    void testIssueConstructorWithParameters() {
        CodeReviewResult.Issue issue = new CodeReviewResult.Issue(
            "BUG", "HIGH", "src/main/java/Test.java", 10, "Test issue", "Fix the issue"
        );
        
        assertEquals("BUG", issue.getType());
        assertEquals("HIGH", issue.getSeverity());
        assertEquals("src/main/java/Test.java", issue.getFilePath());
        assertEquals(10, issue.getLineNumber());
        assertEquals("Test issue", issue.getDescription());
        assertEquals("Fix the issue", issue.getSuggestion());
    }

    @Test
    void testIssueSettersAndGetters() {
        CodeReviewResult.Issue issue = new CodeReviewResult.Issue();
        
        issue.setType("BUG");
        assertEquals("BUG", issue.getType());
        
        issue.setSeverity("HIGH");
        assertEquals("HIGH", issue.getSeverity());
        
        issue.setFilePath("src/main/java/Test.java");
        assertEquals("src/main/java/Test.java", issue.getFilePath());
        
        issue.setLineNumber(10);
        assertEquals(10, issue.getLineNumber());
        
        issue.setDescription("Test issue");
        assertEquals("Test issue", issue.getDescription());
        
        issue.setSuggestion("Fix the issue");
        assertEquals("Fix the issue", issue.getSuggestion());
    }

    @Test
    void testToString() {
        CodeReviewResult result = new CodeReviewResult();
        assertNotNull(result.toString());
        
        CodeReviewResult.Issue issue = new CodeReviewResult.Issue();
        assertNotNull(issue.toString());
    }
}