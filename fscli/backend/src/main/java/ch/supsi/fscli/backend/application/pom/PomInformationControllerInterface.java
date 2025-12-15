package ch.supsi.fscli.backend.application.pom;

/**
 * Interface for POM information controller operations.
 */
public interface PomInformationControllerInterface {

    /**
     * Gets the backend version from POM.
     *
     * @return the version string
     */
    String getBackendVersion();
}
