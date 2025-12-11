package ch.supsi.fscli.backend.application.pom;

public interface PomInformationBusinessInterface {

    /**
     * Gets the backend version from application.properties
     * @return the version string, or "N/A" if not available
     */
    String getBackendVersion();
}
