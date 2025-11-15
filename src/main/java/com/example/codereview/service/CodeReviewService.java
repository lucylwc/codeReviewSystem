package com.example.codereview.service;

import com.example.codereview.dto.CodeReviewSubmission;
import com.example.codereview.model.CodeChange;
import com.example.codereview.model.CodeReviewRequest;
import com.example.codereview.model.CodeReviewResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 代码审查服务类
 * 提供本地Git仓库和远程代码提交的代码审查功能
 */
@Service
public class CodeReviewService {
    
    private static final Logger logger = LoggerFactory.getLogger(CodeReviewService.class);
    
    @Autowired
    private GitService gitService;

    @Autowired
    private CodeReviewAIService aiService;
    
    @Value("${app.code-review.exclude-patterns:*.css,*.scss,*.sass,*.less,*.png,*.jpg,*.jpeg,*.gif,*.svg,*.ico,*.bmp,*.webp,*.woff,*.woff2,*.ttf,*.eot,*.min.js,*.min.css,*.md,*.markdown,*.txt,*.pdf,package-lock.json,yarn.lock,*.map}")
    private String excludePatterns;
    
    @Value("${app.code-review.exclude-directories:/node_modules/,/bower_components/,/dist/,/build/,/target/,/.git/,/coverage/,/.idea/,/.vscode/,/test/,/tests/,/vendor/}")
    private String excludeDirectories;

    /**
     * 对本地Git仓库的分支进行代码审查
     * 
     * @param request 包含仓库路径和分支信息的请求对象
     * @return 代码审查结果
     * @throws IllegalArgumentException 当请求参数无效时抛出
     * @throws RuntimeException 当代码审查过程中发生错误时抛出
     */
    public CodeReviewResult performCodeReview(CodeReviewRequest request) {
        logger.info("Starting code review for repository: {} from {} to {}", 
            request.getRepositoryPath(), request.getBaseBranch(), request.getTargetBranch());
        
        try {
            validateRequest(request);
            
            // 1. 获取两个分支之间的代码变更
            List<CodeChange> changes = gitService.getCodeChanges(
                    request.getRepositoryPath(),
                    request.getBaseBranch(),
                    request.getTargetBranch());

            // 2. 过滤掉不必要的文件（如CSS、图片、单元测试等）
            List<CodeChange> filteredChanges = filterUnnecessaryFiles(changes);
            logger.info("Filtered out {} unnecessary files, {} files to review", 
                changes.size() - filteredChanges.size(), filteredChanges.size());

            // 3. 构建项目上下文信息
            String projectContext = buildProjectContext(request.getRepositoryPath(), filteredChanges);

            // 4. 格式化代码变更为AI审查格式
            String formattedChanges = formatCodeChanges(filteredChanges);

            // 5. 执行AI代码审查
            CodeReviewResult result = aiService.reviewCode(projectContext, formattedChanges);
            logger.info("Code review completed successfully");
            return result;
        } catch (Exception e) {
            logger.error("Failed to perform code review", e);
            throw new RuntimeException("Failed to perform code review: " + e.getMessage(), e);
        }
    }

    /**
     * 对远程提交的代码进行审查
     * 
     * @param submission 包含代码变更的提交对象
     * @return 代码审查结果
     * @throws IllegalArgumentException 当提交参数无效时抛出
     * @throws RuntimeException 当代码审查过程中发生错误时抛出
     */
    public CodeReviewResult performRemoteCodeReview(CodeReviewSubmission submission) {
        logger.info("Starting remote code review for project: {}", submission.getProjectName());
        
        try {
            validateSubmission(submission);
            
            // 1. 获取提交的代码变更
            List<CodeChange> changes = submission.getChanges();

            // 2. 过滤掉不必要的文件（如CSS、图片、单元测试等）
            List<CodeChange> filteredChanges = filterUnnecessaryFiles(changes);
            logger.info("Filtered out {} unnecessary files, {} files to review", 
                changes.size() - filteredChanges.size(), filteredChanges.size());

            // 3. 获取项目上下文信息
            String projectContext = buildProjectContextFromSubmission(submission, filteredChanges);

            // 4. 格式化代码变更为AI审查格式
            String formattedChanges = formatCodeChanges(filteredChanges);

            // 5. 执行AI代码审查
            CodeReviewResult result = aiService.reviewCode(projectContext, formattedChanges);
            logger.info("Remote code review completed successfully");
            return result;
        } catch (Exception e) {
            logger.error("Failed to perform remote code review", e);
            throw new RuntimeException("Failed to perform remote code review: " + e.getMessage(), e);
        }
    }

