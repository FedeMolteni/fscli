package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.commands.CommandBusinessInterface;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class CommandModel implements CommandBusinessInterface {

    private static CommandModel myself;

    private final Map<String, Class<? extends ICommand>> commands;

    private CommandModel() {
        commands = new HashMap<>();

        // Commands declarations here
        commands.put("hello", HelloCommand.class);
        commands.put("mkdir", MakeDirectoryCommand.class);
        commands.put("ls", ListCommand.class);
        commands.put("pwd", PrintWorkingDirectoryCommand.class);
        commands.put("cd", ChangeDirectoryCommand.class);
        commands.put("touch", TouchCommand.class);
        commands.put("clear", ClearCommand.class);
        commands.put("help", HelpCommand.class);
        commands.put("mv", MoveCommand.class);
        commands.put("rmdir", RemoveDirectoryCommand.class);
        commands.put("rm", RemoveCommand.class);
        commands.put("ln", LnCommand.class);
    }

    public static CommandModel getInstance() {
        if (myself == null) {
            myself = new CommandModel();
        }

        return myself;
    }

    @Override
    public ICommand createCommand(String alias, String[] args) {
        if (alias == null || alias.isEmpty() || commands.get(alias) == null)
            return null;

        try {
            ICommand cmd = commands.get(alias).newInstance();
            cmd.setArgs(args);
            return cmd;
        } catch (InstantiationException | IllegalAccessException e) {
            return null;
        }
    }

    public Map<String, Class<? extends ICommand>> getCommands() {
        return Collections.unmodifiableMap(commands);
    }
}
