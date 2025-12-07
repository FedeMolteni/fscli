package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class MakeDirectoryCommandTest {

    private FileSystem fs;
    private MakeDirectoryCommand command;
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
        command = new MakeDirectoryCommand(mockTranslations);
    }

    @Test
    void executeReturnsErrorWhenNoArgumentsProvided() {
        String result1 = command.execute(fs);
        assertTrue(result1.startsWith("usage:"), "Should return usage when no args");
        assertTrue(result1.contains("mkdir"), "Usage should mention mkdir");

        command.setArgs(new String[] {});
        String result2 = command.execute(fs);
        assertTrue(result2.startsWith("usage:"), "Should return usage for empty args");
        assertTrue(result2.contains("mkdir"), "Usage should mention mkdir");
    }

    @Test
    void executeCreatesDirectoryInCurrentFolder() {
        command.setArgs(new String[] {"docs"});

        String result = command.execute(fs);

        assertEquals("", result);

        DirectoryNode root = fs.getCurrentDirectory();
        Integer docsId = root.getChildId("docs");
        assertNotNull(docsId);

        DirectoryNode docs = (DirectoryNode) fs.getInode(docsId);
        assertNotNull(docs);
        assertEquals(docsId, docs.getChildId("."));
        assertEquals(root.getId(), docs.getChildId(".."));
    }

    @Test
    void executeFailsWhenParentDirectoryIsMissing() {
        command.setArgs(new String[] {"missing/dir"});

        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.contains("mkdir:"), "Error should start with mkdir:");
        assertTrue(result.contains("missing/dir"), "Error should mention the path");
        assertNull(fs.getCurrentDirectory().getChildId("missing"));
    }

    @Test
    void executeReportsErrorWhenDirectoryAlreadyExists() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createDirectory(root, "docs");

        command.setArgs(new String[] {"docs"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.contains("mkdir:"), "Error should start with mkdir:");
        assertTrue(result.contains("docs"), "Error should mention the directory name");
        assertNotNull(root.getChildId("docs"));
    }

    @Test
    void executeProcessesMultipleArgumentsWithMixedResults() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode parent = fs.createDirectory(root, "parent");

        command.setArgs(new String[] {"parent/child", "missing/sub"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error for missing path");
        assertTrue(result.contains("mkdir:"), "Error should start with mkdir:");
        assertTrue(result.contains("missing/sub"), "Error should mention missing path");
        assertNotNull(parent.getChildId("child"));
        assertNull(root.getChildId("missing"));
    }
}