    /**
     * 验证代码审查请求参数
     * 
     * @param request 代码审查请求
     * @throws IllegalArgumentException 当参数无效时抛出
     */
    private void validateRequest(CodeReviewRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        if (request.getRepositoryPath() == null || request.getRepositoryPath().trim().isEmpty()) {
            throw new IllegalArgumentException("Repository path cannot be null or empty");
        }
        if (request.getBaseBranch() == null || request.getBaseBranch().trim().isEmpty()) {
            throw new IllegalArgumentException("Base branch cannot be null or empty");
        }
        if (request.getTargetBranch() == null || request.getTargetBranch().trim().isEmpty()) {
            throw new IllegalArgumentException("Target branch cannot be null or empty");
        }
    }
    
    /**
     * 验证代码审查提交参数
     * 
     * @param submission 代码审查提交
     * @throws IllegalArgumentException 当参数无效时抛出
     */
    private void validateSubmission(CodeReviewSubmission submission) {
        if (submission == null) {
            throw new IllegalArgumentException("Submission cannot be null");
        }
        if (submission.getProjectName() == null || submission.getProjectName().trim().isEmpty()) {
            throw new IllegalArgumentException("Project name cannot be null or empty");
        }
        if (submission.getChanges() == null) {
            throw new IllegalArgumentException("Changes cannot be null");
        }
    }

    /**
     * 过滤掉不需要审查的文件
     * 如CSS样式表、图片、字体文件等
     * 
     * @param changes 需要过滤的代码变更列表
     * @return 过滤后的代码变更列表
     */
    protected List<CodeChange> filterUnnecessaryFiles(List<CodeChange> changes) {
        List<CodeChange> filteredChanges = new ArrayList<>();
        // 遍历所有代码变更
        for (CodeChange change : changes) {
            // 如果不是不需要审查的文件，则加入到结果列表中
            if (!isUnnecessaryFile(change.getFilePath())) {
                filteredChanges.add(change);
            }
        }
        return filteredChanges;
    }

    /**
     * 判断文件是否为不需要审查的文件类型
     * 包括样式表、图片、字体、文档等文件
     * 
     * @param filePath 文件路径
     * @return 如果是不需要审查的文件返回true，否则返回false
     */
    protected boolean isUnnecessaryFile(String filePath) {
        // 空或null路径直接返回true（过滤掉）
        if (filePath == null || filePath.trim().isEmpty()) {
            return true;
        }
        
        // 解析配置的排除模式
        String[] unnecessaryExtensions = excludePatterns.split(",");
        String[] unnecessaryDirectories = excludeDirectories.split(",");

        // 定义需要排除的文件模式
        String[] unnecessaryPatterns = {
            "test/", "tests/",                           // 测试目录
            ".spec.", ".test.",                          // 测试文件
            "mock", "stub"                               // 模拟文件
        };

        // 转换为小写便于比较
        String lowerFilePath = filePath.toLowerCase();

        // 检查文件扩展名
        for (String extension : unnecessaryExtensions) {
            if (lowerFilePath.endsWith(extension.trim().toLowerCase())) {
                return true;
            }
        }

        // 检查目录模式
        for (String directory : unnecessaryDirectories) {
            if (lowerFilePath.contains(directory.trim().toLowerCase())) {
                return true;
            }
        }

        // 检查文件模式
        for (String pattern : unnecessaryPatterns) {
            if (lowerFilePath.contains(pattern.toLowerCase())) {
                return true;
            }
        }

        return false;
    }

    /**
     * 构建项目上下文信息
     * 
     * @param repositoryPath 仓库路径
     * @param changes 代码变更列表
     * @return 项目上下文字符串
     */
    private String buildProjectContext(String repositoryPath, List<CodeChange> changes) {
        StringBuilder context = new StringBuilder();
        context.append("Project Analysis Context:\n");
        
        // 添加仓库路径
        context.append("- Repository Path: ").append(repositoryPath).append("\n");
        
        // 尝试读取项目配置文件以获取更多信息
        File repoDir = new File(repositoryPath);
        if (repoDir.exists() && repoDir.isDirectory()) {
            // 检查是否存在pom.xml（Maven项目）
            File pomFile = new File(repoDir, "pom.xml");
            if (pomFile.exists()) {
                context.append("- Build Tool: Maven\n");
                // 尝试提取项目名称和版本
                extractMavenProjectInfo(pomFile, context);
            }
            
            // 检查是否存在package.json（Node.js项目）
            File packageJson = new File(repoDir, "package.json");
            if (packageJson.exists()) {
                context.append("- Build Tool: Node.js\n");
                // 尝试提取项目名称和版本
                extractNodeProjectInfo(packageJson, context);
            }
            
            // 检查是否存在build.gradle（Gradle项目）
            File gradleFile = new File(repoDir, "build.gradle");
            if (gradleFile.exists()) {
                context.append("- Build Tool: Gradle\n");
            }
        }
        
        // 添加与变更文件相关的上下文信息
        appendRelatedCodeContext(context, repositoryPath, changes);
        
        return context.toString();
    }
    
