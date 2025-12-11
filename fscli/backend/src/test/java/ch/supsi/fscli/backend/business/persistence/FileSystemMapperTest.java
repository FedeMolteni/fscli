package ch.supsi.fscli.backend.business.persistence;

import ch.supsi.fscli.backend.TestInjector;
import ch.supsi.fscli.backend.business.filesystem.*;
import ch.supsi.fscli.backend.business.persistence.dto.FileSystemState;
import ch.supsi.fscli.backend.business.persistence.dto.INodeData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitario per FileSystemMapper.
 * Verifica la conversione bidirezionale tra FileSystem e FileSystemState.
 */
class FileSystemMapperTest {

    private FileSystemMapper mapper;
    private FileSystem fs;

    @BeforeEach
    void setUp() {
        TestInjector.reset();
        mapper = new FileSystemMapper();
        fs = TestInjector.getInstance(FileSystem.class);
        fs.reset();
    }

    @Test
    void testToState_EmptyFileSystem() {
        // Given: filesystem vuoto (solo root)
        // When: convertiamo in FileSystemState
        FileSystemState state = mapper.toState(fs);

        // Then: verifichiamo che lo stato sia corretto
        assertNotNull(state);
        assertEquals(1, state.getNextAvailableId()); // root ha ID 0, next è 1
        assertEquals(0, state.getRootId());
        assertEquals(0, state.getCurrentDirectoryId());
        assertNotNull(state.getInodes());
        assertEquals(1, state.getInodes().size()); // solo root

        // Verifica root
        INodeData rootData = state.getInodes().get(0);
        assertNotNull(rootData);
        assertEquals("DIRECTORY", rootData.getType());
        assertEquals(0, rootData.getId());
    }

    @Test
    void testToState_WithFilesAndDirectories() {
        // Given: filesystem con directory e file
        DirectoryNode root = fs.getRootDirectory();
        DirectoryNode docs = fs.createDirectory(root, "docs");
        FileNode readme = fs.createFile(root, "readme.txt");
        FileNode report = fs.createFile(docs, "report.pdf");

        // When: convertiamo in FileSystemState
        FileSystemState state = mapper.toState(fs);

        // Then: verifichiamo che tutti i nodi siano stati serializzati
        assertEquals(4, state.getInodes().size()); // root + docs + readme + report
        assertEquals(4, state.getNextAvailableId());

        // Verifica che ogni nodo sia presente
        assertTrue(state.getInodes().containsKey(root.getId()));
        assertTrue(state.getInodes().containsKey(docs.getId()));
        assertTrue(state.getInodes().containsKey(readme.getId()));
        assertTrue(state.getInodes().containsKey(report.getId()));

        // Verifica tipi
        assertEquals("DIRECTORY", state.getInodes().get(root.getId()).getType());
        assertEquals("DIRECTORY", state.getInodes().get(docs.getId()).getType());
        assertEquals("FILE", state.getInodes().get(readme.getId()).getType());
        assertEquals("FILE", state.getInodes().get(report.getId()).getType());
    }

    @Test
    void testToState_WithHardLinks() {
        // Given: filesystem con hard link
        DirectoryNode root = fs.getRootDirectory();
        DirectoryNode dir1 = fs.createDirectory(root, "dir1");
        DirectoryNode dir2 = fs.createDirectory(root, "dir2");
        FileNode sharedFile = fs.createFile(dir1, "shared.txt");

        // Crea hard link in dir2
        fs.createHardLink("link_in_root.txt", sharedFile.getId());
        dir2.addChild("link_in_dir2.txt", sharedFile.getId());
        sharedFile.incrementLinkCount();

        // When: convertiamo in FileSystemState
        FileSystemState state = mapper.toState(fs);

        // Then: verifica che lo shared file abbia linkCount corretto
        INodeData sharedFileData = state.getInodes().get(sharedFile.getId());
        assertNotNull(sharedFileData);
        assertEquals(3, sharedFileData.getLinkCount()); // 3 links: dir1, root, dir2

        // Verifica che le directory abbiano i riferimenti corretti allo stesso inode
        INodeData rootData = state.getInodes().get(root.getId());
        INodeData dir2Data = state.getInodes().get(dir2.getId());
        assertTrue(rootData.getChildren().containsValue(sharedFile.getId()));
        assertTrue(dir2Data.getChildren().containsValue(sharedFile.getId()));
    }

