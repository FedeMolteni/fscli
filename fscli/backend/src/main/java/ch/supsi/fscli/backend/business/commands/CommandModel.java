package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.commands.CommandBusinessInterface;

import java.util.HashMap;
import java.util.Map;

public final class CommandModel implements CommandBusinessInterface {

    private static CommandModel myself;

    private final Map<String, Class<? extends ICommand>> commands;

    private CommandModel() {
        commands = new HashMap<>();
    }

    public static CommandModel getInstance() {
        if (myself == null) {
            myself = new CommandModel();
        }

        return myself;
    }

    @Override
    public boolean declareNewCommand(String alias, Class<? extends ICommand> c) {
        if (alias == null || alias.isEmpty() || c == null)
            return false;

        commands.put(alias.trim(), c);

        return true;
    }

    @Override
    public ICommand createCommand(String alias, String[] args) {
        if (alias == null || alias.isEmpty())
            return null;

        try {
            ICommand cmd = commands.get(alias).newInstance();
            cmd.setArgs(args);
            return cmd;
        } catch (InstantiationException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}
