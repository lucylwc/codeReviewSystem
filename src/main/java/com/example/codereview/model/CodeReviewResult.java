package com.example.codereview.model;

import java.util.List;
import java.util.ArrayList;
import java.io.Serializable;

/**
 * 代码审查结果模型类
 * 
 * 封装代码审查的结果，包括发现的问题列表和总体摘要。
 */
public class CodeReviewResult implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /**
     * 发现的问题列表
     */
    private List<Issue> issues = new ArrayList<>();
    
    /**
     * 审查结果摘要
     */
    private String summary = "";

    /**
     * 问题类
     * 
     * 表示代码审查中发现的单个问题，包括问题类型、严重程度、位置和建议等信息。
     */
    public static class Issue implements Serializable {
        private static final long serialVersionUID = 1L;
        
        /**
         * 问题类型（如BUG、性能问题、安全问题等）
         */
        private String type = "";
        
        /**
         * 问题严重程度（低、中、高、严重）
         */
        private String severity = "";
        
        /**
         * 文件路径
         */
        private String filePath = "";
        
        /**
         * 行号
         */
        private int lineNumber = 0;
        
        /**
         * 问题描述
         */
        private String description = "";
        
        /**
         * 改进建议
         */
        private String suggestion = "";

        /**
         * 无参构造函数
         */
        public Issue() {}

        /**
         * 带参构造函数
         * 
         * @param type 问题类型
         * @param severity 问题严重程度
         * @param filePath 文件路径
         * @param lineNumber 行号
         * @param description 问题描述
         * @param suggestion 改进建议
         */
        public Issue(String type, String severity, String filePath, int lineNumber, String description, String suggestion) {
            this.type = type != null ? type : "";
            this.severity = severity != null ? severity : "";
            this.filePath = filePath != null ? filePath : "";
            this.lineNumber = lineNumber;
            this.description = description != null ? description : "";
            this.suggestion = suggestion != null ? suggestion : "";
        }

        /**
         * 获取问题类型
         * 
         * @return 问题类型
         */
        public String getType() {
            return type;
        }

        /**
         * 设置问题类型
         * 
         * @param type 问题类型
         */
        public void setType(String type) {
            this.type = type != null ? type : "";
        }

        /**
         * 获取问题严重程度
         * 
         * @return 问题严重程度
         */
        public String getSeverity() {
            return severity;
        }

        /**
         * 设置问题严重程度
         * 
         * @param severity 问题严重程度
         */
        public void setSeverity(String severity) {
            this.severity = severity != null ? severity : "";
        }

        /**
         * 获取文件路径
         * 
         * @return 文件路径
         */
        public String getFilePath() {
            return filePath;
        }

        /**
         * 设置文件路径
         * 
         * @param filePath 文件路径
         */
        public void setFilePath(String filePath) {
            this.filePath = filePath != null ? filePath : "";
        }

        /**
         * 获取行号
         * 
         * @return 行号
         */
        public int getLineNumber() {
            return lineNumber;
        }

        /**
         * 设置行号
         * 
         * @param lineNumber 行号
         */
        public void setLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
        }

        /**
         * 获取问题描述
         * 
         * @return 问题描述
         */
        public String getDescription() {
            return description;
        }

        /**
         * 设置问题描述
         * 
         * @param description 问题描述
         */
        public void setDescription(String description) {
            this.description = description != null ? description : "";
        }

        /**
         * 获取改进建议
         * 
         * @return 改进建议
         */
        public String getSuggestion() {
            return suggestion;
        }

        /**
         * 设置改进建议
         * 
         * @param suggestion 改进建议
         */
        public void setSuggestion(String suggestion) {
            this.suggestion = suggestion != null ? suggestion : "";
        }

        @Override
        public String toString() {
            return "Issue{" +
                    "type='" + type + '\'' +
                    ", severity='" + severity + '\'' +
                    ", filePath='" + filePath + '\'' +
                    ", lineNumber=" + lineNumber +
                    ", description='" + description + '\'' +
                    ", suggestion='" + suggestion + '\'' +
                    '}';
        }
    }

    /**
     * 无参构造函数
     */
    public CodeReviewResult() {}

    /**
     * 带参构造函数
     * 
     * @param issues 问题列表
     * @param summary 审查结果摘要
     */
    public CodeReviewResult(List<Issue> issues, String summary) {
        this.issues = issues != null ? issues : new ArrayList<>();
        this.summary = summary != null ? summary : "";
    }

    /**
     * 获取问题列表
     * 
     * @return 问题列表
     */
    public List<Issue> getIssues() {
        return issues;
    }

    /**
     * 设置问题列表
     * 
     * @param issues 问题列表
     */
    public void setIssues(List<Issue> issues) {
        this.issues = issues != null ? issues : new ArrayList<>();
    }

    /**
     * 获取审查结果摘要
     * 
     * @return 审查结果摘要
     */
    public String getSummary() {
        return summary;
    }

    /**
     * 设置审查结果摘要
     * 
     * @param summary 审查结果摘要
     */
    public void setSummary(String summary) {
        this.summary = summary != null ? summary : "";
    }
    
    @Override
    public String toString() {
        return "CodeReviewResult{" +
                "issues=" + issues +
                ", summary='" + summary + '\'' +
                '}';
    }
}