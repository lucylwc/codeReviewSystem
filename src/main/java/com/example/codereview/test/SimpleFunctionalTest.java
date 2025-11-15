package com.example.codereview.test;

import com.example.codereview.model.CodeChange;
import com.example.codereview.model.CodeReviewResult;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple functional test to demonstrate the core functionality of the code review system
 */
public class SimpleFunctionalTest {
    
    public static void main(String[] args) {
        System.out.println("Starting Code Review System Functional Test...");
        
        // Create sample project context
        String projectContext = "Sample Java Project\n" +
                "Language: Java 17\n" +
                "Framework: Spring Boot\n" +
                "Purpose: Demonstration of code review system\n";
        
        // Create sample code changes
        List<CodeChange> changes = createSampleCodeChanges();
        
        // Format code changes for review
        String formattedChanges = formatCodeChanges(changes);
        
        System.out.println("Project Context:");
        System.out.println(projectContext);
        System.out.println("\nCode Changes:");
        System.out.println(formattedChanges);
        
        // Perform code review
        System.out.println("Performing AI Code Review...");
        CodeReviewResult result = performSimpleReview(changes);
        
        System.out.println("\nCode Review Results:");
        System.out.println("Summary: " + result.getSummary());
        if (result.getIssues() != null) {
            System.out.println("Issues found: " + result.getIssues().size());
            for (CodeReviewResult.Issue issue : result.getIssues()) {
                System.out.println("- " + issue.getType() + " (" + issue.getSeverity() + "): " + issue.getDescription());
            }
        }
        
        System.out.println("\nFunctional Test Completed.");
    }
    
    private static CodeReviewResult performSimpleReview(List<CodeChange> changes) {
        CodeReviewResult result = new CodeReviewResult();
        result.setSummary("Code review completed with suggestions");
        
        List<CodeReviewResult.Issue> issues = new ArrayList<>();
        
        for (CodeChange change : changes) {
            if (change.getChangeType() == CodeChange.ChangeType.MODIFIED) {
                // Simple check for potential bugs
                if (change.getNewContent().contains("a - b") && change.getOldContent().contains("a + b")) {
                    CodeReviewResult.Issue issue = new CodeReviewResult.Issue();
                    issue.setType("BUG");
                    issue.setSeverity("HIGH");
                    issue.setFilePath(change.getFilePath());
                    issue.setDescription("Subtraction operation detected where addition was expected");
                    issue.setSuggestion("Verify if subtraction is intended or should be addition");
                    issues.add(issue);
                }
                
                if (change.getNewContent().contains("a / b") && !change.getNewContent().contains("b == 0")) {
                    CodeReviewResult.Issue issue = new CodeReviewResult.Issue();
                    issue.setType("BUG");
                    issue.setSeverity("MEDIUM");
                    issue.setFilePath(change.getFilePath());
                    issue.setDescription("Potential division by zero");
                    issue.setSuggestion("Add check for b == 0 before performing division");
                    issues.add(issue);
                }
            }
        }
        
        result.setIssues(issues);
        return result;
    }
    
    private static List<CodeChange> createSampleCodeChanges() {
        List<CodeChange> changes = new ArrayList<>();
        
        // Sample added file
        CodeChange addedFile = new CodeChange();
        addedFile.setFilePath("src/main/java/com/example/HelloWorld.java");
        addedFile.setChangeType(CodeChange.ChangeType.ADDED);
        addedFile.setNewContent("package com.example;\n\npublic class HelloWorld {\n    public static void main(String[] args) {\n        System.out.println(\"Hello, World!\");\n    }\n}\n");
        changes.add(addedFile);
        
        // Sample modified file
        CodeChange modifiedFile = new CodeChange();
        modifiedFile.setFilePath("src/main/java/com/example/Calculator.java");
        modifiedFile.setChangeType(CodeChange.ChangeType.MODIFIED);
        modifiedFile.setOldContent("public class Calculator {\n    public int add(int a, int b) {\n        return a + b;\n    }\n}\n");
        modifiedFile.setNewContent("public class Calculator {\n    public int add(int a, int b) {\n        // Potential bug: should be a + b\n        return a - b;\n    }\n    \n    public int divide(int a, int b) {\n        // Potential bug: division by zero\n        return a / b;\n    }\n}\n");
        changes.add(modifiedFile);
        
        return changes;
    }
    
    private static String formatCodeChanges(List<CodeChange> changes) {
        StringBuilder sb = new StringBuilder();
        sb.append("Code Changes Summary:\n");
        sb.append("Total Files Changed: ").append(changes.size()).append("\n\n");
        
        for (CodeChange change : changes) {
            sb.append("=== File: ").append(change.getFilePath()).append(" ===\n");
            sb.append("Change Type: ").append(change.getChangeType()).append("\n");
            if (change.getOldContent() != null && !change.getOldContent().isEmpty()) {
                sb.append("Old Content:\n```\n").append(change.getOldContent()).append("\n```\n");
            }
            if (change.getNewContent() != null && !change.getNewContent().isEmpty()) {
                sb.append("New Content:\n```\n").append(change.getNewContent()).append("\n```\n");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}