    @Test
    void testToState_WithSymbolicLinks() {
        // Given: filesystem con link simbolico
        DirectoryNode root = fs.getRootDirectory();
        LinkNode symlink = new LinkNode(fs.getNextAvailableId(), "/some/path");
        fs.addInode(symlink.getId(), symlink);
        fs.linkNode(root, "symlink", symlink);
        fs.setNextAvailableId(fs.getNextAvailableId() + 1);

        // When: convertiamo in FileSystemState
        FileSystemState state = mapper.toState(fs);

        // Then: verifica che il link simbolico sia stato incluso
        INodeData symlinkData = state.getInodes().get(symlink.getId());
        assertNotNull(symlinkData);
        assertEquals("LINK", symlinkData.getType());
        assertEquals("/some/path", symlinkData.getTargetPath());
    }

    @Test
    void testFromState_ReconstructsEmptyFileSystem() {
        // Given: FileSystemState di un filesystem vuoto
        FileSystemState state = mapper.toState(fs);

        // When: ricostruiamo il filesystem
        fs.reset(); // Reset per simulare caricamento
        mapper.fromState(state, fs);

        // Then: verifica che il filesystem sia stato ricostruito
        assertNotNull(fs.getRootDirectory());
        assertEquals(0, fs.getRootId());
        assertEquals(1, fs.getNextAvailableId());
    }

    @Test
    void testFromState_ReconstructsFilesAndDirectories() {
        // Given: FileSystemState con directory e file
        DirectoryNode root = fs.getRootDirectory();
        DirectoryNode docs = fs.createDirectory(root, "docs");
        FileNode readme = fs.createFile(root, "readme.txt");
        FileNode report = fs.createFile(docs, "report.pdf");

        int docsId = docs.getId();
        int readmeId = readme.getId();
        int reportId = report.getId();

        FileSystemState state = mapper.toState(fs);

        // When: ricostruiamo il filesystem
        fs.reset();
        mapper.fromState(state, fs);

        // Then: verifica che tutti i nodi siano stati ricostruiti
        DirectoryNode loadedRoot = fs.getRootDirectory();
        assertNotNull(loadedRoot.getChildId("docs"));
        assertNotNull(loadedRoot.getChildId("readme.txt"));

        DirectoryNode loadedDocs = (DirectoryNode) fs.getInode(loadedRoot.getChildId("docs"));
        assertNotNull(loadedDocs);
        assertNotNull(loadedDocs.getChildId("report.pdf"));

        // Verifica tipi
        assertInstanceOf(DirectoryNode.class, fs.getInode(docsId));
        assertInstanceOf(FileNode.class, fs.getInode(readmeId));
        assertInstanceOf(FileNode.class, fs.getInode(reportId));
    }

