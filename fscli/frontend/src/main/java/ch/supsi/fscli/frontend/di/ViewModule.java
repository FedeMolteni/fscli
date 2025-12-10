package ch.supsi.fscli.frontend.di;

import ch.supsi.fscli.frontend.view.CommandLineViewFxml;
import ch.supsi.fscli.frontend.view.OutputViewFxml;
import ch.supsi.fscli.frontend.view.LogViewFxml;
import ch.supsi.fscli.frontend.view.MenuBarViewFxml;
import ch.supsi.fscli.frontend.view.PreferencesViewFxml;
import ch.supsi.fscli.frontend.view.AboutView;
import ch.supsi.fscli.frontend.view.HelpView;
import com.google.inject.AbstractModule;
import com.google.inject.Singleton;

/**
 * Guice module for configuring View layer bindings.
 * Views that represent unique UI components are configured as Singletons.
 */
public class ViewModule extends AbstractModule {

    @Override
    protected void configure() {
        // Bind main views as singletons (single instance per UI component)
        bind(CommandLineViewFxml.class).in(Singleton.class);
        bind(OutputViewFxml.class).in(Singleton.class);
        bind(LogViewFxml.class).in(Singleton.class);
        bind(MenuBarViewFxml.class).in(Singleton.class);

        // Dialog views - created per-use, not singletons
        bind(PreferencesViewFxml.class);
        bind(AboutView.class);
        bind(HelpView.class);
    }
}
