package ch.supsi.fscli.backend.application.commands;

/**
 * Interface for command processing operations.
 */
public interface CommandControllerInterface {

    /**
     * Processes a command string.
     *
     * @param in the command string to process
     * @return the output of the command execution
     */
    String processCommand(String in);
}
