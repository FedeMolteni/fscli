package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class ListCommandTest {

    private FileSystem fs;
    private ListCommand command;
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
        command = new ListCommand(mockTranslations);
    }

    @Test
    void listsDirectoriesWithTrailingSlash() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createDirectory(root, "docs");
        fs.createFile(root, "file.txt");

        String output = command.execute(fs);

        // Verify both entries are listed with correct format
        assertTrue(output.contains("docs/"), "Should list directory with trailing slash");
        assertTrue(output.contains("file.txt"), "Should list file without trailing slash");
    }

    @Test
    void errorsWhenPathMissing() {
        command.setArgs(new String[] {"missing"});

        String output = command.execute(fs);

        assertFalse(output.isEmpty(), "Should return error message");
        assertTrue(output.contains("ls:"), "Error should start with ls:");
        assertTrue(output.contains("missing"), "Error should mention missing path");
    }

    @Test
    void errorsWhenTargetIsFile() {
        DirectoryNode root = fs.getCurrentDirectory();
        FileNode file = fs.createFile(root, "file.txt");
        assertNotNull(file);

        command.setArgs(new String[] {"file.txt"});

        String output = command.execute(fs);

        assertFalse(output.isEmpty(), "Should return error message");
        assertTrue(output.contains("ls:"), "Error should start with ls:");
        assertTrue(output.contains("file.txt"), "Error should mention the file");
    }
}
