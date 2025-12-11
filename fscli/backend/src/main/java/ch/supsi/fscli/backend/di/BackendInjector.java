package ch.supsi.fscli.backend.di;

import com.google.inject.Guice;
import com.google.inject.Injector;

/**
 * Singleton class for backend dependency injection.
 * Initializes the Guice injector with the BackendModule configuration.
 *
 * Since the backend doesn't have a main() method, this class provides
 * static access to the injector for obtaining instances of backend components.
 */
public class BackendInjector {

    private static Injector injector;

    private BackendInjector() {
        // Private constructor to prevent instantiation
    }

    /**
     * Gets the Guice injector instance, initializing it if necessary.
     * Thread-safe lazy initialization.
     *
     * @return the configured Guice injector
     */
    public static synchronized Injector getInjector() {
        if (injector == null) {
            injector = Guice.createInjector(new BackendModule());
        }
        return injector;
    }

    /**
     * Gets an instance of the specified class from the injector.
     * Convenience method for obtaining injected instances.
     *
     * @param <T> the type of the instance
     * @param clazz the class to get an instance of
     * @return an instance of the specified class with all dependencies injected
     */
    public static <T> T getInstance(Class<T> clazz) {
        return getInjector().getInstance(clazz);
    }

    /**
     * Resets the injector. Useful for testing.
     * WARNING: This should only be called in test code.
     */
    static synchronized void reset() {
        injector = null;
    }
}
