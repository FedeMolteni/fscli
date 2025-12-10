package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.backend.business.filesystem.INode;

/**
 * Implementation of the 'rmdir' command.
 * Removes empty directories from the file system.
 */
public final class RemoveDirectoryCommand implements ICommand {

    private String[] args;
    private final TranslationsController translationsController;

    // Public constructor - used in production
    public RemoveDirectoryCommand() {
        this(TranslationsController.getInstance());
    }

    // Package-private constructor - used in tests for dependency injection
    RemoveDirectoryCommand(TranslationsController translationsController) {
        this.translationsController = translationsController;
    }

    @Override
    public String execute(FileSystem fs) {
        if (args == null || args.length == 0) {
            return getUsage();
        }

        StringBuilder out = new StringBuilder();

        for (String rawPath : args) {
            INode target = fs.resolvePath(rawPath);

            if (target == null) {
                out.append(String.format(translationsController.translate("command.rmdir.error.noSuchFileOrDirectory"), rawPath));
                out.append("\n");
                continue;
            }

            if (!(target instanceof DirectoryNode)) {
                out.append(String.format(translationsController.translate("command.rmdir.error.notADirectory"), rawPath));
                out.append("\n");
                continue;
            }

            DirectoryNode dir = (DirectoryNode) target;
            if (!isDirectoryEmpty(dir)) {
                out.append(String.format(translationsController.translate("command.rmdir.error.directoryNotEmpty"), rawPath));
                out.append("\n");
                continue;
            }

            FileSystem.ResolvedPath rp = fs.resolveParentDirectory(rawPath);
            if (rp == null) {
                out.append(String.format(translationsController.translate("command.rmdir.error.noSuchFileOrDirectory"), rawPath));
                out.append("\n");
                continue;
            }

            DirectoryNode parent = rp.getParent();
            String dirName = rp.getName();

            Integer childId = parent.getChildId(dirName);
            if (childId == null) {
                out.append(String.format(translationsController.translate("command.rmdir.error.noSuchFileOrDirectory"), rawPath));
                out.append("\n");
                continue;
            }

            fs.unlinkNode(parent, dirName);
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
        return translationsController.translate("command.rmdir.synopsis");
    }

    @Override
    public String getUsage() {
        return translationsController.translate("command.usage.prefix") + " " + getSynopsis();
    }

    private boolean isDirectoryEmpty(DirectoryNode dir) {
        for (String childName : dir.getChildren().keySet()) {
            if (!".".equals(childName) && !"..".equals(childName)) {
                return false;
            }
        }
        return true;
    }
}
