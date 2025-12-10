package ch.supsi.fscli.frontend.di;

import ch.supsi.fscli.frontend.controller.FileSystemController;
import ch.supsi.fscli.frontend.controller.FeedbackController;
import ch.supsi.fscli.frontend.controller.PreferencesController;
import ch.supsi.fscli.frontend.controller.QuitController;
import ch.supsi.fscli.frontend.controller.FontController;
import ch.supsi.fscli.frontend.controller.TranslationController;
import ch.supsi.fscli.frontend.controller.NewFileSystemController;
import ch.supsi.fscli.frontend.controller.OpenFileSystemController;
import ch.supsi.fscli.frontend.controller.SaveFileSystemController;
import ch.supsi.fscli.frontend.controller.InformationController;
import ch.supsi.fscli.frontend.controller.FxmlViewLoader;
import com.google.inject.AbstractModule;
import com.google.inject.Singleton;

/**
 * Guice module for configuring Controller layer bindings.
 * Controllers are configured as Singletons to maintain single coordinator instances.
 */
public class ControllerModule extends AbstractModule {

    @Override
    protected void configure() {
        // Bind controllers as singletons
        bind(FileSystemController.class).in(Singleton.class);
        bind(FeedbackController.class).in(Singleton.class);
        bind(PreferencesController.class).in(Singleton.class);
        bind(QuitController.class).in(Singleton.class);
        bind(FontController.class).in(Singleton.class);
        bind(TranslationController.class).in(Singleton.class);
        bind(NewFileSystemController.class).in(Singleton.class);
        bind(OpenFileSystemController.class).in(Singleton.class);
        bind(SaveFileSystemController.class).in(Singleton.class);
        bind(InformationController.class).in(Singleton.class);
        bind(FxmlViewLoader.class).in(Singleton.class);
    }
}
