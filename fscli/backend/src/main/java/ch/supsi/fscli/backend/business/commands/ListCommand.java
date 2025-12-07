package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.backend.business.filesystem.INode;

/**
 * Implementation of the 'ls' command.
 * Lists the contents of the current directory or specific directories provided as arguments.
 */
public final class ListCommand implements ICommand {

    private String[] args;
    private final TranslationsController translationsController;

    // Costruttore pubblico - usato in produzione
    public ListCommand() {
        this(TranslationsController.getInstance());
    }

    // Costruttore package-private - usato nei test per dependency injection
    ListCommand(TranslationsController translationsController) {
        this.translationsController = translationsController;
    }

    /**
     * Executes the ls command.
     *
     * @param fs The file system instance.
     * @return A string containing the listing of files/directories or error messages.
     */
    @Override
    public String execute(FileSystem fs) {

        final StringBuilder out = new StringBuilder();

        // Default behavior: list the current directory if no arguments are provided
        if (args == null || args.length == 0) {
            appendChildren(fs.getCurrentDirectory(), out, fs);
        } else {
            // Iterate over specific paths provided as arguments
            for (String rawPath : args) {

                // Resolve the path. Note: Currently casting directly to DirectoryNode.
                // If the path points to a file, this would throw a ClassCastException in a real scenario
                // unless handled. Ideally, 'ls' on a file should just print the filename.
                INode node = fs.resolvePath(rawPath);

                // Check if the path exists and is a directory
                if (!(node instanceof DirectoryNode)) {
                    // If it's null (does not exist) or not a directory (handling as error for now)
                    if (node == null) {
                        out.append(String.format(translationsController.translate("command.ls.error.cannotAccess"), rawPath));
                        out.append("\n");
                    } else {
                        // Optional: Handle file listing here if needed, currently treating as error/unhandled
                        out.append(String.format(translationsController.translate("command.ls.error.notADirectory"), rawPath));
                        out.append("\n");
                    }
                    continue;
                }

                DirectoryNode dir = (DirectoryNode) node;

                // If multiple directories are listed, it's common practice to print the directory name headers,
                // but here we simply append the children.
                appendChildren(dir, out, fs);
            }
        }

        return out.toString();
    }

    /**
     * Helper method to append the names of the children of a directory to the output.
     * It filters out the current (".") and parent ("..") directory references.
     *
     * @param dir The directory to list.
     * @param sb  The StringBuilder to append results to.
     */
    private void appendChildren(DirectoryNode dir, final StringBuilder sb, FileSystem fs) {
        dir.getChildren().keySet().stream()
                .filter(s -> !s.equals("."))  // Exclude current directory reference
                .filter(s -> !s.equals("..")) // Exclude parent directory reference
                .sorted()                     // Sort filenames alphabetically
                .forEach(filename -> {
                    Integer childId = dir.getChildId(filename);
                    INode child = childId != null ? fs.getInode(childId) : null;
                    String suffix = (child instanceof DirectoryNode) ? "/" : "";
                    sb.append(filename).append(suffix).append(" ");
                });
    }

    /**
     * Sets the arguments for the command.
     *
     * @param args The command line arguments (paths).
     */
    @Override
    public void setArgs(String[] args) {
        if (args != null && args.length > 0) {
            this.args = args;
        }
    }

    @Override
    public String getSynopsis() {
        return translationsController.translate("command.ls.synopsis");
    }

    @Override
    public String getUsage() {
        return translationsController.translate("command.usage.prefix") + " " + getSynopsis();
    }
}
