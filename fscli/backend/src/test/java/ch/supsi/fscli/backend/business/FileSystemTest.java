package ch.supsi.fscli.backend.business;

import ch.supsi.fscli.backend.business.filesystem.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class FileSystemTest {

    private FileSystem fs;

    @BeforeEach
    void setUp() throws Exception {
        // Reset del Singleton tramite Reflection per garantire test isolati
        Field instance = FileSystem.class.getDeclaredField("myself");
        instance.setAccessible(true);
        instance.set(null, null);

        fs = FileSystem.getInstance();
    }

    @Test
    void testInitialization() {
        assertNotNull(fs);
        DirectoryNode root = fs.getCurrentDirectory();

        assertNotNull(root);
        // In Unix la root ha ID, ma il nome "/" è solo una convenzione esterna o gestita dal path parser
        assertEquals(NodeType.DIRECTORY, root.getType());

        // Verifica che la root contenga "." e ".."
        assertTrue(root.getChildren().containsKey("."));
        assertTrue(root.getChildren().containsKey(".."));
    }

    @Test
    void testCreateDirectory() {
        DirectoryNode root = fs.getCurrentDirectory();

        // Creazione directory "docs" dentro root
        DirectoryNode newDir = fs.createDirectory(root, "docs");

        // 1. Verifica che root contenga "docs"
        assertTrue(root.getChildren().containsKey("docs"));
        assertEquals(newDir.getId(), root.getChildId("docs"));

        // 2. Verifica che la nuova directory abbia ".." che punta a root
        assertEquals(root.getId(), newDir.getChildId(".."));

        // 3. Verifica che sia registrata nel filesystem
        assertEquals(newDir, fs.getInode(newDir.getId()));
    }

    @Test
    void testCreateFile() {
        DirectoryNode root = fs.getCurrentDirectory();

        // Creazione file "readme.txt"
        FileNode newFile = fs.createFile(root, "readme.txt");

        // Verifiche
        assertNotNull(newFile);
        assertEquals(NodeType.FILE, newFile.getType());
        assertEquals(newFile.getId(), root.getChildId("readme.txt"));
        assertEquals(1, newFile.getLinkCount());
    }

    @Test
    void testHardLinkFunctionality() {
        DirectoryNode root = fs.getCurrentDirectory();
        FileNode file = fs.createFile(root, "original.txt");
        int fileId = file.getId();

        // Creo un hard link "copy.txt" che punta allo stesso ID
        fs.createHardLink("copy.txt", fileId);

        // 1. Verifica che entrambi i nomi puntino allo stesso ID
        assertEquals(fileId, root.getChildId("original.txt"));
        assertEquals(fileId, root.getChildId("copy.txt"));

        // 2. Verifica che il link count sia incrementato
        assertEquals(2, file.getLinkCount());
    }

    @Test
    void testUnlinkAndGarbageCollection() {
        DirectoryNode root = fs.getCurrentDirectory();
        FileNode file = fs.createFile(root, "temp.txt");
        int fileId = file.getId();

        // Link count iniziale = 1
        assertEquals(1, file.getLinkCount());

        // Rimuovo il file (Unlink)
        fs.unlinkNode(root, "temp.txt");

        // 1. Verifica rimozione dalla directory
        assertNull(root.getChildId("temp.txt"));

        // 2. Verifica Garbage Collection:
        // Poiché linkCount è sceso a 0, l'inode dovrebbe essere rimosso dalla mappa globale
        assertNull(fs.getInode(fileId), "L'inode dovrebbe essere stato rimosso dalla memoria");
    }

    @Test
    void testUnlinkWithMultipleLinks() {
        DirectoryNode root = fs.getCurrentDirectory();
        FileNode file = fs.createFile(root, "file.txt");
        int fileId = file.getId();

        // Creo hard link
        fs.createHardLink("link.txt", fileId);
        assertEquals(2, file.getLinkCount());

        // Rimuovo il PRIMO nome
        fs.unlinkNode(root, "file.txt");

        // Il file deve esistere ancora perché c'è il secondo link
        assertNotNull(fs.getInode(fileId));
        assertEquals(1, fs.getInode(fileId).getLinkCount());

        // Rimuovo il SECONDO nome
        fs.unlinkNode(root, "link.txt");

        // Ora deve essere sparito davvero
        assertNull(fs.getInode(fileId));
    }
}