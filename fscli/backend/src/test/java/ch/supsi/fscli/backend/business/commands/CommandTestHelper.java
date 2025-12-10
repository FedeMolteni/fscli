package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Helper class per i test dei comandi.
 * Fornisce metodi di utilità per creare mock di TranslationsController.
 */
public class CommandTestHelper {

    /**
     * Crea un mock di TranslationsController con traduzioni predefinite in inglese.
     * Questo mock ritorna traduzioni hardcoded per evitare dipendenze dal sistema di traduzione reale.
     *
     * @return TranslationsController mock configurato
     */
    public static TranslationsController createMockTranslationsController() {
        TranslationsController mock = Mockito.mock(TranslationsController.class);

        // Mappa delle traduzioni mock (in inglese)
        Map<String, String> translations = createDefaultTranslations();

        // Configura il mock per ritornare le traduzioni dalla mappa
        Mockito.when(mock.translate(Mockito.anyString()))
               .thenAnswer(invocation -> {
                   String key = invocation.getArgument(0);
                   String translation = translations.get(key);
                   // Se la traduzione non esiste, ritorna la chiave stessa
                   return translation != null ? translation : key;
               });

        return mock;
    }

    /**
     * Crea una mappa di traduzioni predefinite per i test.
     * Queste sono le traduzioni in inglese hardcoded.
     */
    private static Map<String, String> createDefaultTranslations() {
        Map<String, String> translations = new HashMap<>();

        // Traduzioni comuni
        translations.put("command.usage.prefix", "usage:");

        // cd command
        translations.put("command.cd.synopsis", "cd <path> - change the current directory");
        translations.put("command.cd.error.noSuchFileOrDirectory", "cd: %s: No such file or directory");
        translations.put("command.cd.error.notADirectory", "cd: %s: Not a directory");

        // ls command
        translations.put("command.ls.synopsis", "ls [path]... - list directory contents");
        translations.put("command.ls.error.cannotAccess", "ls: cannot access '%s': No such file or directory");
        translations.put("command.ls.error.notADirectory", "ls: '%s': Not a directory");

        // mkdir command
        translations.put("command.mkdir.synopsis", "mkdir <dir>... - create directories");
        translations.put("command.mkdir.error.noSuchFileOrDirectory", "mkdir: cannot create directory '%s': No such file or directory");
        translations.put("command.mkdir.error.fileExists", "mkdir: cannot create directory '%s': File exists");

        // rmdir command
        translations.put("command.rmdir.synopsis", "rmdir <dir>... - remove empty directories");
        translations.put("command.rmdir.error.noSuchFileOrDirectory", "rmdir: failed to remove '%s': No such file or directory");
        translations.put("command.rmdir.error.notADirectory", "rmdir: failed to remove '%s': Not a directory");
        translations.put("command.rmdir.error.directoryNotEmpty", "rmdir: failed to remove '%s': Directory not empty");

        // rm command
        translations.put("command.rm.synopsis", "rm <file>... - remove files");
        translations.put("command.rm.error.noSuchFileOrDirectory", "rm: cannot remove '%s': No such file or directory");
        translations.put("command.rm.error.isADirectory", "rm: cannot remove '%s': Is a directory");

        // mv command
        translations.put("command.mv.synopsis", "mv <source> <destination> - move a file/directory to a new file/directory");
        translations.put("command.mv.error.cannotStat", "mv: cannot stat '%s': No such file or directory");
        translations.put("command.mv.error.invalidSource", "mv: cannot move '%s': Invalid source");
        translations.put("command.mv.error.noSuchFileOrDirectory", "mv: cannot move '%s' to '%s': No such file or directory");
        translations.put("command.mv.error.fileExists", "mv: cannot move '%s' to '%s': File exists");
        translations.put("command.mv.error.subdirectory", "mv: cannot move '%s' to a subdirectory of itself");

        // touch command
        translations.put("command.touch.synopsis", "touch <file>... - create empty files");
        translations.put("command.touch.error.noSuchFileOrDirectory", "touch: cannot touch '%s': No such file or directory");

        // pwd command
        translations.put("command.pwd.synopsis", "pwd - print current working directory");

        // help command
        translations.put("command.help.synopsis", "help - show a list of the available commands, with their synopsis");
        translations.put("command.help.unavailable", "unavailable");

        // clear command
        translations.put("command.clear.synopsis", "clear - clear the output area");

        // hello command
        translations.put("command.hello.synopsis", "hello - print a greeting");
        translations.put("command.hello.message", "Hello World!");

        // ln command
        translations.put("command.ln.synopsis", "ln [-s] <target> <link_name> - create hard or soft links");
        translations.put("command.ln.error.noSuchFileOrDirectory", "ln: failed to access '%s': No such file or directory");
        translations.put("command.ln.error.invalidPath", "ln: failed to create link '%s': Invalid path");
        translations.put("command.ln.error.linkExists", "ln: failed to create link '%s': File exists");
        translations.put("command.ln.error.hardLinkDirectory", "ln: hard link not allowed for directory '%s'");

        return translations;
    }

    /**
     * Crea un mock di TranslationsController con traduzioni personalizzate.
     * Utile per testare scenari specifici.
     *
     * @param customTranslations mappa di traduzioni personalizzate
     * @return TranslationsController mock configurato
     */
    public static TranslationsController createMockTranslationsController(Map<String, String> customTranslations) {
        TranslationsController mock = Mockito.mock(TranslationsController.class);

        Mockito.when(mock.translate(Mockito.anyString()))
               .thenAnswer(invocation -> {
                   String key = invocation.getArgument(0);
                   String translation = customTranslations.get(key);
                   return translation != null ? translation : key;
               });

        return mock;
    }
}
