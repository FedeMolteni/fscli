package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.backend.business.filesystem.INode;
import java.util.ArrayList;
import java.util.List;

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

        List<FileSystem.PathMatch> sources = fs.resolvePathWithWildcards(sourceRaw);
        if (sources.isEmpty()) {
            return String.format(translationsController.translate("command.mv.error.cannotStat"), sourceRaw);
        }

        INode destExisting = fs.resolvePath(destRaw);
        boolean destIsDir = destExisting instanceof DirectoryNode;

        if (sources.size() > 1 && !destIsDir) {
            return String.format(translationsController.translate("command.mv.error.noSuchFileOrDirectory"), sourceRaw, destRaw);
        }

        StringBuilder errors = new StringBuilder();

        for (FileSystem.PathMatch sourceMatch : sources) {
            String error = moveSingle(fs, sourceMatch, destRaw, destExisting, destIsDir);
            if (error != null && !error.isEmpty()) {
                errors.append(error).append("\n");
            }
        }

        return errors.toString().trim();
    }

    private String moveSingle(FileSystem fs,
                              FileSystem.PathMatch sourceMatch,
                              String destRaw,
                              INode destExisting,
                              boolean destIsDir) {
        INode sourceNode = sourceMatch.getNode();
        DirectoryNode sourceParent = sourceMatch.getParent();
        String sourceName = sourceMatch.getName();

        if (sourceParent == null || sourceName == null) {
            return String.format(translationsController.translate("command.mv.error.invalidSource"), sourceMatch.getMatchedPath());
        }

        Integer sourceId = sourceParent.getChildId(sourceName);
        if (sourceId == null) {
            return String.format(translationsController.translate("command.mv.error.cannotStat"), sourceMatch.getMatchedPath());
        }

        DirectoryNode destParent;
        String destName;

        if (destIsDir) {
            destParent = (DirectoryNode) destExisting;
            destName = sourceName;
        } else {
            FileSystem.ResolvedPath destInfo = fs.resolveParentDirectory(destRaw);
            if (destInfo == null) {
                return String.format(translationsController.translate("command.mv.error.noSuchFileOrDirectory"), sourceMatch.getMatchedPath(), destRaw);
            }

            destParent = destInfo.getParent();
            destName = destInfo.getName();
        }

        Integer existingDestId = destParent.getChildId(destName);
        if (existingDestId != null) {
            if (existingDestId.equals(sourceId)) {
                return "";
            }
            return String.format(translationsController.translate("command.mv.error.fileExists"), sourceMatch.getMatchedPath(), destRaw);
        }

        if (sourceNode instanceof DirectoryNode && isAncestor((DirectoryNode) sourceNode, destParent, fs)) {
            return String.format(translationsController.translate("command.mv.error.subdirectory"), sourceMatch.getMatchedPath());
        }

        sourceParent.removeChild(sourceName);
        destParent.addChild(destName, sourceId);

        return "";
    }

    @Override
    public String getSynopsis() {
        return translationsController.translate("command.mv.synopsis");
    }

    @Override
    public String getUsage() {
        return translationsController.translate("command.usage.prefix") + " " + getSynopsis();
    }

    @Override
    public void setArgs(String[] args) {
        this.args = args;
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
