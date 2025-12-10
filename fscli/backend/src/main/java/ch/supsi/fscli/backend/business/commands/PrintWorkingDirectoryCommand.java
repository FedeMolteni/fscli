package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.backend.business.filesystem.INode;

import java.util.Map;

/**
 * Implementation of the 'pwd' command.
 * Prints the absolute path of the current working directory.
 */
public final class PrintWorkingDirectoryCommand implements ICommand {

    private String[] args;
    private final TranslationsController translationsController;

    // Costruttore pubblico - usato in produzione
    public PrintWorkingDirectoryCommand() {
        this(TranslationsController.getInstance());
    }

    // Costruttore package-private - usato nei test per dependency injection
    PrintWorkingDirectoryCommand(TranslationsController translationsController) {
        this.translationsController = translationsController;
    }

    @Override
    public String execute(FileSystem fs) {
        if (args != null && args.length > 0) {
            return getUsage();
        }

        DirectoryNode current = fs.getCurrentDirectory();

        // Root directory special case: it points to itself with ".."
        if (isRoot(current)) {
            return "/";
        }

        StringBuilder path = new StringBuilder();
        DirectoryNode cursor = current;

        // Walk up through ".." links until reaching root, prepending each directory name
        while (!isRoot(cursor)) {
            Integer parentId = cursor.getChildId("..");
            if (parentId == null) {
                // Unexpected structure: fallback to "/" to avoid null dereference
                return "/";
            }

            INode parentNode = fs.getInode(parentId);
            if (!(parentNode instanceof DirectoryNode)) {
                return "/";
            }
            DirectoryNode parent = (DirectoryNode) parentNode;

            String nameInParent = findNameInParent(parent, cursor.getId());
            path.insert(0, "/" + nameInParent);

            cursor = parent;
        }

        return path.isEmpty() ? "/" : path.toString();
    }

    @Override
    public void setArgs(String[] args) {
        this.args = args;
    }

    @Override
    public String getSynopsis() {
        return translationsController.translate("command.pwd.synopsis");
    }

    @Override
    public String getUsage() {
        return translationsController.translate("command.usage.prefix") + " " + getSynopsis();
    }

    private boolean isRoot(DirectoryNode node) {
        Integer parentId = node.getChildId("..");
        return parentId != null && parentId.equals(node.getId());
    }

    private String findNameInParent(DirectoryNode parent, int childId) {
        for (Map.Entry<String, Integer> entry : parent.getChildren().entrySet()) {
            String name = entry.getKey();
            if (".".equals(name) || "..".equals(name)) {
                continue;
            }
            if (entry.getValue() == childId) {
                return name;
            }
        }
        return "";
    }
}
