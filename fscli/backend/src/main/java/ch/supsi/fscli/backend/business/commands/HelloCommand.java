package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.business.filesystem.FileSystem;

public final class HelloCommand implements ICommand {
    @Override
    public String execute(FileSystem fs) {
        return "";
    }

    @Override
    public void setArgs(String[] args) {

    }
}
