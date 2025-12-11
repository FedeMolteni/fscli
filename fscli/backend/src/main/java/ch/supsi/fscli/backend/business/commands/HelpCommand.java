package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.commands.CommandBusinessInterface;
import ch.supsi.fscli.backend.application.translations.TranslationsController;
import com.google.inject.Inject;

import ch.supsi.fscli.backend.business.filesystem.FileSystem;

import java.util.Map;

public final class HelpCommand implements ICommand {

    private String[] args;
    private final TranslationsController translationsController;
    private final CommandBusinessInterface commandModel;

    @Inject
    public HelpCommand(TranslationsController translationsController, CommandBusinessInterface commandModel) {
        this.translationsController = translationsController;
        this.commandModel = commandModel;
    }

    @Override
    public String execute(FileSystem fs) {
        if (args != null && args.length > 0) {
            return getUsage();
        }

        StringBuilder out = new StringBuilder();
        Map<String, Class<? extends ICommand>> available = commandModel.getCommands();

        available.keySet().stream()
                .sorted()
                .forEach(alias -> {
                    // Usa commandModel per creare il comando con DI
                    ICommand cmd = commandModel.createCommand(alias, new String[0]);
                    if (cmd != null) {
                        out.append(cmd.getSynopsis()).append("\n");
                    } else {
                        out.append(alias).append(" - ").append(translationsController.translate("command.help.unavailable")).append("\n");
                    }
                });

        return out.toString().trim();
    }

    @Override
    public void setArgs(String[] args) {
        this.args = args;
    }

    @Override
    public String getSynopsis() {
        return translationsController.translate("command.help.synopsis");
    }

    @Override
    public String getUsage() {
        return translationsController.translate("command.usage.prefix") + " " + getSynopsis();
    }
}
