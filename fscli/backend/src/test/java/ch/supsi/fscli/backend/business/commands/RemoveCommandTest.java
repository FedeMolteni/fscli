package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class RemoveCommandTest {

    private FileSystem fs;
    private RemoveCommand command;
    private TranslationsController mockTranslations;

    @BeforeEach
    void setUp() throws Exception {
        // Reset FileSystem singleton
        Field instance = FileSystem.class.getDeclaredField("myself");
        instance.setAccessible(true);
        instance.set(null, null);

        fs = FileSystem.getInstance();

        mockTranslations = CommandTestHelper.createMockTranslationsController();
        command = new RemoveCommand(mockTranslations);
    }

    @Test
    void executeReturnsErrorWhenNoArgumentsProvided() {
        String result1 = command.execute(fs);
        assertTrue(result1.startsWith("usage:"), "Should return usage when no args");
        assertTrue(result1.contains("rm"), "Usage should mention rm");

        command.setArgs(new String[] {});
        String result2 = command.execute(fs);
        assertTrue(result2.startsWith("usage:"), "Should return usage for empty args");
        assertTrue(result2.contains("rm"), "Usage should mention rm");
    }

    @Test
    void executeRemovesFile() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createFile(root, "file.txt");

        command.setArgs(new String[] {"file.txt"});
        String result = command.execute(fs);

        assertEquals("", result);
        assertNull(root.getChildId("file.txt"));
    }

    @Test
    void executeFailsWhenFileDoesNotExist() {
        command.setArgs(new String[] {"missing.txt"});

        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.contains("rm:"), "Error should start with rm:");
        assertTrue(result.contains("missing.txt"), "Error should mention the path");
    }

    @Test
    void executeFailsWhenTargetIsADirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createDirectory(root, "docs");

        command.setArgs(new String[] {"docs"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.contains("rm:"), "Error should start with rm:");
        assertTrue(result.contains("docs"), "Error should mention the directory name");
        assertTrue(result.contains("Is a directory") || result.contains("directory"), "Should mention it's a directory");
        assertNotNull(root.getChildId("docs"));
    }

    @Test
    void executeProcessesMultipleArgumentsWithMixedResults() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createFile(root, "file1.txt");
        fs.createFile(root, "file2.txt");
        fs.createDirectory(root, "dir");

        command.setArgs(new String[] {"file1.txt", "dir", "missing.txt", "file2.txt"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error messages for failures");
        assertNull(root.getChildId("file1.txt"), "First file should be removed");
        assertNull(root.getChildId("file2.txt"), "Second file should be removed");
        assertNotNull(root.getChildId("dir"), "Directory should remain");
        assertTrue(result.contains("dir"), "Should mention directory in errors");
        assertTrue(result.contains("missing.txt"), "Should mention missing file in errors");
    }

    @Test
    void executeSupportsWildcardToRemoveAllFiles() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createFile(root, "file1.txt");
        fs.createFile(root, "file2.txt");
        fs.createFile(root, "note.md");
        DirectoryNode dir = fs.createDirectory(root, "docs");

        command.setArgs(new String[] {"*"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should warn about directory");
        assertNull(root.getChildId("file1.txt"), "First file should be removed");
        assertNull(root.getChildId("file2.txt"), "Second file should be removed");
        assertNull(root.getChildId("note.md"), "Third file should be removed");
        assertNotNull(root.getChildId("docs"), "Directory should remain");
        assertTrue(result.contains("docs"), "Should mention directory in errors");
    }

    @Test
    void executeSupportsWildcardPattern() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createFile(root, "file1.txt");
        fs.createFile(root, "file2.txt");
        fs.createFile(root, "note.md");

        command.setArgs(new String[] {"*.txt"});
        String result = command.execute(fs);

        assertEquals("", result, "Should complete without errors");
        assertNull(root.getChildId("file1.txt"), "First .txt file should be removed");
        assertNull(root.getChildId("file2.txt"), "Second .txt file should be removed");
        assertNotNull(root.getChildId("note.md"), ".md file should remain");
    }

    @Test
    void executeReturnsErrorForWildcardWithNoMatches() {
        command.setArgs(new String[] {"*.nonexistent"});

        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.contains("rm:"), "Error should start with rm:");
        assertTrue(result.contains("*.nonexistent"), "Error should mention the pattern");
    }
}
