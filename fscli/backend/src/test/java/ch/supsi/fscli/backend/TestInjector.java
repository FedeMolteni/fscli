package ch.supsi.fscli.backend;

import ch.supsi.fscli.backend.application.commands.CommandBusinessInterface;
import ch.supsi.fscli.backend.application.commands.CommandController;
import ch.supsi.fscli.backend.application.persistence.PersistanceBusinessInterface;
import ch.supsi.fscli.backend.application.persistence.PersistanceController;
import ch.supsi.fscli.backend.application.pom.PomInformationBusinessInterface;
import ch.supsi.fscli.backend.application.pom.PomInformationController;
import ch.supsi.fscli.backend.application.preferences.PreferencesBusinessInterface;
import ch.supsi.fscli.backend.application.preferences.PreferencesController;
import ch.supsi.fscli.backend.application.translations.TranslationsBusinessInterface;
import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.commands.CommandModel;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.backend.business.persistence.PersistanceModel;
import ch.supsi.fscli.backend.business.pom.PomInformationModel;
import ch.supsi.fscli.backend.business.port.PersistanceDataAccessInterface;
import ch.supsi.fscli.backend.business.port.PreferencesDataAccessInterface;
import ch.supsi.fscli.backend.business.port.TranslationsDataAccessInterface;
import ch.supsi.fscli.backend.business.preferences.PreferencesModel;
import ch.supsi.fscli.backend.business.translations.TranslationsModel;
import ch.supsi.fscli.backend.dataaccess.persistence.PersistanceDataAccess;
import ch.supsi.fscli.backend.dataaccess.preferences.PreferencesPropertiesDataAccess;
import ch.supsi.fscli.backend.dataaccess.translations.TranslationsPropertiesDataAccess;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;

/**
 * Utility class per configurare Guice nei test.
 * Fornisce un injector configurato per l'ambiente di test.
 */
public class TestInjector {

    private static Injector injector;

    /**
     * Ottiene l'injector configurato per i test.
     * Se non esiste, lo crea.
     *
     * @return Injector configurato
     */
    public static Injector getInjector() {
        if (injector == null) {
            injector = Guice.createInjector(new TestModule());
        }
        return injector;
    }

    /**
     * Reset dell'injector. Utile per resettare lo stato tra i test.
     */
    public static void reset() {
        injector = null;
    }

    /**
     * Ottiene un'istanza di una classe tramite Guice.
     *
     * @param clazz la classe di cui ottenere l'istanza
     * @return l'istanza creata da Guice
     */
    public static <T> T getInstance(Class<T> clazz) {
        return getInjector().getInstance(clazz);
    }

    /**
     * Modulo Guice per i test.
     * Configura tutte le dipendenze necessarie per i test.
     */
    private static class TestModule extends AbstractModule {
        @Override
        protected void configure() {
            // Controllers
            bind(CommandController.class);
            bind(PersistanceController.class);
            bind(PomInformationController.class);
            bind(PreferencesController.class);
            bind(TranslationsController.class);

            // Business Interfaces -> Models
            bind(CommandBusinessInterface.class).to(CommandModel.class);
            bind(PersistanceBusinessInterface.class).to(PersistanceModel.class);
            bind(PomInformationBusinessInterface.class).to(PomInformationModel.class);
            bind(PreferencesBusinessInterface.class).to(PreferencesModel.class);
            bind(TranslationsBusinessInterface.class).to(TranslationsModel.class);

            // DataAccess Interfaces -> Implementations
            bind(PersistanceDataAccessInterface.class).to(PersistanceDataAccess.class);
            bind(PreferencesDataAccessInterface.class).to(PreferencesPropertiesDataAccess.class);
            bind(TranslationsDataAccessInterface.class).to(TranslationsPropertiesDataAccess.class);

            // FileSystem
            bind(FileSystem.class);
        }
    }
}
