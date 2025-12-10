package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.commands.CommandBusinessInterface;
import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;

public interface ICommand {

    String CLEAR_OUTPUT_TOKEN = "__CLEAR_OUTPUT__";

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
     * @return usage line prefixed with "usage: "
     */
    default String getUsage() {
        TranslationsController translationsController = TranslationsController.getInstance();
        return translationsController.translate("command.usage.prefix") + " " + getSynopsis();
    }

}
