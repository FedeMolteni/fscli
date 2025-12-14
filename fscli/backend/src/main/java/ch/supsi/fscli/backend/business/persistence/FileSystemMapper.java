package ch.supsi.fscli.backend.business.persistence;

import ch.supsi.fscli.backend.business.filesystem.*;
import ch.supsi.fscli.backend.business.persistence.dto.FileSystemState;
import ch.supsi.fscli.backend.business.persistence.dto.INodeData;

import java.util.HashMap;
import java.util.Map;

/**
 * Mapper che converte tra FileSystem business e FileSystemState (DTO per JSON).
 * Serializza l'intera tabella di inode preservando hard links, link simbolici e metadati.
 */
public class FileSystemMapper {

    /**
     * Converte il FileSystem business in un FileSystemState serializzabile.
     * Preserva tutti gli inode (File, Directory, Link) con i loro metadati.
     *
     * @param fs Il FileSystem business da convertire
     * @return FileSystemState pronto per la serializzazione JSON
     */
    public FileSystemState toState(FileSystem fs) {
        Map<Integer, INodeData> inodesData = new HashMap<>();

        // Itera su tutti gli inode del filesystem
        // Nota: dobbiamo accedere alla tabella di inode, ma è privata in FileSystem
        // Quindi iteriamo partendo dalla root e visitando ricorsivamente
        visitAndCollectInodes(fs.getRootDirectory(), fs, inodesData, new HashMap<>());

        return new FileSystemState(
                fs.getNextAvailableId(),
                fs.getRootId(),
                fs.getCurrentDirectory().getId(),
                inodesData
        );
    }

    /**
     * Visita ricorsivamente tutti gli inode partendo da un nodo e li colleziona in inodesData.
     * Usa visited per evitare cicli (hard links).
     */
    private void visitAndCollectInodes(INode node, FileSystem fs, Map<Integer, INodeData> inodesData, Map<Integer, Boolean> visited) {
        if (node == null || visited.containsKey(node.getId())) {
            return;
        }

        visited.put(node.getId(), true);

        // Converti il nodo in INodeData
        INodeData nodeData = convertToINodeData(node, fs);
        inodesData.put(node.getId(), nodeData);

        // Se è una directory, visita ricorsivamente i figli
        if (node.getType() == NodeType.DIRECTORY) {
            DirectoryNode dir = (DirectoryNode) node;
            for (Integer childId : dir.getChildren().values()) {
                INode child = fs.getInode(childId);
                if (child != null) {
                    visitAndCollectInodes(child, fs, inodesData, visited);
                }
            }
        }
    }

    /**
     * Converte un INode business in INodeData (DTO).
     */
    private INodeData convertToINodeData(INode node, FileSystem fs) {
        String type = node.getType().name(); // "FILE", "DIRECTORY", "LINK"
        int linkCount = node.getLinkCount();
        Map<String, Integer> children = null;
        String targetPath = null;

        if (node.getType().equals(NodeType.DIRECTORY)) {
            DirectoryNode dir = (DirectoryNode) node;
            // Copia la mappa children (con anche "." e "..")
            children = new HashMap<>(dir.getChildren());

        } else if (node.getType().equals(NodeType.LINK)) {
            LinkNode link = (LinkNode) node;
            targetPath = link.getTargetPath();
        }

        return new INodeData(node.getId(), type, linkCount, children, targetPath);
    }

    /**
     * Ricostruisce il FileSystem business da un FileSystemState deserializzato.
     * Il FileSystem viene resettato e poi ripopolato con tutti gli inode.
     *
     * @param state Il FileSystemState caricato dal JSON
     * @param fs Il FileSystem business da ripopolare
     */
    public void fromState(FileSystemState state, FileSystem fs) {
        // Reset del filesystem
        fs.reset();

        // Ricostruisci tutti gli inode dalla tabella
        for (Map.Entry<Integer, INodeData> entry : state.getInodes().entrySet()) {
            int inodeId = entry.getKey();
            INodeData data = entry.getValue();

            INode node = createINodeFromData(data);
            fs.addInode(inodeId, node);

            // Ripristina il linkCount
            while (node.getLinkCount() < data.getLinkCount()) {
                node.incrementLinkCount();
            }
        }

        // Ricostruisci le relazioni children per le directory
        // (già incluse in INodeData, ma dobbiamo assicurarci che siano corrette)
        for (Map.Entry<Integer, INodeData> entry : state.getInodes().entrySet()) {
            INodeData data = entry.getValue();
            if ("DIRECTORY".equals(data.getType()) && data.getChildren() != null) {
                DirectoryNode dir = (DirectoryNode) fs.getInode(data.getId());
                // La mappa children è già stata copiata nel costruttore, ma per sicurezza
                // possiamo ricostruirla (anche se non necessario in questo caso)
            }
        }

        // Ripristina i metadati del filesystem
        fs.setNextAvailableId(state.getNextAvailableId());

        // Ripristina currentDirectory
        INode currentDir = fs.getInode(state.getCurrentDirectoryId());
        if (currentDir != null && currentDir.getType() == NodeType.DIRECTORY) {
            fs.setCurrentDirectory((DirectoryNode) currentDir);
        }
    }

    /**
     * Crea un INode business da un INodeData (DTO).
     */
    private INode createINodeFromData(INodeData data) {
        switch (data.getType()) {
            case "FILE":
                return new FileNode(data.getId());

            case "DIRECTORY":
                DirectoryNode dir = new DirectoryNode(data.getId());
                // Rimuovi il "." che viene aggiunto automaticamente dal costruttore
                // e sostituisci con i children dal JSON
                if (data.getChildren() != null) {
                    for (Map.Entry<String, Integer> child : data.getChildren().entrySet()) {
                        dir.addChild(child.getKey(), child.getValue());
                    }
                }
                return dir;

            case "LINK":
                return new LinkNode(data.getId(), data.getTargetPath());

            default:
                throw new IllegalArgumentException("Unknown node type: " + data.getType());
        }
    }
}
