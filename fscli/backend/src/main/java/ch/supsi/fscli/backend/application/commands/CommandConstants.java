package ch.supsi.fscli.backend.application.commands;

/**
 * Constants related to command execution.
 * This class provides constants that can be used by both the backend and frontend
 * without creating direct dependencies on the business layer.
 */
public final class CommandConstants {

    private CommandConstants() {
        // Private constructor to prevent instantiation
    }

    /**
     * Special token used by the clear command to signal that the output should be cleared
     * instead of displaying normal output.
     */
    public static final String CLEAR_OUTPUT_TOKEN = "__CLEAR_OUTPUT__";
}
