package ch.supsi.fscli.backend.application.commands;

import ch.supsi.fscli.backend.business.commands.CommandModel;
import ch.supsi.fscli.backend.business.commands.ICommand;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;

import java.util.Arrays;

public final class CommandController {

    private static CommandController myself;

    private final FileSystem fileSystem;

    private final CommandBusinessInterface commandModel;

    private CommandController() {
        commandModel = CommandModel.getInstance();
        fileSystem = FileSystem.getInstance();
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
        if (in == null || in.isEmpty()) {
            return null;
        }

        ICommand cmd = interpret(in);
        if (cmd == null) {
            return in.split(" ")[0] + ": command not found";
        }

        return cmd.execute(fileSystem);
    }

    private ICommand interpret(String s) /*  throws CommandNotFoundException */ {
        if (s == null || s.isEmpty()) {
            return null;
        }

        String[] in = s.split(" ");
        return commandModel.createCommand(in[0], Arrays.copyOfRange(in, 1, in.length));
    }

}
