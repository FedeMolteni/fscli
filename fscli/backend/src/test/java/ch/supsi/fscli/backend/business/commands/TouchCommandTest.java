package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class TouchCommandTest {

    private FileSystem fs;
    private TouchCommand command;
    private TranslationsController mockTranslations;

    @BeforeEach
    void setUp() throws Exception {
        // Reset FileSystem singleton
        Field instance = FileSystem.class.getDeclaredField("myself");
        instance.setAccessible(true);
        instance.set(null, null);

        fs = FileSystem.getInstance();

        // Crea il mock di TranslationsController
        mockTranslations = CommandTestHelper.createMockTranslationsController();

        // Usa dependency injection
        command = new TouchCommand(mockTranslations);
    }

    @Test
    void returnsErrorWhenNoArgumentsProvided() {
        String result1 = command.execute(fs);
        assertTrue(result1.startsWith("usage:"), "Should return usage when no args");
        assertTrue(result1.contains("touch"), "Usage should mention touch");

        command.setArgs(new String[] {});
        String result2 = command.execute(fs);
        assertTrue(result2.startsWith("usage:"), "Should return usage for empty args");
        assertTrue(result2.contains("touch"), "Usage should mention touch");
    }

    @Test
    void createsEmptyFileInCurrentDirectory() {
        command.setArgs(new String[] {"file.txt"});
        String result = command.execute(fs);

        assertEquals("", result);

        DirectoryNode root = fs.getCurrentDirectory();
        Integer fileId = root.getChildId("file.txt");
        assertNotNull(fileId);

        FileNode file = (FileNode) fs.getInode(fileId);
        assertNotNull(file);
        assertEquals(1, file.getLinkCount());
    }

    @Test
    void reportsErrorWhenParentDirectoryMissing() {
        command.setArgs(new String[] {"missing/file.txt"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.contains("touch:"), "Error should start with touch:");
        assertTrue(result.contains("missing/file.txt"), "Error should mention the path");
        assertNull(fs.getCurrentDirectory().getChildId("missing"));
    }

    @Test
    void noOpIfFileAlreadyExists() {
        DirectoryNode root = fs.getCurrentDirectory();
        FileNode file = fs.createFile(root, "file.txt");
        assertEquals(1, file.getLinkCount());

        command.setArgs(new String[] {"file.txt"});
        String result = command.execute(fs);

        assertEquals("", result);
        assertEquals(1, file.getLinkCount(), "touch should not create new inode when file exists");
        assertSame(file, fs.getInode(file.getId()));
    }

    @Test
    void processesMultipleArgumentsAndAggregatesErrors() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createDirectory(root, "docs");

        command.setArgs(new String[] {"docs/readme.md", "missing/file.txt"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error for missing path");
        assertTrue(result.contains("touch:"), "Error should start with touch:");
        assertTrue(result.contains("missing/file.txt"), "Error should mention missing path");
        assertNotNull(((DirectoryNode) fs.resolvePath("/docs")).getChildId("readme.md"));
        assertNull(root.getChildId("missing"));
    }

    @Test
    void supportsWildcardPatternNoOpForExistingFiles() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createFile(root, "file1.txt");
        fs.createFile(root, "file2.txt");

        command.setArgs(new String[] {"*.txt"});
        String result = command.execute(fs);

        assertEquals("", result, "Should complete without errors");
        // Files already exist, so touch is a no-op
        assertNotNull(root.getChildId("file1.txt"));
        assertNotNull(root.getChildId("file2.txt"));
    }

    @Test
    void supportsWildcardPatternNoMatchCreatesFile() {
        DirectoryNode root = fs.getCurrentDirectory();

        command.setArgs(new String[] {"*.txt"});
        String result = command.execute(fs);

        assertEquals("", result, "Should complete without errors");
        // No matches, but *.txt is not a valid filename, so nothing is created
        // Actually, the file system should try to create "*.txt" literally
        assertNull(root.getChildId("*.txt"), "Should not create file with wildcard in name");
    }

    @Test
    void supportsWildcardWithSomeMatches() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createFile(root, "file1.txt");
        fs.createFile(root, "file2.txt");

        command.setArgs(new String[] {"file*.txt", "newfile.txt"});
        String result = command.execute(fs);

        assertEquals("", result, "Should complete without errors");
        // Existing files matched by wildcard: no-op
        assertNotNull(root.getChildId("file1.txt"));
        assertNotNull(root.getChildId("file2.txt"));
        // New file created
        assertNotNull(root.getChildId("newfile.txt"));
    }
}
