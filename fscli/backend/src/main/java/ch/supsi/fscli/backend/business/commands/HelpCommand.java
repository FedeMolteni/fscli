package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;

import java.util.Map;

public final class HelpCommand implements ICommand {

    private String[] args;
    private final TranslationsController translationsController;

    // Costruttore pubblico - usato in produzione
    public HelpCommand() {
        this(TranslationsController.getInstance());
    }

    // Costruttore package-private - usato nei test per dependency injection
    HelpCommand(TranslationsController translationsController) {
        this.translationsController = translationsController;
    }

    @Override
    public String execute(FileSystem fs) {
        if (args != null && args.length > 0) {
            return getUsage();
        }

        StringBuilder out = new StringBuilder();
        Map<String, Class<? extends ICommand>> available = CommandModel.getInstance().getCommands();

        available.keySet().stream()
                .sorted()
                .forEach(alias -> {
                    Class<? extends ICommand> clazz = available.get(alias);
                    try {
                        ICommand cmd = clazz.newInstance();
                        out.append(cmd.getSynopsis()).append("\n");
                    } catch (InstantiationException | IllegalAccessException e) {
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
