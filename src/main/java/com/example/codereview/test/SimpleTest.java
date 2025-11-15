package com.example.codereview.test;

import com.example.codereview.model.CodeChange;
import com.example.codereview.model.CodeReviewResult;

import java.util.ArrayList;
import java.util.List;

public class SimpleTest {
    public static void main(String[] args) {
        System.out.println("=== 代码评审系统功能测试 ===");
        
        // 模拟创建代码变更
        List<CodeChange> changes = createSampleChanges();
        
        System.out.println("1. 成功读取代码变更:");
        for (CodeChange change : changes) {
            System.out.println("   - 文件: " + change.getFilePath() + " (" + change.getChangeType() + ")");
        }
        
        // 模拟AI评审结果
        CodeReviewResult result = createSampleReviewResult();
        
        System.out.println("\n2. AI代码评审结果:");
        System.out.println("   摘要: " + result.getSummary());
        System.out.println("   发现问题数: " + result.getIssues().size());
        
        for (CodeReviewResult.Issue issue : result.getIssues()) {
            System.out.println("   - 类型: " + issue.getType() + 
                             ", 严重性: " + issue.getSeverity() + 
                             ", 文件: " + issue.getFilePath() + 
                             ", 行号: " + issue.getLineNumber());
            System.out.println("     描述: " + issue.getDescription());
            System.out.println("     建议: " + issue.getSuggestion());
        }
        
        System.out.println("\n=== 测试完成 ===");
        System.out.println("在实际部署环境中，客户端会读取本地Git仓库变更并通过HTTP发送到服务器，");
        System.out.println("服务器调用AI服务进行代码评审，并将结果存储供查询。");
    }
    
    private static List<CodeChange> createSampleChanges() {
        List<CodeChange> changes = new ArrayList<>();
        
        CodeChange change1 = new CodeChange();
        change1.setFilePath("src/main/java/com/example/UserService.java");
        change1.setChangeType(CodeChange.ChangeType.MODIFIED);
        change1.setOldContent("public class UserService {\n    public User getUser(int id) {\n        return null;\n    }\n}");
        change1.setNewContent("public class UserService {\n    public User getUser(int id) {\n        // TODO: 实现用户查询逻辑\n        return null;\n    }\n}");
        changes.add(change1);
        
        CodeChange change2 = new CodeChange();
        change2.setFilePath("src/main/java/com/example/SecurityUtil.java");
        change2.setChangeType(CodeChange.ChangeType.ADDED);
        change2.setNewContent("public class SecurityUtil {\n    public static String encrypt(String data) {\n        // 简单的加密实现\n        return data;\n    }\n}");
        changes.add(change2);
        
        return changes;
    }
    
    private static CodeReviewResult createSampleReviewResult() {
        CodeReviewResult result = new CodeReviewResult();
        result.setSummary("代码评审完成，发现3个潜在问题");
        
        List<CodeReviewResult.Issue> issues = new ArrayList<>();
        
        CodeReviewResult.Issue issue1 = new CodeReviewResult.Issue();
        issue1.setType("BUG");
        issue1.setSeverity("HIGH");
        issue1.setFilePath("src/main/java/com/example/UserService.java");
        issue1.setLineNumber(3);
        issue1.setDescription("getUser方法直接返回null，可能导致空指针异常");
        issue1.setSuggestion("添加适当的错误处理或返回默认用户对象");
        issues.add(issue1);
        
        CodeReviewResult.Issue issue2 = new CodeReviewResult.Issue();
        issue2.setType("SECURITY");
        issue2.setSeverity("CRITICAL");
        issue2.setFilePath("src/main/java/com/example/SecurityUtil.java");
        issue2.setLineNumber(3);
        issue2.setDescription("加密方法未实现，直接返回原始数据");
        issue2.setSuggestion("实现适当的加密算法，如AES或RSA");
        issues.add(issue2);
        
        CodeReviewResult.Issue issue3 = new CodeReviewResult.Issue();
        issue3.setType("PERFORMANCE");
        issue3.setSeverity("MEDIUM");
        issue3.setFilePath("src/main/java/com/example/UserService.java");
        issue3.setLineNumber(2);
        issue3.setDescription("缺少数据库连接池配置");
        issue3.setSuggestion("使用HikariCP或其他连接池来优化数据库访问");
        issues.add(issue3);
        
        result.setIssues(issues);
        return result;
    }
}