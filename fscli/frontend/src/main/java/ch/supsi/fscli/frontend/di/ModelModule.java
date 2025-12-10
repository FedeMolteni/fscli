package ch.supsi.fscli.frontend.di;

import ch.supsi.fscli.frontend.model.FileSystemModel;
import ch.supsi.fscli.frontend.model.PreferencesModel;
import ch.supsi.fscli.frontend.model.TranslationsModel;
import ch.supsi.fscli.frontend.model.InformationModel;
import com.google.inject.AbstractModule;
import com.google.inject.Singleton;

/**
 * Guice module for configuring Model layer bindings.
 * All models are configured as Singletons to maintain single shared state.
 */
public class ModelModule extends AbstractModule {

    @Override
    protected void configure() {
        // Bind models as singletons
        bind(FileSystemModel.class).in(Singleton.class);
        bind(PreferencesModel.class).in(Singleton.class);
        bind(TranslationsModel.class).in(Singleton.class);
        bind(InformationModel.class).in(Singleton.class);
    }
}
