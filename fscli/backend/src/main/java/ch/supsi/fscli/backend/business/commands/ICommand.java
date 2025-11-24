package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.commands.CommandBusinessInterface;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;

public interface ICommand {
    /**
     * Run the command's logic on the specified FileSystem instance
     * @return the output of the command
     */
    String execute(FileSystem fs);

    /**
     * Set the arguments of the command
     * @param args - the arguments of the command
     */
    void setArgs(String[] args);

}
