package ch.supsi.fscli.frontend.di;

import com.google.inject.Guice;
import com.google.inject.Injector;

/**
 * Provides access to the Guice Injector singleton.
 * This class initializes the Guice dependency injection framework
 * and provides a static method to access the injector throughout the application.
 */
public class GuiceInjectorProvider {

    private static Injector injector;

    /**
     * Initializes the Guice injector with the FrontendModule.
     * This method should be called once at application startup.
     */
    public static void initialize() {
        if (injector == null) {
            injector = Guice.createInjector(new FrontendModule());
        }
    }

    /**
     * Gets the Guice injector instance.
     * @return the Guice injector
     * @throws IllegalStateException if the injector has not been initialized
     */
    public static Injector getInjector() {
        if (injector == null) {
            throw new IllegalStateException(
                "Injector not initialized. Call initialize() first."
            );
        }
        return injector;
    }

    /**
     * Gets an instance of the specified class from the injector.
     * Convenience method for common injection use case.
     * @param clazz the class to get an instance of
     * @param <T> the type of the class
     * @return an instance of the specified class
     */
    public static <T> T getInstance(Class<T> clazz) {
        return getInjector().getInstance(clazz);
    }

    /**
     * Private constructor to prevent instantiation.
     */
    private GuiceInjectorProvider() {
        throw new UnsupportedOperationException("Utility class");
    }
}
