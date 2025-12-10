package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.backend.business.filesystem.INode;
import ch.supsi.fscli.backend.business.filesystem.NodeType;

import java.util.List;

/**
 * Implementation of the 'rm' command.
 * Removes files from the file system.
 */
public final class RemoveCommand implements ICommand {

    private String[] args;
    private final TranslationsController translationsController;

    // Public constructor - used in production
    public RemoveCommand() {
        this(TranslationsController.getInstance());
    }

    // Package-private constructor - used in tests for dependency injection
    RemoveCommand(TranslationsController translationsController) {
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
                out.append(String.format(translationsController.translate("command.rm.error.noSuchFileOrDirectory"), rawPath));
                out.append("\n");
                continue;
            }

            for (FileSystem.PathMatch match : matches) {
                INode target = match.getNode();
                String displayName = match.getMatchedPath();

                if (target.getType().equals(NodeType.DIRECTORY)) {
                    out.append(String.format(translationsController.translate("command.rm.error.isADirectory"), displayName));
                    out.append("\n");
                    continue;
                }

                DirectoryNode parent = match.getParent();
                String fileName = match.getName();
                if (parent == null || fileName == null) {
                    out.append(String.format(translationsController.translate("command.rm.error.noSuchFileOrDirectory"), displayName));
                    out.append("\n");
                    continue;
                }

                Integer childId = parent.getChildId(fileName);
                if (childId == null) {
                    out.append(String.format(translationsController.translate("command.rm.error.noSuchFileOrDirectory"), displayName));
                    out.append("\n");
                    continue;
                }

                fs.unlinkNode(parent, fileName);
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
        return translationsController.translate("command.rm.synopsis");
    }

    @Override
    public String getUsage() {
        return translationsController.translate("command.usage.prefix") + " " + getSynopsis();
    }
}
