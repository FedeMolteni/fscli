package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;

/**
 * Implementation of the 'mkdir' command.
 * Creates new directories within the file system.
 */
public final class MakeDirectoryCommand implements ICommand {

    private String[] args;
    private final TranslationsController translationsController;

    // Costruttore pubblico - usato in produzione
    public MakeDirectoryCommand() {
        this(TranslationsController.getInstance());
    }

    // Costruttore package-private - usato nei test per dependency injection
    MakeDirectoryCommand(TranslationsController translationsController) {
        this.translationsController = translationsController;
    }

    /**
     * Executes the mkdir command.
     * It processes each argument as a path to a new directory to be created.
     *
     * @param fs The file system instance.
     * @return An empty string on success, or accumulated error messages if specific operations fail.
     */
    @Override
    public String execute(FileSystem fs) {

        // Validate that arguments are provided
        if (args == null || args.length == 0) {
            return getUsage();
        }

        StringBuilder out = new StringBuilder();

        for (String rawPath : args) {
            // Resolve the parent directory and the specific name for the new folder
            FileSystem.ResolvedPath rp = fs.resolveParentDirectory(rawPath);

            // If the parent path is invalid (e.g., intermediate directories don't exist), report error
            if (rp == null) {
                out.append(String.format(translationsController.translate("command.mkdir.error.noSuchFileOrDirectory"), rawPath));
                out.append("\n");
                continue;
            }

            DirectoryNode parent = rp.getParent();
            String dirName = rp.getName();

            // Check if the name already exists in the parent directory
            if (parent.getChildId(dirName) != null) {
                out.append(String.format(translationsController.translate("command.mkdir.error.fileExists"), rawPath));
                out.append("\n");
                continue;
            }

            // Perform the creation in the file system
            fs.createDirectory(parent, dirName);
        }

        return out.toString();
    }

    /**
     * Sets the arguments for the command.
     * Expects an array of paths where directories should be created.
     *
     * @param args Array of path strings.
     */
    @Override
    public void setArgs(String[] args) {
        if (args != null && args.length > 0) {
            this.args = args;
        }
    }

    @Override
    public String getSynopsis() {
        return translationsController.translate("command.mkdir.synopsis");
    }

    @Override
    public String getUsage() {
        return translationsController.translate("command.usage.prefix") + " " + getSynopsis();
    }
}
