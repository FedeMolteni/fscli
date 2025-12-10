package ch.supsi.fscli.backend.business.filesystem;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages the inode table and inode lifecycle.
 *
 * Responsibilities:
 * - Store and retrieve inodes by ID
 * - Track inode lifecycle (creation, removal)
 * - Delegate ID generation to IdGenerator
 *
 * SOLID: Single Responsibility - inode storage and lifecycle management
 */
public class InodeManager {
    private final Map<Integer, INode> inodes;
    private final IdGenerator idGenerator;

    public InodeManager() {
        this.inodes = new HashMap<>();
        this.idGenerator = new IdGenerator();
    }

    /**
     * Constructor for dependency injection (testing).
     *
     * @param idGenerator the ID generator to use
     */
    public InodeManager(IdGenerator idGenerator) {
        this.inodes = new HashMap<>();
        this.idGenerator = idGenerator;
    }

    /**
     * Retrieves an inode by its ID.
     *
     * @param id the inode ID
     * @return the inode, or null if not found
     */
    public INode getInode(int id) {
        return inodes.get(id);
    }

    /**
     * Adds an inode to the table with a specific ID.
     * Used primarily for loading from persistence.
     *
     * @param id the inode ID
     * @param node the inode to add
     */
    public void addInode(int id, INode node) {
        inodes.put(id, node);
    }

    /**
     * Adds a new inode to the table, generating a new ID.
     *
     * @param node the inode to add
     * @return the generated ID
     */
    public int addInodeWithGeneratedId(INode node) {
        int id = idGenerator.generateId();
        inodes.put(id, node);
        return id;
    }

    /**
     * Removes an inode from the table.
     *
     * @param id the inode ID to remove
     */
    public void removeInode(int id) {
        inodes.remove(id);
    }

    /**
     * Generates a new unique ID without adding an inode.
     *
     * @return a unique ID
     */
    public int generateId() {
        return idGenerator.generateId();
    }

    /**
     * Checks if an inode exists.
     *
     * @param id the inode ID
     * @return true if the inode exists
     */
    public boolean hasInode(int id) {
        return inodes.containsKey(id);
    }

    /**
     * Clears all inodes from the table.
     */
    public void clear() {
        inodes.clear();
        idGenerator.reset();
    }

    /**
     * Gets the ID generator (for persistence operations).
     *
     * @return the ID generator
     */
    public IdGenerator getIdGenerator() {
        return idGenerator;
    }

    /**
     * Gets the number of inodes in the table.
     *
     * @return the count of inodes
     */
    public int getInodeCount() {
        return inodes.size();
    }
}
