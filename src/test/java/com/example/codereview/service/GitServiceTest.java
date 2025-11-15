package com.example.codereview.service;

import com.example.codereview.model.CodeChange;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * GitService的单元测试类
 */
class GitServiceTest {

    private final GitService gitService = new GitService();

    @TempDir
    Path tempDir;

    @Test
    void testGetCodeChangesWithNullRepositoryPath() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            gitService.getCodeChanges(null, "main", "feature");
        });
        
        assertEquals("Repository path cannot be null or empty", exception.getMessage());
    }

    @Test
    void testGetCodeChangesWithEmptyRepositoryPath() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            gitService.getCodeChanges("", "main", "feature");
        });
        
        assertEquals("Repository path cannot be null or empty", exception.getMessage());
    }

    @Test
    void testGetCodeChangesWithNullBaseBranch() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            gitService.getCodeChanges("/test/path", null, "feature");
        });
        
        assertEquals("Base branch cannot be null or empty", exception.getMessage());
    }

    @Test
    void testGetCodeChangesWithNullTargetBranch() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            gitService.getCodeChanges("/test/path", "main", null);
        });
        
        assertEquals("Target branch cannot be null or empty", exception.getMessage());
    }

    @Test
    void testGetCodeChangesWithNonExistentRepository() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            gitService.getCodeChanges("/non/existent/path", "main", "feature");
        });
        
        assertTrue(exception.getMessage().contains("Repository path does not exist or is not a directory"));
    }
}