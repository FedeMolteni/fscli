package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;

public class MkdirCommand /*implements ICommand*/ {
//    private String dirName;
//
//    @Override
//    public void setArgs(String[] args) {
//        if (args != null && args.length > 0) {
//            this.dirName = args[0];
//        }
//    }
//
//    @Override
//    public String execute(FileSystem fs) {
//        if (dirName == null || dirName.isEmpty()) {
//            return "Error: missing directory name";
//        }
//
//        // 1. Retrieve the current directory from the FileSystem
//        DirectoryNode current = fs.getCurrentDirectory();
//
//        // 2. Check if it already exists
//        if (current.contains(dirName)) {
//            return "Error: directory already exists";
//        }
//
//        // 3. Create the new node and add it
//        try {
//            // Nota: per l'id servirebbe un generatore, uso hashCode per semplicità
//            DirectoryNode newDir = new DirectoryNode(dirName, dirName.hashCode());
//            current.addChild(newDir); //
//            return "Directory '" + dirName + "' created.";
//        } catch (IllegalArgumentException e) {
//            return "Error: " + e.getMessage();
//        }
//    }
}