package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.commands.CommandBusinessInterface;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;

public final class HelloCommand implements ICommand {

    private final CommandBusinessInterface commandModel;

    public HelloCommand() {
        commandModel = CommandModel.getInstance();
        declare(commandModel, "hello", this.getClass());
    }

    @Override
    public String execute(FileSystem fs) {
        return "Hello World!";
    }

    @Override
    public void setArgs(String[] args) {
        // No arguments needed to run this command
        return;
    }

}
