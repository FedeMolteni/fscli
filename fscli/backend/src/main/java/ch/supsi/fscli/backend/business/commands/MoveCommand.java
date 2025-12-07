package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.backend.business.filesystem.INode;

public final class MoveCommand implements ICommand {

    private String[] args;
    private final TranslationsController translationsController;

    // Costruttore pubblico - usato in produzione
    public MoveCommand() {
        this(TranslationsController.getInstance());
    }

    // Costruttore package-private - usato nei test per dependency injection
    MoveCommand(TranslationsController translationsController) {
        this.translationsController = translationsController;
    }

    @Override
    public String execute(FileSystem fs) {
        if (args == null || args.length != 2) {
            return getUsage();
        }

        String sourceRaw = args[0];
        String destRaw = args[1];

        INode sourceNode = fs.resolvePath(sourceRaw);
        if (sourceNode == null) {
            return String.format(translationsController.translate("command.mv.error.cannotStat"), sourceRaw);
        }

        FileSystem.ResolvedPath sourceInfo = fs.resolveParentDirectory(sourceRaw);
        if (sourceInfo == null) {
            return String.format(translationsController.translate("command.mv.error.invalidSource"), sourceRaw);
        }

        DirectoryNode sourceParent = sourceInfo.getParent();
        String sourceName = sourceInfo.getName();
        Integer sourceId = sourceParent.getChildId(sourceName);
        if (sourceId == null) {
            return String.format(translationsController.translate("command.mv.error.cannotStat"), sourceRaw);
        }

        INode destExisting = fs.resolvePath(destRaw);
        DirectoryNode destParent;
        String destName;

        if (destExisting instanceof DirectoryNode) {
            destParent = (DirectoryNode) destExisting;
            destName = sourceName;
        } else {
            FileSystem.ResolvedPath destInfo = fs.resolveParentDirectory(destRaw);
            if (destInfo == null) {
                return String.format(translationsController.translate("command.mv.error.noSuchFileOrDirectory"), sourceRaw, destRaw);
            }

            destParent = destInfo.getParent();
            destName = destInfo.getName();
        }

        Integer existingDestId = destParent.getChildId(destName);
        if (existingDestId != null) {
            if (existingDestId.equals(sourceId)) {
                return "";
            }
            return String.format(translationsController.translate("command.mv.error.fileExists"), sourceRaw, destRaw);
        }

        if (sourceNode instanceof DirectoryNode && isAncestor((DirectoryNode) sourceNode, destParent, fs)) {
            return String.format(translationsController.translate("command.mv.error.subdirectory"), sourceRaw);
        }

        sourceParent.removeChild(sourceName);
        destParent.addChild(destName, sourceId);

        return "";
    }

    @Override
    public void setArgs(String[] args) {
        this.args = args;
    }

    @Override
    public String getSynopsis() {
        return translationsController.translate("command.mv.synopsis");
    }

    @Override
    public String getUsage() {
        return translationsController.translate("command.usage.prefix") + " " + getSynopsis();
    }

    private boolean isAncestor(DirectoryNode ancestor, DirectoryNode node, FileSystem fs) {
        DirectoryNode cursor = node;
        while (cursor != null) {
            if (cursor.getId() == ancestor.getId()) {
                return true;
            }
            Integer parentId = cursor.getChildId("..");
            if (parentId == null || parentId == cursor.getId()) {
                break;
            }
            INode parent = fs.getInode(parentId);
            if (!(parent instanceof DirectoryNode)) {
                break;
            }
            cursor = (DirectoryNode) parent;
        }
        return false;
    }
}
