package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;

public class MkdirCommand implements ICommand {
    private String[] args;

    @Override
    public String execute(FileSystem fs) {
        if (args == null || args.length == 0) {
            return "Error: missing directory name";
        }

        DirectoryNode current = fs.getCurrentDirectory();
        StringBuilder out = new StringBuilder();

        // Check if directory already exists
        for (String dirName : args) {
            if (current.getChildren().get(dirName) != null) {
                out.append(String.format("mkdir: cannot create directory ‘%s’: File exists\n", dirName));
                continue;
            }

            fs.createDirectory(current, dirName);
        }

        return out.toString();
    }

    @Override
    public void setArgs(String[] args) {
        if (args != null && args.length > 0) {
            this.args = args;
        }
    }
}