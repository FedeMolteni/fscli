package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.backend.business.filesystem.INode;
import ch.supsi.fscli.backend.business.filesystem.LinkNode;
import ch.supsi.fscli.backend.business.filesystem.NodeType;
import com.google.inject.Inject;

/**
 * Implementation of the `ln` command supporting hard and symbolic links.
 * Usage: ln [-s] TARGET LINK_NAME
 */
public final class LnCommand implements ICommand {

    private String[] args;
    private final TranslationsController translationsController;

    @Inject
    public LnCommand(TranslationsController translationsController) {
        this.translationsController = translationsController;
    }

    @Override
    public String execute(FileSystem fs) {
        if (args == null || args.length == 0) {
            return getUsage();
        }

        boolean symbolic = false;
        int index = 0;

        if ("-s".equals(args[0])) {
            symbolic = true;
            index = 1;
        }

        if (args.length - index != 2) {
            return getUsage();
        }

        String targetRaw = args[index];
        String linkRaw = args[index + 1];

        // Resolve target for both hard and symbolic links (we require the target to exist)
        INode targetNode = fs.resolvePath(targetRaw);
        if (targetNode == null) {
            return String.format(translationsController.translate("command.ln.error.noSuchFileOrDirectory"), targetRaw);
        }

        FileSystem.ResolvedPath linkInfo = fs.resolveParentDirectory(linkRaw);
        if (linkInfo == null) {
            return String.format(translationsController.translate("command.ln.error.invalidPath"), linkRaw);
        }

        DirectoryNode linkParent = linkInfo.getParent();
        String linkName = linkInfo.getName();

        if (linkParent.getChildId(linkName) != null) {
            return String.format(translationsController.translate("command.ln.error.linkExists"), linkRaw);
        }

        if (symbolic) {
            fs.createLink(linkParent, linkName, targetRaw);
        } else {
            if (targetNode.getType() == NodeType.DIRECTORY) {
                return String.format(translationsController.translate("command.ln.error.hardLinkDirectory"), targetRaw);
            }
            fs.linkNode(linkParent, linkName, targetNode);
        }

        return "";
    }

    @Override
    public void setArgs(String[] args) {
        this.args = args;
    }

    @Override
    public String getSynopsis() {
        return translationsController.translate("command.ln.synopsis");
    }

    @Override
    public String getUsage() {
        return translationsController.translate("command.usage.prefix") + " " + getSynopsis();
    }
}
