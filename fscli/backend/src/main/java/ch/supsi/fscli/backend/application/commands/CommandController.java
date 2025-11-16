package ch.supsi.fscli.backend.application.commands;

import ch.supsi.fscli.backend.business.commands.CommandModel;
import ch.supsi.fscli.backend.business.commands.ICommand;

public final class CommandController {

    private static CommandController myself;

    private CommandBusinessInterface commandModel;

    private CommandController() {
        commandModel = CommandModel.getInstance();
    }

    public static CommandController getInstance() {
        if (myself == null) {
            myself = new CommandController();
        }

        return myself;
    }

    /**
     * Creates and execute the command specified in the input string
     * @param in - the string to be interpreted as a command
     * @return the output of the command
     */
    public String processCommand(String in) {
        parse(in);
        ICommand cmd = interpret(in);
        return /* cmd.execute(); */ "";
    }

    private String parse(String s) {
        return "";
    }

    private ICommand interpret(String s) /*  throws CommandNotFoundException */ {
        return null;
    }

}
