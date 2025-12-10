package ch.supsi.fscli.backend.business.filesystem;

/**
 * Strategy interface for wildcard pattern matching.
 *
 * Allows different wildcard matching strategies to be used interchangeably.
 * This follows the Open/Closed Principle: new patterns can be added by creating
 * new implementations without modifying existing code.
 *
 * SOLID:
 * - Interface Segregation: Single focused interface
 * - Open/Closed: Extensible without modification
 * - Strategy Pattern: Interchangeable algorithms
 */
public interface WildcardMatcher {

    /**
     * Checks if a filename matches a wildcard pattern.
     *
     * @param pattern the wildcard pattern (e.g., "*", "*.txt", "file?.doc")
     * @param filename the filename to match against
     * @return true if the filename matches the pattern
     */
    boolean matches(String pattern, String filename);

    /**
     * Checks if a pattern contains wildcard characters.
     *
     * @param pattern the pattern to check
     * @return true if the pattern contains wildcards
     */
    boolean hasWildcards(String pattern);
}
