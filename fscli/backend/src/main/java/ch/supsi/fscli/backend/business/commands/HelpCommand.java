package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.business.filesystem.FileSystem;

import java.util.Map;

public final class HelpCommand implements ICommand {

    private String[] args;

    @Override
    public String execute(FileSystem fs) {
        if (args != null && args.length > 0) {
            return getUsage();
        }

        StringBuilder out = new StringBuilder();
        Map<String, Class<? extends ICommand>> available = CommandModel.getInstance().getCommands();

        available.keySet().stream()
                .sorted()
                .forEach(alias -> {
                    Class<? extends ICommand> clazz = available.get(alias);
                    try {
                        ICommand cmd = clazz.newInstance();
                        out.append(cmd.getSynopsis()).append("\n");
                    } catch (InstantiationException | IllegalAccessException e) {
                        out.append(alias).append(" - unavailable\n");
                    }
                });

        return out.toString().trim();
    }

    @Override
    public void setArgs(String[] args) {
        this.args = args;
    }

    @Override
    public String getSynopsis() {
        return "help - show a list of the available commands, with their synopsis";
    }
}
