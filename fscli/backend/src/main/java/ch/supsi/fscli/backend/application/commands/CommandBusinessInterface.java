package ch.supsi.fscli.backend.application.commands;

import ch.supsi.fscli.backend.business.commands.ICommand;

public interface CommandBusinessInterface {

    /**
     * When a new command is developed, we want to add it to a Map so that the CommandController knows how to create a new command of that type, from a specific alias
     * @param alias - the short name for the command, such as "ls", "mkdir" or "cd"
     * @param c - the class that contains the logic for the command
     * @return true when the command was successfully added
     */
    boolean declareNewCommand(String alias, Class<? extends ICommand> c);

    /**
     * Checks the Map and return a new instance of the command specified by the alias param
     * @param alias - the short name for the command
     * @param args - the parameters for the command
     * @return the command instance, null if no command with the specified alias was found
     */
    ICommand createCommand(String alias, String[] args);

}
