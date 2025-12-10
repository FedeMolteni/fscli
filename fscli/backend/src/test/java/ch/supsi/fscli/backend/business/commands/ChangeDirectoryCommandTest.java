package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class ChangeDirectoryCommandTest {

    private FileSystem fs;
    private ChangeDirectoryCommand command;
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
        command = new ChangeDirectoryCommand(mockTranslations);
    }

    @Test
    void returnsErrorWhenNoArgumentsProvided() {
        String result1 = command.execute(fs);
        assertTrue(result1.startsWith("usage:"), "Should return usage when no args");
        assertTrue(result1.contains("cd"), "Usage should mention cd");

        command.setArgs(new String[] {});
        String result2 = command.execute(fs);
        assertTrue(result2.startsWith("usage:"), "Should return usage for empty args");
        assertTrue(result2.contains("cd"), "Usage should mention cd");
    }

    @Test
    void returnsErrorWhenTooManyArgumentsProvided() {
        command.setArgs(new String[] {"one", "two"});
        String result = command.execute(fs);

        assertTrue(result.startsWith("usage:"), "Should return usage for too many args");
        assertTrue(result.contains("cd"), "Usage should mention cd");
    }

    @Test
    void failsWhenPathDoesNotExist() {
        command.setArgs(new String[] {"missing"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.startsWith("cd:"), "Error should start with cd:");
        assertTrue(result.contains("missing"), "Error should mention missing path");
        assertEquals(fs.getRootDirectory().getId(), fs.getCurrentDirectory().getId());
    }

    @Test
    void failsWhenTargetIsNotDirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createFile(root, "file.txt");

        command.setArgs(new String[] {"file.txt"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.startsWith("cd:"), "Error should start with cd:");
        assertTrue(result.contains("file.txt"), "Error should mention the file");
        assertEquals(root.getId(), fs.getCurrentDirectory().getId());
    }

    @Test
    void changesToExistingRelativeDirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode dir = fs.createDirectory(root, "docs");

        command.setArgs(new String[] {"docs"});
        String result = command.execute(fs);

        assertEquals("", result, "Successful cd should return empty string");
        assertEquals(dir.getId(), fs.getCurrentDirectory().getId());
    }

    @Test
    void changesToAbsolutePath() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode parent = fs.createDirectory(root, "parent");
        DirectoryNode child = fs.createDirectory(parent, "child");

        command.setArgs(new String[] {"/parent/child"});
        String result = command.execute(fs);

        assertEquals("", result, "Successful cd should return empty string");
        assertEquals(child.getId(), fs.getCurrentDirectory().getId());
    }

    @Test
    void supportsDotAndDotDotResolution() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode parent = fs.createDirectory(root, "parent");
        DirectoryNode child = fs.createDirectory(parent, "child");

        // Move to parent/child from root
        command.setArgs(new String[] {"parent/child"});
        assertEquals("", command.execute(fs));
        assertEquals(child.getId(), fs.getCurrentDirectory().getId());

        // cd . should stay in the same place
        command.setArgs(new String[] {"."});
        assertEquals("", command.execute(fs));
        assertEquals(child.getId(), fs.getCurrentDirectory().getId());

        // cd .. should move to parent
        command.setArgs(new String[] {".."});
        assertEquals("", command.execute(fs));
        assertEquals(parent.getId(), fs.getCurrentDirectory().getId());
    }
}
