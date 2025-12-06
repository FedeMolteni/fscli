package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.commands.CommandBusinessInterface;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;

public final class HelloCommand implements ICommand {

    private String[] args;

    private final CommandBusinessInterface commandModel;

    public HelloCommand() {
        commandModel = CommandModel.getInstance();
    }

    @Override
    public String execute(FileSystem fs) {
        if (args != null && args.length > 0) {
            return getUsage();
        }
        return "Hello World!";
    }

    @Override
    public void setArgs(String[] args) {
        this.args = args;
    }

    @Override
    public String getSynopsis() {
        return "hello - print a greeting";
    }

}
