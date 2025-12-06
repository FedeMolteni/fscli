package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.backend.business.filesystem.INode;

/**
 * Implementation of the 'cd' command.
 * Changes the current working directory.
 */
public final class ChangeDirectoryCommand implements ICommand {

    private String[] args;

    @Override
    public String execute(FileSystem fs) {
        if (args == null || args.length == 0) {
            return getUsage();
        }

        if (args.length > 1) {
            return getUsage();
        }

        String rawPath = args[0];
        INode node = fs.resolvePath(rawPath);

        if (node == null) {
            return String.format("cd: %s: No such file or directory", rawPath);
        }

        if (!(node instanceof DirectoryNode)) {
            return String.format("cd: %s: Not a directory", rawPath);
        }

        fs.setCurrentDirectory((DirectoryNode) node);
        return "";
    }

    @Override
    public void setArgs(String[] args) {
        this.args = args;
    }

    @Override
    public String getSynopsis() {
        return "cd <path> - change the current directory";
    }
}
