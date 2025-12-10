package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.backend.business.filesystem.INode;
import java.util.List;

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
            List<FileSystem.PathMatch> matches = fs.resolvePathWithWildcards(rawPath);
            if (matches.isEmpty()) {
                out.append(String.format(translationsController.translate("command.rmdir.error.noSuchFileOrDirectory"), rawPath));
                out.append("\n");
                continue;
            }

            for (FileSystem.PathMatch match : matches) {
                INode target = match.getNode();
                String displayName = match.getMatchedPath();

                if (!(target instanceof DirectoryNode)) {
                    out.append(String.format(translationsController.translate("command.rmdir.error.notADirectory"), displayName));
                    out.append("\n");
                    continue;
                }

                DirectoryNode dir = (DirectoryNode) target;
                if (!isDirectoryEmpty(dir)) {
                    out.append(String.format(translationsController.translate("command.rmdir.error.directoryNotEmpty"), displayName));
                    out.append("\n");
                    continue;
                }

                DirectoryNode parent = match.getParent();
                String dirName = match.getName();
                if (parent == null || dirName == null) {
                    out.append(String.format(translationsController.translate("command.rmdir.error.noSuchFileOrDirectory"), displayName));
                    out.append("\n");
                    continue;
                }

                Integer childId = parent.getChildId(dirName);
                if (childId == null) {
                    out.append(String.format(translationsController.translate("command.rmdir.error.noSuchFileOrDirectory"), displayName));
                    out.append("\n");
                    continue;
                }

                fs.unlinkNode(parent, dirName);
            }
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
