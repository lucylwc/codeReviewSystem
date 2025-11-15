package com.example.codereview.model;

import java.util.List;

/**
 * 代码审查请求模型类
 * 
 * 用于封装本地代码审查所需的请求参数，
 * 包括仓库路径和需要比较的两个分支。
 */
public class CodeReviewRequest {
    /**
     * 仓库路径
     */
    private String repositoryPath;
    
    /**
     * 基础分支（旧版本）
     */
    private String baseBranch;
    
    /**
     * 目标分支（新版本）
     */
    private String targetBranch;

    /**
     * 获取仓库路径
     * 
     * @return 仓库路径
     */
    public String getRepositoryPath() {
        return repositoryPath;
    }

    /**
     * 设置仓库路径
     * 
     * @param repositoryPath 仓库路径
     */
    public void setRepositoryPath(String repositoryPath) {
        this.repositoryPath = repositoryPath;
    }

    /**
     * 获取基础分支
     * 
     * @return 基础分支名称
     */
    public String getBaseBranch() {
        return baseBranch;
    }

    /**
     * 设置基础分支
     * 
     * @param baseBranch 基础分支名称
     */
    public void setBaseBranch(String baseBranch) {
        this.baseBranch = baseBranch;
    }

    /**
     * 获取目标分支
     * 
     * @return 目标分支名称
     */
    public String getTargetBranch() {
        return targetBranch;
    }

    /**
     * 设置目标分支
     * 
     * @param targetBranch 目标分支名称
     */
    public void setTargetBranch(String targetBranch) {
        this.targetBranch = targetBranch;
    }
}