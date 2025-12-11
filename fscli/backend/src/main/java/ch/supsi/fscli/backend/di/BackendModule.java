package ch.supsi.fscli.backend.di;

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
import com.google.inject.Singleton;

/**
 * Guice module for backend dependency injection configuration.
 * Binds all controllers, models, and data access objects to their interfaces.
 */
public class BackendModule extends AbstractModule {

    @Override
    protected void configure() {
        // 1. Business Layer Bindings (Interface -> Model Implementation)
        bind(CommandBusinessInterface.class).to(CommandModel.class).in(Singleton.class);
        bind(PersistanceBusinessInterface.class).to(PersistanceModel.class).in(Singleton.class);
        bind(PomInformationBusinessInterface.class).to(PomInformationModel.class).in(Singleton.class);
        bind(PreferencesBusinessInterface.class).to(PreferencesModel.class).in(Singleton.class);
        bind(TranslationsBusinessInterface.class).to(TranslationsModel.class).in(Singleton.class);

        // 2. Data Access Layer Bindings (Interface -> DAO Implementation)
        bind(PersistanceDataAccessInterface.class).to(PersistanceDataAccess.class).in(Singleton.class);
        bind(PreferencesDataAccessInterface.class).to(PreferencesPropertiesDataAccess.class).in(Singleton.class);
        bind(TranslationsDataAccessInterface.class).to(TranslationsPropertiesDataAccess.class).in(Singleton.class);

        // 3. Core/Shared Objects
        bind(FileSystem.class).in(Singleton.class);

        // 4. Controllers (Bindati esplicitamente come Singleton se necessario, o lasciati al JIT di Guice)
        // È utile bindarli se vogliamo essere sicuri che siano Singleton
        bind(CommandController.class).in(Singleton.class);
        bind(PersistanceController.class).in(Singleton.class);
        bind(PomInformationController.class).in(Singleton.class);
        bind(PreferencesController.class).in(Singleton.class);
        bind(TranslationsController.class).in(Singleton.class);
    }
}
