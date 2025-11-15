package com.example.codereview.model;

import java.util.List;

/**
 * 代码变更模型类
 * 
 * 表示单个文件的代码变更信息，包括文件路径、变更类型和变更内容。
 */
public class CodeChange {
    /**
     * 文件路径
     */
    private String filePath;
    
    /**
     * 变更前的内容
     */
    private String oldContent;
    
    /**
     * 变更后的内容
     */
    private String newContent;
    
    /**
     * 变更类型
     */
    private ChangeType changeType;

    /**
     * 变更类型枚举
     * 
     * 定义了三种变更类型：新增、修改和删除。
     */
    public enum ChangeType {
        /**
         * 新增文件
         */
        ADDED,
        
        /**
         * 修改文件
         */
        MODIFIED,
        
        /**
         * 删除文件
         */
        DELETED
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
        this.filePath = filePath;
    }

    /**
     * 获取变更前的内容
     * 
     * @return 变更前的内容
     */
    public String getOldContent() {
        return oldContent;
    }

    /**
     * 设置变更前的内容
     * 
     * @param oldContent 变更前的内容
     */
    public void setOldContent(String oldContent) {
        this.oldContent = oldContent;
    }

    /**
     * 获取变更后的内容
     * 
     * @return 变更后的内容
     */
    public String getNewContent() {
        return newContent;
    }

    /**
     * 设置变更后的内容
     * 
     * @param newContent 变更后的内容
     */
    public void setNewContent(String newContent) {
        this.newContent = newContent;
    }

    /**
     * 获取变更类型
     * 
     * @return 变更类型
     */
    public ChangeType getChangeType() {
        return changeType;
    }

    /**
     * 设置变更类型
     * 
     * @param changeType 变更类型
     */
    public void setChangeType(ChangeType changeType) {
        this.changeType = changeType;
    }
    
    /**
     * 无参构造函数
     */
    public CodeChange() {}
    
    /**
     * 带参构造函数
     * 
     * @param filePath 文件路径
     * @param oldContent 变更前的内容
     * @param newContent 变更后的内容
     * @param changeType 变更类型
     */
    public CodeChange(String filePath, String oldContent, String newContent, ChangeType changeType) {
        this.filePath = filePath;
        this.oldContent = oldContent;
        this.newContent = newContent;
        this.changeType = changeType;
    }
}