package ch.supsi.fscli.backend.application.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsBusinessInterface;
import ch.supsi.fscli.backend.business.commands.ICommand;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import com.google.inject.Inject;

import java.util.Arrays;

public final class CommandController implements CommandControllerInterface {

    private final FileSystem fileSystem;
    private final CommandBusinessInterface commandModel;
    private final TranslationsBusinessInterface translationsModel;

    // INIEZIONE DELLE DIPENDENZE TRAMITE COSTRUTTORE
    @Inject
    public CommandController(CommandBusinessInterface commandModel,
                             FileSystem fileSystem,
                             TranslationsBusinessInterface translationsModel) {
        this.commandModel = commandModel;
        this.fileSystem = fileSystem;
        this.translationsModel = translationsModel;
    }

    @Override
    public String processCommand(String in) {
        if (in == null || in.isEmpty()) {
            return null;
        }

        ICommand cmd = interpret(in);
        if (cmd == null) {
            String unknown = in.split(" ")[0];
            return translationsModel.translate("command.error.notFound")
                    .replace("%s", unknown);
        }

        return cmd.execute(fileSystem);
    }

    private ICommand interpret(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }

        String[] in = s.split(" ");
        return commandModel.createCommand(in[0], Arrays.copyOfRange(in, 1, in.length));
    }
}