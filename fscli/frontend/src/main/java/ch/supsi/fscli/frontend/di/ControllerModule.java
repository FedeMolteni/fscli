package ch.supsi.fscli.frontend.di;

import ch.supsi.fscli.frontend.controller.*;
import com.google.inject.AbstractModule;
import com.google.inject.Singleton;

/**
 * Guice module for configuring Controller layer bindings.
 * Controllers are configured as Singletons to maintain single coordinator instances.
 */
public class ControllerModule extends AbstractModule {

    @Override
    protected void configure() {
        // Bind controller interfaces to implementations as singletons
        bind(FileSystemControllerInterface.class).to(FileSystemController.class).in(Singleton.class);
        bind(FeedbackControllerInterface.class).to(FeedbackController.class).in(Singleton.class);
        bind(PreferencesControllerInterface.class).to(PreferencesController.class).in(Singleton.class);
        bind(QuitInterface.class).to(QuitController.class).in(Singleton.class);
        bind(FontControllerInterface.class).to(FontController.class).in(Singleton.class);
        bind(TranslationControllerInterface.class).to(TranslationController.class).in(Singleton.class);
        bind(NewFileSystemControllerInterface.class).to(NewFileSystemController.class).in(Singleton.class);
        bind(OpenFileSystemControllerInterface.class).to(OpenFileSystemController.class).in(Singleton.class);
        bind(SaveFileSystemControllerInterface.class).to(SaveFileSystemController.class).in(Singleton.class);
        bind(InformationControllerInterface.class).to(InformationController.class).in(Singleton.class);
        bind(FxmlViewLoaderInterface.class).to(FxmlViewLoader.class).in(Singleton.class);
        bind(OutputControllerInterface.class).to(OutputController.class).in(Singleton.class);
    }
}
