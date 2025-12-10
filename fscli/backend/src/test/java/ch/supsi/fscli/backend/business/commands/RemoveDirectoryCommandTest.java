package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class RemoveDirectoryCommandTest {

    private FileSystem fs;
    private RemoveDirectoryCommand command;
    private TranslationsController mockTranslations;

    @BeforeEach
    void setUp() throws Exception {
        // Reset FileSystem singleton
        Field instance = FileSystem.class.getDeclaredField("myself");
        instance.setAccessible(true);
        instance.set(null, null);

        fs = FileSystem.getInstance();

        mockTranslations = CommandTestHelper.createMockTranslationsController();
        command = new RemoveDirectoryCommand(mockTranslations);
    }

    @Test
    void executeReturnsErrorWhenNoArgumentsProvided() {
        String result1 = command.execute(fs);
        assertTrue(result1.startsWith("usage:"), "Should return usage when no args");
        assertTrue(result1.contains("rmdir"), "Usage should mention rmdir");

        command.setArgs(new String[] {});
        String result2 = command.execute(fs);
        assertTrue(result2.startsWith("usage:"), "Should return usage for empty args");
        assertTrue(result2.contains("rmdir"), "Usage should mention rmdir");
    }

    @Test
    void executeRemovesEmptyDirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode docs = fs.createDirectory(root, "docs");

        command.setArgs(new String[] {"docs"});
        String result = command.execute(fs);

        assertEquals("", result);
        assertNull(root.getChildId("docs"));
        assertNull(fs.getInode(docs.getId()));
    }

    @Test
    void executeFailsWhenDirectoryDoesNotExist() {
        command.setArgs(new String[] {"missing"});

        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.contains("rmdir:"), "Error should start with rmdir:");
        assertTrue(result.contains("missing"), "Error should mention the path");
    }

    @Test
    void executeFailsWhenTargetIsNotADirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createFile(root, "file.txt");

        command.setArgs(new String[] {"file.txt"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.contains("rmdir:"), "Error should start with rmdir:");
        assertTrue(result.contains("file.txt"), "Error should mention the file name");
        assertNotNull(root.getChildId("file.txt"));
    }

    @Test
    void executeFailsWhenDirectoryIsNotEmpty() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode parent = fs.createDirectory(root, "parent");
        fs.createFile(parent, "child.txt");

        command.setArgs(new String[] {"parent"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.contains("Directory not empty"), "Should mention that directory is not empty");
        assertNotNull(root.getChildId("parent"));
        assertNotNull(fs.getInode(parent.getId()));
    }

    @Test
    void executeProcessesMultipleArgumentsWithMixedResults() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createDirectory(root, "emptyDir");
        DirectoryNode busyDir = fs.createDirectory(root, "busy");
        fs.createFile(busyDir, "file.txt");

        command.setArgs(new String[] {"emptyDir", "busy", "missing"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error messages for failures");
        assertNull(root.getChildId("emptyDir"), "Empty directory should be removed");
        assertNotNull(root.getChildId("busy"), "Non-empty directory should remain");
        assertTrue(result.contains("busy"), "Should mention non-empty directory in errors");
        assertTrue(result.contains("missing"), "Should mention missing directory in errors");
    }

    @Test
    void executeSupportsWildcardToRemoveAllEmptyDirectories() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createDirectory(root, "tmp1");
        fs.createDirectory(root, "tmp2");
        DirectoryNode notEmpty = fs.createDirectory(root, "keep");
        fs.createFile(notEmpty, "note.txt");

        command.setArgs(new String[] {"*"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should warn about non-empty directory");
        assertNull(root.getChildId("tmp1"), "First empty dir should be removed");
        assertNull(root.getChildId("tmp2"), "Second empty dir should be removed");
        assertNotNull(root.getChildId("keep"), "Non-empty directory should remain");
    }

    @Test
    void supportsWildcardToRemoveAllEmptyDirectories() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createDirectory(root, "tmp1");
        fs.createDirectory(root, "tmp2");
        fs.createDirectory(root, "keep");

        command.setArgs(new String[] {"*"});
        String result = command.execute(fs);

        assertEquals("", result, "Should complete without errors");
        assertNull(root.getChildId("tmp1"));
        assertNull(root.getChildId("tmp2"));
        assertNull(root.getChildId("keep"));
    }

    @Test
    void errorsWhenWildcardMatchesNonEmptyDirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode dir = fs.createDirectory(root, "temp1");
        fs.createFile(dir, "file.txt");

        command.setArgs(new String[] {"*"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error");
        assertTrue(result.contains("Directory not empty"), "Should mention directory not empty");
        assertNotNull(root.getChildId("temp1"));
    }

    @Test
    void errorsWhenWildcardMatchesFile() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createFile(root, "file.txt");

        command.setArgs(new String[] {"*"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error");
        assertTrue(result.contains("Not a directory") || result.contains("not a directory"), "Should mention not a directory");
        assertNotNull(root.getChildId("file.txt"));
    }

    @Test
    void rejectsUnsupportedWildcardPattern() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createDirectory(root, "tmp1");

        // tmp* is NOT supported (only * is)
        command.setArgs(new String[] {"tmp*"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error");
        assertTrue(result.contains("rmdir:"), "Error should start with rmdir:");
        assertTrue(result.contains("tmp*"), "Error should mention pattern");
        assertNotNull(root.getChildId("tmp1"), "Directory should remain");
    }
}
