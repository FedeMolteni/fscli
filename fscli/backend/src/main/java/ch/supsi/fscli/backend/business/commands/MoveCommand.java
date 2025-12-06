package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.backend.business.filesystem.INode;

public final class MoveCommand implements ICommand {

    private String[] args;

    @Override
    public String execute(FileSystem fs) {
        if (args == null || args.length != 2) {
            return getUsage();
        }

        String sourceRaw = args[0];
        String destRaw = args[1];

        INode sourceNode = fs.resolvePath(sourceRaw);
        if (sourceNode == null) {
            return String.format("mv: cannot stat '%s': No such file or directory", sourceRaw);
        }

        FileSystem.ResolvedPath sourceInfo = fs.resolveParentDirectory(sourceRaw);
        if (sourceInfo == null) {
            return String.format("mv: cannot move '%s': Invalid source", sourceRaw);
        }

        DirectoryNode sourceParent = sourceInfo.getParent();
        String sourceName = sourceInfo.getName();
        Integer sourceId = sourceParent.getChildId(sourceName);
        if (sourceId == null) {
            return String.format("mv: cannot stat '%s': No such file or directory", sourceRaw);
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
                return String.format("mv: cannot move '%s' to '%s': No such file or directory", sourceRaw, destRaw);
            }

            destParent = destInfo.getParent();
            destName = destInfo.getName();
        }

        Integer existingDestId = destParent.getChildId(destName);
        if (existingDestId != null) {
            if (existingDestId.equals(sourceId)) {
                return "";
            }
            return String.format("mv: cannot move '%s' to '%s': File exists", sourceRaw, destRaw);
        }

        if (sourceNode instanceof DirectoryNode && isAncestor((DirectoryNode) sourceNode, destParent, fs)) {
            return String.format("mv: cannot move '%s' to a subdirectory of itself", sourceRaw);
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
        return "mv <source> <destination> - move a file/directory to a new file/directory";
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
