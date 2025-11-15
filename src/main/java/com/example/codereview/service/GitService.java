package com.example.codereview.service;

import com.example.codereview.model.CodeChange;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Git服务类
 * 
 * 负责与本地Git仓库进行交互，获取两个分支之间的代码变更信息。
 * 使用命令行方式来操作Git仓库。
 */
@Service
public class GitService {
    
    private static final Logger logger = LoggerFactory.getLogger(GitService.class);

    /**
     * 获取两个分支之间的代码变更
     * 
     * 通过比较基础分支和目标分支，获取所有变更的文件及其内容。
     * 
     * @param repositoryPath 仓库路径
     * @param baseBranch 基础分支（旧版本）
     * @param targetBranch 目标分支（新版本）
     * @return 代码变更列表
     * @throws IOException 当执行Git命令或读取文件时发生IO错误
     * @throws InterruptedException 当Git命令执行被中断时抛出异常
     * @throws IllegalArgumentException 当参数无效时抛出
     */
    public List<CodeChange> getCodeChanges(String repositoryPath, String baseBranch, String targetBranch) throws IOException, InterruptedException {
        logger.info("Getting code changes from {} to {} in repository: {}", baseBranch, targetBranch, repositoryPath);
        
        // 参数验证
        validateParameters(repositoryPath, baseBranch, targetBranch);
        
        List<CodeChange> changes = new ArrayList<>();
        
        // 检查仓库路径是否存在
        File repoDir = new File(repositoryPath);
        if (!repoDir.exists() || !repoDir.isDirectory()) {
            logger.error("Repository path does not exist or is not a directory: {}", repositoryPath);
            throw new IllegalArgumentException("Repository path does not exist or is not a directory: " + repositoryPath);
        }
        
        // 检查是否为Git仓库
        File gitDir = new File(repoDir, ".git");
        if (!gitDir.exists() || !gitDir.isDirectory()) {
            logger.error("Repository path is not a Git repository: {}", repositoryPath);
            throw new IllegalArgumentException("Repository path is not a Git repository: " + repositoryPath);
        }
        
        // 执行git diff命令获取变更文件列表
        ProcessBuilder pb = new ProcessBuilder();
        pb.directory(repoDir);
        pb.command("git", "diff", "--name-status", baseBranch, targetBranch);
        
        Process process = pb.start();
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        String line;
        
        // 解析git diff输出
        while ((line = reader.readLine()) != null) {
            String[] parts = line.split("\t");
            if (parts.length >= 2) {
                String changeType = parts[0];
                String filePath = parts[1];
                
                CodeChange codeChange = new CodeChange();
                codeChange.setFilePath(filePath);
                
                switch (changeType.charAt(0)) {
                    case 'A': // Added
                        codeChange.setChangeType(CodeChange.ChangeType.ADDED);
                        codeChange.setNewContent(readFileContent(repositoryPath, filePath));
                        break;
                    case 'M': // Modified
                        codeChange.setChangeType(CodeChange.ChangeType.MODIFIED);
                        codeChange.setOldContent(getFileContentFromBranch(repositoryPath, filePath, baseBranch));
                        codeChange.setNewContent(readFileContent(repositoryPath, filePath));
                        break;
                    case 'D': // Deleted
                        codeChange.setChangeType(CodeChange.ChangeType.DELETED);
                        codeChange.setOldContent(getFileContentFromBranch(repositoryPath, filePath, baseBranch));
                        break;
                    default:
                        logger.warn("Unsupported change type: {}", changeType);
                        continue;
                }
                
                changes.add(codeChange);
            }
        }
        
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            String errorMsg = "Git command failed with exit code: " + exitCode;
            logger.error(errorMsg);
            throw new RuntimeException(errorMsg);
        }
        
        logger.info("Successfully retrieved {} code changes", changes.size());
        return changes;
    }
    
    /**
     * 从特定分支获取文件内容
     * 
     * @param repositoryPath 仓库路径
     * @param filePath 文件路径
     * @param branch 分支名称
     * @return 文件内容
     * @throws IOException 当执行Git命令时发生IO错误
     * @throws InterruptedException 当Git命令执行被中断时抛出异常
     */
    private String getFileContentFromBranch(String repositoryPath, String filePath, String branch) 
            throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder();
        pb.directory(new File(repositoryPath));
        pb.command("git", "show", branch + ":" + filePath);
        
        Process process = pb.start();
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            // 文件在此分支中可能不存在
            logger.debug("File {} does not exist in branch {}", filePath, branch);
            return "";
        }
        
        return content.toString();
    }
    
    /**
     * 验证输入参数
     * 
     * @param repositoryPath 仓库路径
     * @param baseBranch 基础分支
     * @param targetBranch 目标分支
     * @throws IllegalArgumentException 当参数无效时抛出
     */
    private void validateParameters(String repositoryPath, String baseBranch, String targetBranch) {
        if (repositoryPath == null || repositoryPath.trim().isEmpty()) {
            throw new IllegalArgumentException("Repository path cannot be null or empty");
        }
        if (baseBranch == null || baseBranch.trim().isEmpty()) {
            throw new IllegalArgumentException("Base branch cannot be null or empty");
        }
        if (targetBranch == null || targetBranch.trim().isEmpty()) {
            throw new IllegalArgumentException("Target branch cannot be null or empty");
        }
    }
    
    /**
     * 读取文件内容
     * 
     * 从指定路径读取文件内容并返回。
     * 
     * @param repositoryPath 仓库路径
     * @param filePath 文件路径
     * @return 文件内容
     */
    protected String readFileContent(String repositoryPath, String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return "";
        }
        
        try {
            File file = new File(repositoryPath, filePath);
            if (file.exists() && file.isFile()) {
                // 使用适当的缓冲读取文件内容
                StringBuilder content = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        content.append(line).append("\n");
                    }
                }
                return content.toString();
            } else {
                logger.debug("File does not exist or is not a file: {}", file.getAbsolutePath());
            }
        } catch (IOException e) {
            // 记录错误但不中断整个操作
            logger.warn("Error reading file: {} - {}", filePath, e.getMessage());
        }
        return "";
    }
}