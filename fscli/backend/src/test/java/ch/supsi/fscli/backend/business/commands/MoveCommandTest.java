package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class MoveCommandTest {

    private FileSystem fs;
    private MoveCommand command;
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
        command = new MoveCommand(mockTranslations);
    }

    @Test
    void returnsUsageWhenWrongArity() {
        String result1 = command.execute(fs);
        assertTrue(result1.startsWith("usage:"), "Should return usage when no args");
        assertTrue(result1.contains("mv"), "Usage should mention mv");

        command.setArgs(new String[] {"one"});
        String result2 = command.execute(fs);
        assertTrue(result2.startsWith("usage:"), "Should return usage when only one arg");
        assertTrue(result2.contains("mv"), "Usage should mention mv");
    }

    @Test
    void errorsWhenSourceMissing() {
        command.setArgs(new String[] {"missing", "dest"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.startsWith("mv:"), "Error should start with mv:");
        assertTrue(result.contains("missing"), "Error should mention missing file");
    }

    @Test
    void renamesFileInSameDirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        FileNode file = fs.createFile(root, "old.txt");

        command.setArgs(new String[] {"old.txt", "new.txt"});
        String result = command.execute(fs);

        assertEquals("", result, "Successful move should return empty string");
        assertNull(root.getChildId("old.txt"));
        Integer newId = root.getChildId("new.txt");
        assertNotNull(newId);
        assertEquals(file.getId(), newId);
    }

    @Test
    void movesIntoExistingDirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        FileNode file = fs.createFile(root, "file.txt");
        DirectoryNode destDir = fs.createDirectory(root, "target");

        command.setArgs(new String[] {"file.txt", "target"});
        String result = command.execute(fs);

        assertEquals("", result, "Successful move should return empty string");
        assertNull(root.getChildId("file.txt"));
        assertEquals(file.getId(), destDir.getChildId("file.txt"));
    }

    @Test
    void preventsOverwritingExistingEntry() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createFile(root, "a.txt");
        fs.createFile(root, "b.txt");

        command.setArgs(new String[] {"a.txt", "b.txt"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.startsWith("mv:"), "Error should start with mv:");
        assertTrue(result.contains("a.txt"), "Error should mention source");
        assertTrue(result.contains("b.txt"), "Error should mention destination");
        assertNotNull(root.getChildId("a.txt"));
        assertNotNull(root.getChildId("b.txt"));
    }

    @Test
    void preventsMovingDirectoryIntoItsSubdirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode parent = fs.createDirectory(root, "parent");
        DirectoryNode child = fs.createDirectory(parent, "child");

        command.setArgs(new String[] {"parent", "parent/child"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.startsWith("mv:"), "Error should start with mv:");
        assertTrue(result.contains("parent"), "Error should mention parent directory");
        assertEquals(parent.getId(), root.getChildId("parent"));
        assertEquals(child.getId(), parent.getChildId("child"));
    }

    @Test
    void movingToSamePathIsNoOp() {
        DirectoryNode root = fs.getCurrentDirectory();
        FileNode file = fs.createFile(root, "file.txt");

        command.setArgs(new String[] {"file.txt", "file.txt"});
        String result = command.execute(fs);

        assertEquals("", result, "Moving to same path should succeed silently");
        assertEquals(file.getId(), root.getChildId("file.txt"));
    }

    @Test
    void movesAllEntriesWithWildcardIntoDirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode dest = fs.createDirectory(root, "dest");
        DirectoryNode src = fs.createDirectory(root, "src");
        fs.createFile(src, "a.txt");
        fs.createFile(src, "b.txt");

        fs.setCurrentDirectory(src);
        command.setArgs(new String[] {"*", "../dest"});

        String result = command.execute(fs);

        assertEquals("", result, "Wildcard move should succeed without errors");
        assertNull(src.getChildId("a.txt"));
        assertNull(src.getChildId("b.txt"));
        assertNotNull(dest.getChildId("a.txt"));
        assertNotNull(dest.getChildId("b.txt"));
    }

    @Test
    void supportsWildcardToMoveAllFiles() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode dest = fs.createDirectory(root, "dest");
        DirectoryNode src = fs.createDirectory(root, "src");
        fs.createFile(src, "file1.txt");
        fs.createFile(src, "file2.txt");
        fs.createFile(src, "note.md");

        fs.setCurrentDirectory(src);
        command.setArgs(new String[] {"*", "../dest"});
        String result = command.execute(fs);

        assertEquals("", result, "Should move all files");
        assertNull(src.getChildId("file1.txt"));
        assertNull(src.getChildId("file2.txt"));
        assertNull(src.getChildId("note.md"));
        assertNotNull(dest.getChildId("file1.txt"));
        assertNotNull(dest.getChildId("file2.txt"));
        assertNotNull(dest.getChildId("note.md"));
    }

    @Test
    void rejectsUnsupportedWildcardPattern() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createDirectory(root, "dest");
        fs.createFile(root, "file1.txt");

        // *.txt is NOT supported (only * is)
        command.setArgs(new String[] {"*.txt", "dest"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error");
        assertTrue(result.contains("mv:"), "Error should start with mv:");
        assertTrue(result.contains("*.txt"), "Error should mention pattern");
        assertNotNull(root.getChildId("file1.txt"), "File should remain");
    }

    @Test
    void errorsWhenMovingMultipleFilesToNonDirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createFile(root, "file1.txt");
        fs.createFile(root, "file2.txt");
        fs.createFile(root, "dest.txt");

        command.setArgs(new String[] {"*", "dest.txt"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error");
        assertTrue(result.contains("mv:"), "Error should start with mv:");
    }

    @Test
    void movesAllDirectoriesAndFilesWithWildcard() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode archive = fs.createDirectory(root, "archive");
        DirectoryNode src = fs.createDirectory(root, "src");
        DirectoryNode dir1 = fs.createDirectory(src, "tmp1");
        DirectoryNode dir2 = fs.createDirectory(src, "tmp2");
        fs.createFile(src, "keep.txt");

        fs.setCurrentDirectory(src);
        command.setArgs(new String[] {"*", "../archive"});
        String result = command.execute(fs);

        assertEquals("", result, "Should move all entries");
        assertNull(src.getChildId("tmp1"));
        assertNull(src.getChildId("tmp2"));
        assertNull(src.getChildId("keep.txt"));
        assertNotNull(archive.getChildId("tmp1"));
        assertNotNull(archive.getChildId("tmp2"));
        assertNotNull(archive.getChildId("keep.txt"));
    }
}
