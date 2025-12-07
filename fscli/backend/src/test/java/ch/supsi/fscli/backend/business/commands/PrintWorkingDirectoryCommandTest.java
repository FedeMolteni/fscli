package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PrintWorkingDirectoryCommandTest {

    private FileSystem fs;
    private PrintWorkingDirectoryCommand command;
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
        command = new PrintWorkingDirectoryCommand(mockTranslations);
    }

    @Test
    void returnsRootWhenAtRoot() {
        assertEquals("/", command.execute(fs));
    }

    @Test
    void returnsAbsolutePathForNestedDirectory() throws Exception {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode parent = fs.createDirectory(root, "parent");
        DirectoryNode child = fs.createDirectory(parent, "child");

        setCurrentDirectory(child.getId());

        String result = command.execute(fs);

        assertEquals("/parent/child", result);
    }

    @Test
    void handlesMissingParentGracefully() throws Exception {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode orphan = fs.createDirectory(root, "orphan");

        // Break the ".." link to simulate corrupted structure
        orphan.removeChild("..");
        setCurrentDirectory(orphan.getId());

        String result = command.execute(fs);

        // Fallback is a safe root to avoid null dereference
        assertEquals("/", result);
    }

    private void setCurrentDirectory(int id) throws Exception {
        Field currentDirField = FileSystem.class.getDeclaredField("currentDirectoryId");
        currentDirField.setAccessible(true);
        currentDirField.set(fs, id);

        assertNotNull(fs.getInode(id));
    }
}
