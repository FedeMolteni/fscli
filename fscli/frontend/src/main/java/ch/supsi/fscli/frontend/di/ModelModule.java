package ch.supsi.fscli.frontend.di;

import ch.supsi.fscli.frontend.model.*;
import com.google.inject.AbstractModule;
import com.google.inject.Singleton;

/**
 * Guice module for configuring Model layer bindings.
 * All models are configured as Singletons to maintain single shared state.
 */
public class ModelModule extends AbstractModule {

    @Override
    protected void configure() {
        // Bind model interfaces to implementations as singletons
        bind(FileSystemModelInterface.class).to(FileSystemModel.class).in(Singleton.class);
        bind(PreferencesModelInterface.class).to(PreferencesModel.class).in(Singleton.class);
        bind(TranslationsModelInterface.class).to(TranslationsModel.class).in(Singleton.class);
        bind(InformationModelInterface.class).to(InformationModel.class).in(Singleton.class);
    }
}
