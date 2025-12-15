package ch.supsi.fscli.backend.application.persistence;

import ch.supsi.fscli.backend.TestInjector;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test for the PersistanceController.
 * Tests the entire stack: Controller -> Model -> DataAccess -> File I/O
 * Tests conversion between business filesystem and model DTOs.
 * Tests hard link preservation during save/load cycles.
 */
class PersistanceControllerTest {

    // JUnit will automatically create and clean up this directory!
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        TestInjector.reset();
        // Reset the filesystem before each test
        FileSystem fs = TestInjector.getInstance(FileSystem.class);
        fs.reset();
    }

    @Test
    void testSaveAndLoadFileSystem() throws IOException {
        // Setup: Create a filesystem structure using the business layer
        FileSystem fs = TestInjector.getInstance(FileSystem.class);
        DirectoryNode root = fs.getRootDirectory();

        // Create directories and files
        DirectoryNode docs = fs.createDirectory(root, "docs");
        DirectoryNode projects = fs.createDirectory(root, "projects");
        FileNode readme = fs.createFile(root, "readme.txt");
        FileNode report = fs.createFile(docs, "report.pdf");
        FileNode config = fs.createFile(projects, "config.json");

        // Get IDs for later verification
        int docsId = docs.getId();
        int readmeId = readme.getId();
        int reportId = report.getId();

        // Save the filesystem
        PersistanceController controller = TestInjector.getInstance(PersistanceController.class);
        File testFile = tempDir.resolve("test-filesystem.json").toFile();
        String filePath = testFile.getAbsolutePath();

        assertDoesNotThrow(() -> controller.saveFileSystem(filePath));

        // Verify that the file exists
        assertTrue(testFile.exists(), "The JSON file was not created.");

        // Load the filesystem into a fresh FileSystem instance
        fs.reset();
        assertDoesNotThrow(() -> controller.loadFileSystem(filePath));

        // Verify the structure was correctly restored
        DirectoryNode loadedRoot = fs.getRootDirectory();
        assertNotNull(loadedRoot);

        // Check that children exist
        assertNotNull(loadedRoot.getChildId("docs"), "Directory 'docs' should exist");
        assertNotNull(loadedRoot.getChildId("projects"), "Directory 'projects' should exist");
        assertNotNull(loadedRoot.getChildId("readme.txt"), "File 'readme.txt' should exist");

        // Verify docs directory content
        DirectoryNode loadedDocs = (DirectoryNode) fs.getInode(loadedRoot.getChildId("docs"));
        assertNotNull(loadedDocs);
        assertNotNull(loadedDocs.getChildId("report.pdf"), "File 'report.pdf' should exist in docs");

        // Verify projects directory content
        DirectoryNode loadedProjects = (DirectoryNode) fs.getInode(loadedRoot.getChildId("projects"));
        assertNotNull(loadedProjects);
        assertNotNull(loadedProjects.getChildId("config.json"), "File 'config.json' should exist in projects");

        // Verify types
        assertInstanceOf(DirectoryNode.class, loadedDocs);
        assertInstanceOf(DirectoryNode.class, loadedProjects);
        assertInstanceOf(FileNode.class, fs.getInode(loadedRoot.getChildId("readme.txt")));
    }

    @Test
    void testHardLinkPreservation() throws IOException {
        // Setup: Create a filesystem with hard links
        FileSystem fs = TestInjector.getInstance(FileSystem.class);
        DirectoryNode root = fs.getRootDirectory();

        DirectoryNode dir1 = fs.createDirectory(root, "dir1");
        DirectoryNode dir2 = fs.createDirectory(root, "dir2");

        // Create a file in dir1
        FileNode sharedFile = fs.createFile(dir1, "shared.txt");
        int sharedFileId = sharedFile.getId();

        // Create a hard link to the same file in dir2
        fs.createHardLink("link_to_shared.txt", sharedFileId);
        fs.setCurrentDirectory(dir2);
        dir2.addChild("link_in_dir2.txt", sharedFileId);
        sharedFile.incrementLinkCount();
        fs.setCurrentDirectory(root);

        // Verify link count before save
        assertEquals(3, sharedFile.getLinkCount(), "Shared file should have link count of 3");

        // Save
        PersistanceController controller = TestInjector.getInstance(PersistanceController.class);
        File testFile = tempDir.resolve("test-hardlinks.json").toFile();
        String filePath = testFile.getAbsolutePath();

        assertDoesNotThrow(() -> controller.saveFileSystem(filePath));

        // Load
        fs.reset();
        assertDoesNotThrow(() -> controller.loadFileSystem(filePath));

        // Verify hard links were preserved
        DirectoryNode loadedRoot = fs.getRootDirectory();
        DirectoryNode loadedDir1 = (DirectoryNode) fs.getInode(loadedRoot.getChildId("dir1"));
        DirectoryNode loadedDir2 = (DirectoryNode) fs.getInode(loadedRoot.getChildId("dir2"));

        Integer file1Id = loadedDir1.getChildId("shared.txt");
        Integer file2IdRoot = loadedRoot.getChildId("link_to_shared.txt");
        Integer file2IdDir2 = loadedDir2.getChildId("link_in_dir2.txt");

        // All three references should point to the SAME inode (hard link)
        assertNotNull(file1Id);
        assertNotNull(file2IdRoot);
        assertNotNull(file2IdDir2);

        assertEquals(file1Id, file2IdRoot, "Hard links should point to the same inode");
        assertEquals(file1Id, file2IdDir2, "Hard links should point to the same inode");

        // Verify link count
        FileNode loadedSharedFile = (FileNode) fs.getInode(file1Id);
        assertEquals(3, loadedSharedFile.getLinkCount(), "Link count should be preserved");
    }

    @Test
    void testEmptyFileSystem() throws IOException {
        // Test saving and loading an empty filesystem (just root)
        FileSystem fs = TestInjector.getInstance(FileSystem.class);

        PersistanceController controller = TestInjector.getInstance(PersistanceController.class);
        File testFile = tempDir.resolve("test-empty.json").toFile();
        String filePath = testFile.getAbsolutePath();

        assertDoesNotThrow(() -> controller.saveFileSystem(filePath));
        assertTrue(testFile.exists());

        fs.reset();
        assertDoesNotThrow(() -> controller.loadFileSystem(filePath));

        DirectoryNode loadedRoot = fs.getRootDirectory();
        assertNotNull(loadedRoot);

        // Root should have no children (except "." and ".." which are internal)
        assertEquals(2, loadedRoot.getChildren().size(), "Root should only have . and .. entries");
    }
}