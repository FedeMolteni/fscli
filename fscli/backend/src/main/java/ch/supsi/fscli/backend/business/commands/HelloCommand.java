package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.commands.CommandBusinessInterface;
import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;

public final class HelloCommand implements ICommand {

    private String[] args;

    private final CommandBusinessInterface commandModel;
    private final TranslationsController translationsController;

    public HelloCommand() {
        commandModel = CommandModel.getInstance();
        translationsController = TranslationsController.getInstance();
    }

    @Override
    public String execute(FileSystem fs) {
        if (args != null && args.length > 0) {
            return getUsage();
        }
        return translationsController.translate("command.hello.message");
    }

    @Override
    public void setArgs(String[] args) {
        this.args = args;
    }

    @Override
    public String getSynopsis() {
        return translationsController.translate("command.hello.synopsis");
    }

}
