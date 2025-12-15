package ch.supsi.fscli.frontend.di;

import com.google.inject.AbstractModule;

/**
 * Main Guice module for the Frontend application.
 * Combines all layer-specific modules (Model, Controller, View).
 * This is the entry point for Dependency Injection configuration.
 */
public class FrontendModule extends AbstractModule {

    @Override
    protected void configure() {
        // Install all layer-specific modules
        install(new ModelModule());
        install(new ControllerModule());
        install(new ViewModule());
    }
}
