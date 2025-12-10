package ch.supsi.fscli.backend.business.filesystem;

/**
 * Generates unique monotonically increasing IDs for inodes.
 *
 * Responsibilities:
 * - Generate unique sequential IDs
 * - Track next available ID
 * - Support persistence (get/set next ID)
 *
 * SOLID: Single Responsibility - only ID generation
 */
public class IdGenerator {
    private int nextAvailableId;

    public IdGenerator() {
        this.nextAvailableId = 0;
    }

    /**
     * Generates the next unique ID.
     *
     * @return a unique integer ID
     */
    public int generateId() {
        return nextAvailableId++;
    }

    /**
     * Gets the next available ID without incrementing.
     * Used for persistence/loading operations.
     *
     * @return the next ID that would be generated
     */
    public int getNextAvailableId() {
        return nextAvailableId;
    }

    /**
     * Sets the next available ID.
     * Used when loading a filesystem from persistence.
     *
     * @param nextId the next ID to use
     */
    public void setNextAvailableId(int nextId) {
        this.nextAvailableId = nextId;
    }

    /**
     * Resets the ID generator to initial state.
     */
    public void reset() {
        this.nextAvailableId = 0;
    }
}
