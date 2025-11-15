package com.example.codereview.client;

import com.example.codereview.dto.CodeReviewSubmission;
import com.example.codereview.model.CodeChange;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 代码审查客户端应用
 * 
 * 在本地运行以分析Git仓库并将变更发送到远程服务器进行审查。
 * 这个客户端可以直接从命令行运行，用于提交本地代码变更以供AI审查。
 */
public class CodeReviewClient {
    
    private static final Logger logger = LoggerFactory.getLogger(CodeReviewClient.class);
    
    /**
     * HTTP客户端，用于向服务端发送请求
     */
    private final HttpClient httpClient;
    
    /**
     * JSON对象映射器，用于序列化和反序列化JSON数据
     */
    private final ObjectMapper objectMapper;
    
    /**
     * 服务端URL
     */
    private final String serverUrl;
    
    /**
     * 构造函数
     * 
     * @param serverUrl 服务端URL
     */
    public CodeReviewClient(String serverUrl) {
        this.serverUrl = serverUrl != null ? serverUrl : "http://localhost:8080";
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * 客户端主方法
     * 
     * 从命令行接收参数并启动代码审查流程。
     * 
     * @param args 命令行参数：服务端URL、仓库路径、基础分支、目标分支
     */
    public static void main(String[] args) {
        if (args.length < 3) {
            System.out.println("Usage: java CodeReviewClient <repository-path> <base-branch> <target-branch> [server-url]");
            System.out.println("Example: java CodeReviewClient ./my-project master feature/new-feature http://localhost:8080");
            System.exit(1);
        }
        
        String repositoryPath = args[0];
        String baseBranch = args[1];
        String targetBranch = args[2];
        String serverUrl = args.length > 3 ? args[3] : "http://localhost:8080";
        
        CodeReviewClient client = new CodeReviewClient(serverUrl);
        
        try {
            client.analyzeAndSubmit(repositoryPath, baseBranch, targetBranch);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            logger.error("Error in code review client", e);
            e.printStackTrace();
        }
    }
    
    /**
     * 分析本地Git仓库并将变更提交到远程服务器
     * 
     * @param repositoryPath 仓库路径
     * @param baseBranch 基础分支
     * @param targetBranch 目标分支
     * @throws Exception 当分析或提交过程中发生错误时抛出异常
     */
    public void analyzeAndSubmit(String repositoryPath, String baseBranch, String targetBranch) throws Exception {
        logger.info("Starting code analysis for repository: {} from {} to {}", repositoryPath, baseBranch, targetBranch);
        
        if (repositoryPath == null || repositoryPath.trim().isEmpty()) {
            throw new IllegalArgumentException("Repository path cannot be null or empty");
        }
        if (baseBranch == null || baseBranch.trim().isEmpty()) {
            throw new IllegalArgumentException("Base branch cannot be null or empty");
        }
        if (targetBranch == null || targetBranch.trim().isEmpty()) {
            throw new IllegalArgumentException("Target branch cannot be null or empty");
        }
        
        // 1. 获取代码变更
        List<CodeChange> changes = getCodeChanges(repositoryPath, baseBranch, targetBranch);
        logger.info("Found {} code changes", changes.size());
        
        // 2. 构建项目上下文
        String projectContext = buildProjectContext(repositoryPath, changes);
        
        // 3. 创建提交DTO
        CodeReviewSubmission submission = new CodeReviewSubmission();
        submission.setProjectId("local-project"); // 在实际使用中，这可能从仓库中派生
        submission.setProjectName(new File(repositoryPath).getName());
        submission.setChanges(changes);
        submission.setProjectContext(projectContext);
        
        // 4. 提交到服务器
        submitToServer(submission);
    }
    
    /**
     * 使用本地Git命令获取两个分支之间的代码变更
     * 
     * @param repositoryPath 仓库路径
     * @param baseBranch 基础分支
     * @param targetBranch 目标分支
     * @return 代码变更列表
     * @throws IOException 当执行Git命令或读取文件时发生IO错误
     * @throws InterruptedException 当Git命令执行被中断时抛出异常
     */
    private List<CodeChange> getCodeChanges(String repositoryPath, String baseBranch, String targetBranch) 
            throws IOException, InterruptedException {
        List<CodeChange> changes = new ArrayList<>();
        
        // 参数验证
        if (repositoryPath == null || repositoryPath.trim().isEmpty()) {
            throw new IllegalArgumentException("Repository path cannot be null or empty");
        }
        if (baseBranch == null || baseBranch.trim().isEmpty()) {
            throw new IllegalArgumentException("Base branch cannot be null or empty");
        }
        if (targetBranch == null || targetBranch.trim().isEmpty()) {
            throw new IllegalArgumentException("Target branch cannot be null or empty");
        }
        
        logger.info("Getting code changes from {} to {} in repository: {}", baseBranch, targetBranch, repositoryPath);
        
        // 切换到仓库目录
        ProcessBuilder pb = new ProcessBuilder();
        pb.directory(new File(repositoryPath));
        
        // 运行git diff命令获取变更文件列表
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
                    case 'A': // 新增
                        codeChange.setChangeType(CodeChange.ChangeType.ADDED);
                        codeChange.setNewContent(readFileContent(repositoryPath, filePath));
                        break;
                    case 'M': // 修改
                        codeChange.setChangeType(CodeChange.ChangeType.MODIFIED);
                        // 为简单起见，我们将旧内容和新内容都设置为当前内容
                        // 在更复杂的实现中，我们可以从基础分支获取旧内容
                        codeChange.setOldContent(getFileContentFromBranch(repositoryPath, filePath, baseBranch));
                        codeChange.setNewContent(readFileContent(repositoryPath, filePath));
                        break;
                    case 'D': // 删除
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
     * 从仓库读取文件内容
     * 
     * @param repositoryPath 仓库路径
     * @param filePath 文件路径
     * @return 文件内容
     */
    private String readFileContent(String repositoryPath, String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return "";
        }
        
        try {
            File file = new File(repositoryPath, filePath);
            if (file.exists() && file.isFile()) {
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
            logger.warn("Error reading file: {} - {}", filePath, e.getMessage());
        }
        return "";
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
        if (repositoryPath == null || repositoryPath.trim().isEmpty()) {
            return "";
        }
        if (filePath == null || filePath.trim().isEmpty()) {
            return "";
        }
        if (branch == null || branch.trim().isEmpty()) {
            return "";
        }
        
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
        } catch (IOException e) {
            logger.warn("Error reading file content from branch: {}", e.getMessage());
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
     * 构建项目上下文信息
     * 
     * @param repositoryPath 仓库路径
     * @param changes 代码变更列表
     * @return 项目上下文信息
     */
    private String buildProjectContext(String repositoryPath, List<CodeChange> changes) {
        StringBuilder context = new StringBuilder();
        context.append("Project: ").append(new File(repositoryPath).getName()).append("\n");
        context.append("Analyzed from local repository: ").append(repositoryPath).append("\n");
        
        // 尝试读取项目配置文件以获取更多信息
        File repoDir = new File(repositoryPath);
        if (repoDir.exists() && repoDir.isDirectory()) {
            // 检查是否存在pom.xml（Maven项目）
            File pomFile = new File(repoDir, "pom.xml");
            if (pomFile.exists()) {
                context.append("Build Tool: Maven\n");
                // 尝试提取项目名称和版本
                extractMavenProjectInfo(pomFile, context);
            }
            
            // 检查是否存在package.json（Node.js项目）
            File packageJson = new File(repoDir, "package.json");
            if (packageJson.exists()) {
                context.append("Build Tool: Node.js\n");
                // 尝试提取项目名称和版本
                extractNodeProjectInfo(packageJson, context);
            }
            
            // 检查是否存在build.gradle（Gradle项目）
            File gradleFile = new File(repoDir, "build.gradle");
            if (gradleFile.exists()) {
                context.append("Build Tool: Gradle\n");
            }
            
            // 检查是否存在application.properties
            File appProperties = new File(repoDir, "src/main/resources/application.properties");
            if (appProperties.exists()) {
                context.append("Framework: Spring Boot\n");
            }
        }
        
        // 添加与变更文件相关的上下文信息
        appendRelatedCodeContext(context, repositoryPath, changes);
        
        return context.toString();
    }
    
    /**
     * 添加与变更文件相关的代码上下文信息
     * 
     * @param context 上下文字符串构建器
     * @param repositoryPath 仓库路径
     * @param changes 代码变更列表
     */
    private void appendRelatedCodeContext(StringBuilder context, String repositoryPath, List<CodeChange> changes) {
        context.append("\n=== Code Context Analysis ===\n");
        
        // 分析每个变更文件
        for (CodeChange change : changes) {
            context.append("\n--- File: ").append(change.getFilePath()).append(" ---\n");
            
            // 如果是Java文件，分析其中的类、方法等
            if (change.getFilePath().endsWith(".java")) {
                analyzeJavaFileContext(context, repositoryPath, change);
            }
            // 可以添加对其他语言文件的分析
            else if (change.getFilePath().endsWith(".js") || change.getFilePath().endsWith(".ts")) {
                analyzeScriptFileContext(context, repositoryPath, change);
            }
        }
    }
    
    /**
     * 分析Java文件的上下文信息
     * 
     * @param context 上下文字符串构建器
     * @param repositoryPath 仓库路径
     * @param change 代码变更
     */
    private void analyzeJavaFileContext(StringBuilder context, String repositoryPath, CodeChange change) {
        String content = change.getNewContent() != null ? change.getNewContent() : change.getOldContent();
        if (content == null || content.isEmpty()) {
            return;
        }
        
        // 提取类名
        Pattern classPattern = Pattern.compile("class\\s+(\\w+)");
        Matcher classMatcher = classPattern.matcher(content);
        if (classMatcher.find()) {
            String className = classMatcher.group(1);
            context.append("Class: ").append(className).append("\n");
            
            // 查找相关的方法定义
            extractMethodDefinitions(context, content);
            
            // 查找相关的字段定义
            extractFieldDefinitions(context, content);
            
            // 如果有仓库路径，查找项目中对该类的引用
            if (repositoryPath != null) {
                findClassReferences(context, repositoryPath, className);
            }
        }
    }
    
    /**
     * 分析脚本文件（JavaScript/TypeScript）的上下文信息
     * 
     * @param context 上下文字符串构建器
     * @param repositoryPath 仓库路径
     * @param change 代码变更
     */
    private void analyzeScriptFileContext(StringBuilder context, String repositoryPath, CodeChange change) {
        String content = change.getNewContent() != null ? change.getNewContent() : change.getOldContent();
        if (content == null || content.isEmpty()) {
            return;
        }
        
        // 提取函数定义
        extractFunctionDefinitions(context, content);
        
        // 提取类定义
        extractScriptClassDefinitions(context, content);
    }
    
    /**
     * 提取方法定义
     * 
     * @param context 上下文字符串构建器
     * @param content 文件内容
     */
    private void extractMethodDefinitions(StringBuilder context, String content) {
        // 匹配方法定义（简化版）
        Pattern methodPattern = Pattern.compile("(public|private|protected)?\\s*(static)?\\s*\\w+\\s+(\\w+)\\s*\\([^)]*\\)\\s*\\{");
        Matcher methodMatcher = methodPattern.matcher(content);
        
        List<String> methods = new ArrayList<>();
        while (methodMatcher.find()) {
            String methodName = methodMatcher.group(3);
            if (!methods.contains(methodName)) {
                methods.add(methodName);
            }
        }
        
        if (!methods.isEmpty()) {
            context.append("Methods: ").append(String.join(", ", methods)).append("\n");
        }
    }
    
    /**
     * 提取字段定义
     * 
     * @param context 上下文字符串构建器
     * @param content 文件内容
     */
    private void extractFieldDefinitions(StringBuilder context, String content) {
        // 匹配字段定义（简化版）
        Pattern fieldPattern = Pattern.compile("(private|protected|public)\\s+(static\\s+)?([\\w<>\\[\\]]+)\\s+(\\w+);");
        Matcher fieldMatcher = fieldPattern.matcher(content);
        
        List<String> fields = new ArrayList<>();
        while (fieldMatcher.find()) {
            String fieldName = fieldMatcher.group(4);
            fields.add(fieldName);
        }
        
        if (!fields.isEmpty()) {
            context.append("Fields: ").append(String.join(", ", fields)).append("\n");
        }
    }
    
    /**
     * 提取函数定义（JavaScript/TypeScript）
     * 
     * @param context 上下文字符串构建器
     * @param content 文件内容
     */
    private void extractFunctionDefinitions(StringBuilder context, String content) {
        // 匹配函数定义
        Pattern functionPattern = Pattern.compile("function\\s+(\\w+)\\s*\\(|(\\w+)\\s*=\\s*function\\s*\\(|const\\s+(\\w+)\\s*=\\s*\\([^)]*\\)\\s*=>");
        Matcher functionMatcher = functionPattern.matcher(content);
        
        List<String> functions = new ArrayList<>();
        while (functionMatcher.find()) {
            String functionName = functionMatcher.group(1) != null ? functionMatcher.group(1) : 
                                (functionMatcher.group(2) != null ? functionMatcher.group(2) : functionMatcher.group(3));
            if (functionName != null && !functions.contains(functionName)) {
                functions.add(functionName);
            }
        }
        
        if (!functions.isEmpty()) {
            context.append("Functions: ").append(String.join(", ", functions)).append("\n");
        }
    }
    
    /**
     * 提取脚本类定义（JavaScript/TypeScript）
     * 
     * @param context 上下文字符串构建器
     * @param content 文件内容
     */
    private void extractScriptClassDefinitions(StringBuilder context, String content) {
        // 匹配类定义
        Pattern classPattern = Pattern.compile("class\\s+(\\w+)");
        Matcher classMatcher = classPattern.matcher(content);
        
        List<String> classes = new ArrayList<>();
        while (classMatcher.find()) {
            String className = classMatcher.group(1);
            if (!classes.contains(className)) {
                classes.add(className);
            }
        }
        
        if (!classes.isEmpty()) {
            context.append("Classes: ").append(String.join(", ", classes)).append("\n");
        }
    }
    
    /**
     * 查找项目中对类的引用
     * 
     * @param context 上下文字符串构建器
     * @param repositoryPath 仓库路径
     * @param className 类名
     */
    private void findClassReferences(StringBuilder context, String repositoryPath, String className) {
        try {
            File repoDir = new File(repositoryPath);
            if (!repoDir.exists() || !repoDir.isDirectory()) {
                return;
            }
            
            // 在项目中搜索对该类的引用
            List<String> references = searchForClassReferences(repoDir, className);
            if (!references.isEmpty()) {
                context.append("References in project:\n");
                for (String ref : references) {
                    context.append("  - ").append(ref).append("\n");
                }
            }
        } catch (Exception e) {
            logger.debug("Failed to search for class references: " + className, e);
        }
    }
    
    /**
     * 在项目中搜索对类的引用
     * 
     * @param repoDir 仓库目录
     * @param className 类名
     * @return 引用列表
     */
    private List<String> searchForClassReferences(File repoDir, String className) {
        List<String> references = new ArrayList<>();
        try {
            // 使用递归方式遍历目录
            searchDirectoryForClassReferences(repoDir, className, references, repoDir);
        } catch (Exception e) {
            logger.debug("Failed to search directory for class references", e);
        }
        return references;
    }
    
    /**
     * 递归搜索目录中的类引用
     * 
     * @param dir 当前目录
     * @param className 类名
     * @param references 引用列表
     * @param rootDir 根目录
     */
    private void searchDirectoryForClassReferences(File dir, String className, List<String> references, File rootDir) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        
        for (File file : files) {
            if (file.isDirectory()) {
                // 跳过一些常见的不需要搜索的目录
                String dirName = file.getName();
                if (!dirName.equals("target") && !dirName.equals("node_modules") && 
                    !dirName.equals(".git") && !dirName.equals("build")) {
                    searchDirectoryForClassReferences(file, className, references, rootDir);
                }
            } else if (file.getName().endsWith(".java")) {
                try {
                    String content = readFileContent(rootDir.getAbsolutePath(), file.getAbsolutePath().substring(rootDir.getAbsolutePath().length() + 1));
                    if (content.contains(className)) {
                        // 简单检查是否是真正的引用而不是定义
                        if (!content.matches(".*class\\s+" + className + ".*")) {
                            String relativePath = file.getAbsolutePath().substring(rootDir.getAbsolutePath().length() + 1);
                            references.add(relativePath);
                        }
                    }
                } catch (Exception e) {
                    logger.debug("Failed to read file: " + file.getAbsolutePath(), e);
                }
            }
        }
    }
    
    /**
     * 提取Maven项目信息
     * 
     * @param pomFile pom.xml文件
     * @param context 上下文字符串构建器
     */
    private void extractMavenProjectInfo(File pomFile, StringBuilder context) {
        try {
            String content = readFileContent(pomFile.getParent(), pomFile.getName());
            
            // 简单提取项目名称和版本
            int nameStart = content.indexOf("<name>");
            int nameEnd = content.indexOf("</name>");
            if (nameStart != -1 && nameEnd != -1) {
                String projectName = content.substring(nameStart + 6, nameEnd).trim();
                context.append("Project Name: ").append(projectName).append("\n");
            }
            
            int versionStart = content.indexOf("<version>");
            int versionEnd = content.indexOf("</version>");
            if (versionStart != -1 && versionEnd != -1) {
                String version = content.substring(versionStart + 9, versionEnd).trim();
                context.append("Project Version: ").append(version).append("\n");
            }
        } catch (Exception e) {
            logger.debug("Failed to read pom.xml file", e);
        }
    }
    
    /**
     * 提取Node.js项目信息
     * 
     * @param packageJson package.json文件
     * @param context 上下文字符串构建器
     */
    private void extractNodeProjectInfo(File packageJson, StringBuilder context) {
        try {
            String content = readFileContent(packageJson.getParent(), packageJson.getName());
            
            // 简单提取项目名称和版本
            int nameStart = content.indexOf("\"name\"");
            if (nameStart != -1) {
                int colonPos = content.indexOf(":", nameStart);
                int quoteStart = content.indexOf("\"", colonPos);
                int quoteEnd = content.indexOf("\"", quoteStart + 1);
                if (quoteStart != -1 && quoteEnd != -1) {
                    String projectName = content.substring(quoteStart + 1, quoteEnd);
                    context.append("Project Name: ").append(projectName).append("\n");
                }
            }
            
            int versionStart = content.indexOf("\"version\"");
            if (versionStart != -1) {
                int colonPos = content.indexOf(":", versionStart);
                int quoteStart = content.indexOf("\"", colonPos);
                int quoteEnd = content.indexOf("\"", quoteStart + 1);
                if (quoteStart != -1 && quoteEnd != -1) {
                    String version = content.substring(quoteStart + 1, quoteEnd);
                    context.append("Project Version: ").append(version).append("\n");
                }
            }
        } catch (Exception e) {
            logger.debug("Failed to read package.json file", e);
        }
    }
    
    /**
     * 将代码变更提交到远程服务器进行审查
     * 
     * @param submission 代码审查提交对象
     * @throws Exception 当提交过程中发生错误时抛出异常
     */
    private void submitToServer(CodeReviewSubmission submission) throws Exception {
        logger.info("Submitting code review to server: {}", serverUrl);
        
        String jsonBody = objectMapper.writeValueAsString(submission);
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(serverUrl + "/api/review/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        
        HttpResponse<String> response = httpClient.send(request, 
                HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            logger.info("Successfully submitted code for review");
            System.out.println("Successfully submitted code for review: " + response.body());
        } else {
            String errorMsg = "Failed to submit code for review. Status: " + response.statusCode() 
                    + ", Response: " + response.body();
            logger.error(errorMsg);
            System.err.println(errorMsg);
            throw new RuntimeException(errorMsg);
        }
    }
}