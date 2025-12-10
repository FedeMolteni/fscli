package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Implementation of the 'ls' command.
 * Lists the contents of the current directory or specific directories provided as arguments.
 * Supports '-i' flag to show inode numbers ONLY if it is the first argument.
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

        boolean showInode = false;
        List<String> paths = new ArrayList<>();

        // 1. Controlla se il PRIMO argomento è -i
        if (args != null && args.length > 0) {
            int startIndex = 0;

            if ("-i".equals(args[0])) {
                showInode = true;
                startIndex = 1; // Se presente, i percorsi iniziano dall'indice 1
            }

            // Raccoglie i restanti argomenti come percorsi
            paths.addAll(Arrays.asList(args).subList(startIndex, args.length));
        }

        // 2. Se la lista dei percorsi è vuota (es. "ls" o "ls -i"), usa la directory corrente
        if (paths.isEmpty()) {
            appendChildren(fs.getCurrentDirectory(), out, fs, showInode);
        } else {
            // 3. Itera sui percorsi specificati (con supporto wildcard)
            List<String> allMatchedPaths = new ArrayList<>();

            for (String rawPath : paths) {
                List<FileSystem.PathMatch> matches = fs.resolvePathWithWildcards(rawPath);

                if (matches.isEmpty()) {
                    out.append(String.format(translationsController.translate("command.ls.error.cannotAccess"), rawPath));
                    out.append("\n");
                    continue;
                }

                for (FileSystem.PathMatch match : matches) {
                    INode node = match.getNode();
                    String displayName = match.getMatchedPath();

                    if (!(node.getType().equals(NodeType.DIRECTORY))) {
                        // È un file: stampalo (con inode se richiesto)
                        if (showInode) {
                            out.append(node.getId()).append(" ");
                        }
                        out.append(displayName).append("\n");
                    } else {
                        // È una directory: raccogliamola per stamparla dopo
                        allMatchedPaths.add(displayName);
                    }
                }
            }

            // 4. Stampa le directory matchate
            for (int i = 0; i < allMatchedPaths.size(); i++) {
                String dirPath = allMatchedPaths.get(i);
                INode node = fs.resolvePath(dirPath);

                if (!(node instanceof DirectoryNode)) {
                    continue;
                }

                DirectoryNode dir = (DirectoryNode) node;

                // Se ci sono più directory o path, stampa l'intestazione
                if (paths.size() > 1 || allMatchedPaths.size() > 1) {
                    out.append(dirPath).append(":\n");
                }

                appendChildren(dir, out, fs, showInode);

                // Aggiunge una riga vuota tra una cartella e l'altra per leggibilità
                if (i < allMatchedPaths.size() - 1) {
                    out.append("\n");
                }
            }
        }

        return out.toString().trim();
    }

    /**
     * Helper method to append the names of the children of a directory to the output.
     * It filters out the current (".") and parent ("..") directory references.
     *
     * @param dir The directory to list.
     * @param sb  The StringBuilder to append results to.
     * @param showInode The boolean value to check if we want to show the inode or not
     */
    private void appendChildren(DirectoryNode dir, final StringBuilder sb, FileSystem fs, boolean showInode) {
        dir.getChildren().keySet().stream()
                .filter(s -> !s.equals("."))  // Exclude current directory reference
                .filter(s -> !s.equals("..")) // Exclude parent directory reference
                .sorted()                     // Sort filenames alphabetically
                .forEach(filename -> {
                    Integer childId = dir.getChildId(filename);
                    INode child = childId != null ? fs.getInode(childId) : null;
                    String suffix = (child instanceof DirectoryNode) ? "/" : "";
                    String displayName = filename + suffix;

                    if (child instanceof LinkNode) {
                        String target = ((LinkNode) child).getTargetPath();
                        displayName = filename + " -> " + target;
                    }

                    if (showInode && childId != null) {
                        sb.append(childId).append(" ");
                    }

                    sb.append(displayName).append("  ");
                });
        sb.append("\n");
    }

    @Override
    public void setArgs(String[] args) {
        this.args = args;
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
