package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.commands.CommandConstants;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;

public interface ICommand {

    String CLEAR_OUTPUT_TOKEN = CommandConstants.CLEAR_OUTPUT_TOKEN;

    /**
     * Run the command's logic on the specified FileSystem instance
     * @return the output of the command
     */
    String execute(FileSystem fs);

    /**
     * Set the arguments of the command
     * @param args - the arguments of the command
     */
    void setArgs(String[] args);

    /**
     * Get a short description of how to use the command.
     * @return the command synopsis
     */
    String getSynopsis();

    /**
     * Get a formatted usage string for the command.
     * Each implementation should provide its own usage string using injected TranslationsController.
     * @return usage line prefixed with "usage: "
     */
    String getUsage();

}
