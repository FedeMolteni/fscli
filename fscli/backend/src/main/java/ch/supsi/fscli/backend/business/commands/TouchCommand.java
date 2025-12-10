package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;

/**
 * Implementation of the 'touch' command.
 * Creates empty files if they do not exist.
 */
public final class TouchCommand implements ICommand {

    private String[] args;
    private final TranslationsController translationsController;

    // Costruttore pubblico - usato in produzione
    public TouchCommand() {
        this(TranslationsController.getInstance());
    }

    // Costruttore package-private - usato nei test per dependency injection
    TouchCommand(TranslationsController translationsController) {
        this.translationsController = translationsController;
    }

    @Override
    public String execute(FileSystem fs) {
        if (args == null || args.length == 0) {
            return getUsage();
        }

        StringBuilder out = new StringBuilder();

        for (String rawPath : args) {
            FileSystem.ResolvedPath rp = fs.resolveParentDirectory(rawPath);

            if (rp == null) {
                out.append(String.format(translationsController.translate("command.touch.error.noSuchFileOrDirectory"), rawPath));
                out.append("\n");
                continue;
            }

            DirectoryNode parent = rp.getParent();
            String fileName = rp.getName();

            // If the entry already exists, touch is a no-op in this simplified filesystem
            if (parent.getChildId(fileName) != null) {
                continue;
            }

            fs.createFile(parent, fileName);
        }

        return out.toString();
    }

    @Override
    public void setArgs(String[] args) {
        if (args != null && args.length > 0) {
            this.args = args;
        }
    }

    @Override
    public String getSynopsis() {
        return translationsController.translate("command.touch.synopsis");
    }

    @Override
    public String getUsage() {
        return translationsController.translate("command.usage.prefix") + " " + getSynopsis();
    }
}
