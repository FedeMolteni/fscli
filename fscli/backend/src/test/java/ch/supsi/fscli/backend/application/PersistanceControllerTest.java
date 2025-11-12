package ch.supsi.fscli.backend.application;

import ch.supsi.fscli.backend.models.DirectoryNode;
import ch.supsi.fscli.backend.models.FileNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test for the PersistanceController.
 * Tests the entire stack: Controller -> Model -> DataAccess -> File I/O
 * Writes and reads a real JSON file in a temporary directory.
 */
class PersistanceControllerTest {

    // JUnit will automatically create and clean up this directory!
    @TempDir
    Path tempDir;

    @Test
    void testSaveAndLoadFileSystem() throws IOException {
        // Create a sample filesystem model
        DirectoryNode root = new DirectoryNode("root");
        DirectoryNode docs = new DirectoryNode("docs");
        FileNode file1 = new FileNode("readme.txt", "Hello World");
        FileNode file2 = new FileNode("report.pdf", "Some data");

        root.addChild(docs);
        root.addChild(file1);
        docs.addChild(file2);

        // Get the controller and a temporary file path
        PersistanceController controller = PersistanceController.getInstance();
        File testFile = tempDir.resolve("test-filesystem.json").toFile();
        String filePath = testFile.getAbsolutePath();

        // Save the filesystem to file
        assertDoesNotThrow(() -> controller.saveFileSystem(root, filePath));

        // Verify that the file exists
        assertTrue(testFile.exists(), "The JSON file was not created.");

        // Load the root
        DirectoryNode loadedRoot = controller.loadFileSystem(filePath);

        // Verify that the loaded model is identical to the saved one
        assertNotNull(loadedRoot);
        assertEquals(root.getName(), loadedRoot.getName());

        // For a deep comparison, serialize both and compare the JSON
        ObjectMapper mapper = new ObjectMapper();
        String originalJson = mapper.writeValueAsString(root);
        String loadedJson = mapper.writeValueAsString(loadedRoot);
        assertEquals(originalJson, loadedJson, "The loaded filesystem does not match the original.");

        // Manual assertions
        assertEquals(2, loadedRoot.getChildren().size());
        assertInstanceOf(DirectoryNode.class, loadedRoot.getChildren().get(0));
        assertInstanceOf(FileNode.class, loadedRoot.getChildren().get(1));
        assertEquals("readme.txt", ((FileNode) loadedRoot.getChildren().get(1)).getName());
        assertEquals("Hello World", ((FileNode) loadedRoot.getChildren().get(1)).getContent());
    }
}