    @Test
    void testFromState_ReconstructsHardLinks() {
        // Given: FileSystemState con hard link
        DirectoryNode root = fs.getRootDirectory();
        DirectoryNode dir1 = fs.createDirectory(root, "dir1");
        DirectoryNode dir2 = fs.createDirectory(root, "dir2");
        FileNode sharedFile = fs.createFile(dir1, "shared.txt");
        int sharedFileId = sharedFile.getId();

        // Crea hard link
        fs.createHardLink("link_in_root.txt", sharedFileId);
        dir2.addChild("link_in_dir2.txt", sharedFileId);
        sharedFile.incrementLinkCount();

        FileSystemState state = mapper.toState(fs);

        // When: ricostruiamo il filesystem
        fs.reset();
        mapper.fromState(state, fs);

        // Then: verifica che gli hard link siano stati ricostruiti
        DirectoryNode loadedRoot = fs.getRootDirectory();
        DirectoryNode loadedDir1 = (DirectoryNode) fs.getInode(loadedRoot.getChildId("dir1"));
        DirectoryNode loadedDir2 = (DirectoryNode) fs.getInode(loadedRoot.getChildId("dir2"));

        Integer file1Id = loadedDir1.getChildId("shared.txt");
        Integer file2IdRoot = loadedRoot.getChildId("link_in_root.txt");
        Integer file2IdDir2 = loadedDir2.getChildId("link_in_dir2.txt");

        // Tutti e tre devono puntare allo stesso inode
        assertEquals(file1Id, file2IdRoot);
        assertEquals(file1Id, file2IdDir2);

        // Verifica linkCount
        FileNode loadedSharedFile = (FileNode) fs.getInode(file1Id);
        assertEquals(3, loadedSharedFile.getLinkCount());
    }

    @Test
    void testFromState_ReconstructsSymbolicLinks() {
        // Given: FileSystemState con link simbolico
        DirectoryNode root = fs.getRootDirectory();
        LinkNode symlink = new LinkNode(fs.getNextAvailableId(), "/some/path");
        fs.addInode(symlink.getId(), symlink);
        fs.linkNode(root, "symlink", symlink);
        fs.setNextAvailableId(fs.getNextAvailableId() + 1);

        FileSystemState state = mapper.toState(fs);

        // When: ricostruiamo il filesystem
        fs.reset();
        mapper.fromState(state, fs);

        // Then: verifica che il link simbolico sia stato ricostruito
        DirectoryNode loadedRoot = fs.getRootDirectory();
        Integer symlinkId = loadedRoot.getChildId("symlink");
        assertNotNull(symlinkId);

        INode loadedSymlink = fs.getInode(symlinkId);
        assertInstanceOf(LinkNode.class, loadedSymlink);
        assertEquals("/some/path", ((LinkNode) loadedSymlink).getTargetPath());
    }

    @Test
    void testFromState_PreservesMetadata() {
        // Given: FileSystem con stato specifico
        DirectoryNode root = fs.getRootDirectory();
        DirectoryNode docs = fs.createDirectory(root, "docs");
        fs.setCurrentDirectory(docs);

        int expectedNextId = fs.getNextAvailableId();
        int expectedCurrentDirId = docs.getId();

        FileSystemState state = mapper.toState(fs);

        // When: ricostruiamo il filesystem
        fs.reset();
        mapper.fromState(state, fs);

        // Then: verifica che i metadati siano stati preservati
        assertEquals(expectedNextId, fs.getNextAvailableId());
        assertEquals(expectedCurrentDirId, fs.getCurrentDirectory().getId());
    }

    @Test
    void testRoundTrip_PreservesCompleteState() {
        // Given: filesystem complesso
        DirectoryNode root = fs.getRootDirectory();
        DirectoryNode projects = fs.createDirectory(root, "projects");
        DirectoryNode docs = fs.createDirectory(root, "docs");
        FileNode readme = fs.createFile(root, "README.md");
        FileNode config = fs.createFile(projects, "config.json");

        // Hard link
        fs.createHardLink("config_backup.json", config.getId());

        fs.setCurrentDirectory(projects);

        // When: facciamo un ciclo completo save/load
        FileSystemState state = mapper.toState(fs);
        fs.reset();
        mapper.fromState(state, fs);

        // Then: verifica che lo stato sia identico
        FileSystemState state2 = mapper.toState(fs);

        assertEquals(state.getNextAvailableId(), state2.getNextAvailableId());
        assertEquals(state.getRootId(), state2.getRootId());
        assertEquals(state.getCurrentDirectoryId(), state2.getCurrentDirectoryId());
        assertEquals(state.getInodes().size(), state2.getInodes().size());
    }
}
