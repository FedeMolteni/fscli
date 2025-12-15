package ch.supsi.fscli.backend.application.commands;

import ch.supsi.fscli.backend.business.commands.ICommand;

import java.util.Map;

public interface CommandBusinessInterface {

    /**
     * Checks the Map and return a new instance of the command specified by the alias param
     * @param alias - the short name for the command
     * @param args - the parameters for the command
     * @return the command instance, null if no command with the specified alias was found
     */
    ICommand createCommand(String alias, String[] args);

    /**
     * Returns the map of available commands
     * @return an unmodifiable map of command aliases to command classes
     */
    Map<String, Class<? extends ICommand>> getCommands();

}
