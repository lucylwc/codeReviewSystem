package com.example.codereview.dto;

import com.example.codereview.model.CodeChange;

import java.util.List;

/**
 * 代码审查提交数据传输对象
 * 
 * 用于在客户端和服务端之间传输代码审查相关的数据。
 * 包含项目信息和代码变更内容。
 */
public class CodeReviewSubmission {
    /**
     * 项目唯一标识符
     */
    private String projectId;
    
    /**
     * 项目名称
     */
    private String projectName;
    
    /**
     * 代码变更列表
     */
    private List<CodeChange> changes;
    
    /**
     * 项目上下文信息
     */
    private String projectContext;

    /**
     * 获取项目ID
     * 
     * @return 项目ID
     */
    public String getProjectId() {
        return projectId;
    }

    /**
     * 设置项目ID
     * 
     * @param projectId 项目ID
     */
    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    /**
     * 获取项目名称
     * 
     * @return 项目名称
     */
    public String getProjectName() {
        return projectName;
    }

    /**
     * 设置项目名称
     * 
     * @param projectName 项目名称
     */
    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    /**
     * 获取代码变更列表
     * 
     * @return 代码变更列表
     */
    public List<CodeChange> getChanges() {
        return changes;
    }

    /**
     * 设置代码变更列表
     * 
     * @param changes 代码变更列表
     */
    public void setChanges(List<CodeChange> changes) {
        this.changes = changes;
    }

    /**
     * 获取项目上下文信息
     * 
     * @return 项目上下文信息
     */
    public String getProjectContext() {
        return projectContext;
    }

    /**
     * 设置项目上下文信息
     * 
     * @param projectContext 项目上下文信息
     */
    public void setProjectContext(String projectContext) {
        this.projectContext = projectContext;
    }
}