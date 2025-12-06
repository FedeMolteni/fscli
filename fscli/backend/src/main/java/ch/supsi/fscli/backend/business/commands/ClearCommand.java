package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.business.filesystem.FileSystem;

public final class ClearCommand implements ICommand {

    private String[] args;

    @Override
    public String execute(FileSystem fs) {
        if (args != null && args.length > 0) {
            return getUsage();
        }
        // Signal to the frontend to clear the output area
        return CLEAR_OUTPUT_TOKEN;
    }

    @Override
    public void setArgs(String[] args) {
        this.args = args;
    }

    @Override
    public String getSynopsis() {
        return "clear - clear the output area";
    }
}
