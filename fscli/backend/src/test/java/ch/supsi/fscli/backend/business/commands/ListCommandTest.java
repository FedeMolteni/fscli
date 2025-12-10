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
    void listsFileWhenTargetIsFile() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createFile(root, "file.txt");

        command.setArgs(new String[] {"file.txt"});

        String output = command.execute(fs);

        // Non deve contenere errori
        assertFalse(output.contains("ls:"), "Should NOT return error for existing file");
        // Deve contenere il nome del file
        assertTrue(output.contains("file.txt"), "Should list the filename");
    }

    @Test
    void showsInodeIdsWhenFlagIsPresent() {
        DirectoryNode root = fs.getCurrentDirectory();
        FileNode file = fs.createFile(root, "test.txt");
        int expectedId = file.getId();

        // Esegui ls -i
        command.setArgs(new String[] {"-i"});
        String output = command.execute(fs);

        // Verifica che l'ID sia presente nell'output
        assertTrue(output.contains(String.valueOf(expectedId)), "Output should contain inode ID");
        assertTrue(output.contains("test.txt"), "Output should contain filename");
    }

    @Test
    void enforcesStrictFlagPositioning() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode dir = fs.createDirectory(root, "docs");
        FileNode file = fs.createFile(dir, "file.txt");
        int fileId = file.getId();

        // CASO 1: ls -i docs (Corretto -> Mostra ID)
        command.setArgs(new String[] {"-i", "docs"});
        String outputCorrect = command.execute(fs);
        assertTrue(outputCorrect.contains(String.valueOf(fileId)),
                "Should show ID when flag is first argument");

        // CASO 2: ls docs -i (Errato -> Non mostra ID, cerca cartella "-i")
        command.setArgs(new String[] {"docs", "-i"});
        String outputWrong = command.execute(fs);

        // Non deve mostrare l'ID del file dentro docs (perché il flag non è stato attivato)
        assertFalse(outputWrong.contains(String.valueOf(fileId) + " file.txt"),
                "Should NOT show ID when flag is not first");

        // Deve dare errore per la cartella "-i" che non esiste
        assertTrue(outputWrong.contains("ls:"), "Should return error for missing path '-i'");
        assertTrue(outputWrong.contains("-i"), "Error should mention '-i' path");
    }
}