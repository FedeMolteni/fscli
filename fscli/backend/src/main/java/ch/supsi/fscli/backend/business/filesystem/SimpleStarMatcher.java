package ch.supsi.fscli.backend.business.filesystem;

/**
 * Simple wildcard matcher that only supports "*" as a complete segment.
 *
 * This is the original behavior: patterns like "*.txt" are NOT supported.
 * Only "*" by itself matches all filenames.
 *
 * Examples:
 * - "*" matches everything
 * - "*.txt" does NOT match (contains * but not complete segment)
 * - "file*" does NOT match
 *
 * SOLID: Single Responsibility - simple star matching logic
 */
public class SimpleStarMatcher implements WildcardMatcher {

    @Override
    public boolean matches(String pattern, String filename) {
        // Only exact "*" matches all filenames
        if ("*".equals(pattern)) {
            return true;
        }

        // If pattern contains * but isn't exactly "*", it doesn't match
        if (pattern.contains("*")) {
            return false;
        }

        // No wildcard: exact match required
        return pattern.equals(filename);
    }

    @Override
    public boolean hasWildcards(String pattern) {
        return pattern != null && pattern.contains("*");
    }
}
