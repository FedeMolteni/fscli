package ch.supsi.fscli.backend.business.pom;

import ch.supsi.fscli.backend.application.pom.PomInformationBusinessInterface;
import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.io.InputStream;
import java.util.Properties;

@Singleton
public class PomInformationModel implements PomInformationBusinessInterface {

    @Inject
    public PomInformationModel() {
        // Dependency injection constructor
    }

    public String getBackendVersion() {
        Properties props = new Properties();
        try (InputStream in = PomInformationModel.class.getResourceAsStream("/application.properties")) {
            props.load(in);
        } catch (Exception e) {
            System.err.println("Error: could not load About Dialog!");
        }

        return props.getProperty("app.version", "N/A");
    }

}
