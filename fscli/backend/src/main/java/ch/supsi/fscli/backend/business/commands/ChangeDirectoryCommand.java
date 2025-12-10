package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.backend.business.filesystem.INode;

/**
 * Implementation of the 'cd' command.
 * Changes the current working directory.
 */
public final class ChangeDirectoryCommand implements ICommand {

    private String[] args;
    private final TranslationsController translationsController;

    // Costruttore pubblico - usato in produzione
    public ChangeDirectoryCommand() {
        this(TranslationsController.getInstance());
    }

    // Costruttore package-private - usato nei test per dependency injection
    ChangeDirectoryCommand(TranslationsController translationsController) {
        this.translationsController = translationsController;
    }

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
            return String.format(translationsController.translate("command.cd.error.noSuchFileOrDirectory"), rawPath);
        }

        if (!(node instanceof DirectoryNode)) {
            return String.format(translationsController.translate("command.cd.error.notADirectory"), rawPath);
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
        return translationsController.translate("command.cd.synopsis");
    }

    @Override
    public String getUsage() {
        return translationsController.translate("command.usage.prefix") + " " + getSynopsis();
    }
}