    /**
     * 从提交中构建项目上下文信息
     * 
     * @param submission 代码审查提交
     * @param changes 代码变更列表
     * @return 项目上下文字符串
     */
    private String buildProjectContextFromSubmission(CodeReviewSubmission submission, List<CodeChange> changes) {
        StringBuilder context = new StringBuilder();
        context.append("Project Analysis Context:\n");
        
        // 添加项目基本信息
        context.append("- Project ID: ").append(submission.getProjectId()).append("\n");
        context.append("- Project Name: ").append(submission.getProjectName()).append("\n");
        
        // 添加提交中提供的项目上下文
        if (submission.getProjectContext() != null && !submission.getProjectContext().isEmpty()) {
            context.append(submission.getProjectContext());
        }
        
        // 添加与变更文件相关的上下文信息
        appendRelatedCodeContext(context, null, changes);
        
        return context.toString();
    }
    
    /**
     * 添加与变更文件相关的代码上下文信息
     * 
     * @param context 上下文字符串构建器
     * @param repositoryPath 仓库路径（可能为null）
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
            // 使用Files.walk遍历目录
            Files.walk(repoDir.toPath())
                .filter(path -> path.toString().endsWith(".java"))
                .filter(path -> !path.toString().contains("/target/"))
                .filter(path -> !path.toString().contains("/node_modules/"))
                .forEach(path -> {
                    try {
                        String content = Files.readString(path);
                        if (content.contains(className)) {
                            // 简单检查是否是真正的引用而不是定义
                            if (!content.matches(".*class\\s+" + className + ".*")) {
                                references.add(repoDir.toPath().relativize(path).toString());
                            }
                        }
                    } catch (IOException e) {
                        logger.debug("Failed to read file: " + path, e);
                    }
                });
        } catch (IOException e) {
            logger.debug("Failed to walk repository directory", e);
        }
        return references;
    }
    
    /**
     * 提取Maven项目信息
     * 
     * @param pomFile pom.xml文件
     * @param context 上下文字符串构建器
     */
    private void extractMavenProjectInfo(File pomFile, StringBuilder context) {
        try {
            String content = Files.readString(pomFile.toPath());
            
            // 简单提取项目名称和版本
            int nameStart = content.indexOf("<name>");
            int nameEnd = content.indexOf("</name>");
            if (nameStart != -1 && nameEnd != -1) {
                String projectName = content.substring(nameStart + 6, nameEnd).trim();
                context.append("- Project Name: ").append(projectName).append("\n");
            }
            
            int versionStart = content.indexOf("<version>");
            int versionEnd = content.indexOf("</version>");
            if (versionStart != -1 && versionEnd != -1) {
                String version = content.substring(versionStart + 9, versionEnd).trim();
                context.append("- Project Version: ").append(version).append("\n");
            }
        } catch (IOException e) {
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
            String content = Files.readString(packageJson.toPath());
            
            // 简单提取项目名称和版本
            int nameStart = content.indexOf("\"name\"");
            if (nameStart != -1) {
                int colonPos = content.indexOf(":", nameStart);
                int quoteStart = content.indexOf("\"", colonPos);
                int quoteEnd = content.indexOf("\"", quoteStart + 1);
                if (quoteStart != -1 && quoteEnd != -1) {
                    String projectName = content.substring(quoteStart + 1, quoteEnd);
                    context.append("- Project Name: ").append(projectName).append("\n");
                }
            }
            
            int versionStart = content.indexOf("\"version\"");
            if (versionStart != -1) {
                int colonPos = content.indexOf(":", versionStart);
                int quoteStart = content.indexOf("\"", colonPos);
                int quoteEnd = content.indexOf("\"", quoteStart + 1);
                if (quoteStart != -1 && quoteEnd != -1) {
                    String version = content.substring(quoteStart + 1, quoteEnd);
                    context.append("- Project Version: ").append(version).append("\n");
                }
            }
        } catch (IOException e) {
            logger.debug("Failed to read package.json file", e);
        }
    }

    /**
     * 格式化代码变更以便AI审查
     * 
     * @param changes 代码变更列表
     * @return 格式化后的字符串
     */
    private String formatCodeChanges(List<CodeChange> changes) {
        StringBuilder sb = new StringBuilder();
        sb.append("Code Changes Summary:\n");
        sb.append("Total Files Changed: ").append(changes.size()).append("\n\n");
        
        // 遍历所有代码变更并格式化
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