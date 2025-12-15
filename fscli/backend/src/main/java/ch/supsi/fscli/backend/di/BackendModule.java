package ch.supsi.fscli.backend.di;

import ch.supsi.fscli.backend.application.commands.CommandBusinessInterface;
import ch.supsi.fscli.backend.application.commands.CommandController;
import ch.supsi.fscli.backend.application.commands.CommandControllerInterface;
import ch.supsi.fscli.backend.application.filesystem.FileSystemBusinessInterface;
import ch.supsi.fscli.backend.application.persistence.PersistanceBusinessInterface;
import ch.supsi.fscli.backend.application.persistence.PersistanceController;
import ch.supsi.fscli.backend.application.persistence.PersistanceControllerInterface;
import ch.supsi.fscli.backend.application.pom.PomInformationBusinessInterface;
import ch.supsi.fscli.backend.application.pom.PomInformationController;
import ch.supsi.fscli.backend.application.pom.PomInformationControllerInterface;
import ch.supsi.fscli.backend.application.preferences.PreferencesBusinessInterface;
import ch.supsi.fscli.backend.application.preferences.PreferencesController;
import ch.supsi.fscli.backend.application.preferences.PreferencesControllerInterface;
import ch.supsi.fscli.backend.application.translations.TranslationsBusinessInterface;
import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.application.translations.TranslationsControllerInterface;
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

        // 3. Core/Shared Objects (FileSystem binds to its Business Interface)
        bind(FileSystemBusinessInterface.class).to(FileSystem.class).in(Singleton.class);

        // 4. Application Layer Controllers (Interface -> Controller Implementation)
        bind(CommandControllerInterface.class).to(CommandController.class).in(Singleton.class);
        bind(PersistanceControllerInterface.class).to(PersistanceController.class).in(Singleton.class);
        bind(PomInformationControllerInterface.class).to(PomInformationController.class).in(Singleton.class);
        bind(PreferencesControllerInterface.class).to(PreferencesController.class).in(Singleton.class);
        bind(TranslationsControllerInterface.class).to(TranslationsController.class).in(Singleton.class);
    }
}
