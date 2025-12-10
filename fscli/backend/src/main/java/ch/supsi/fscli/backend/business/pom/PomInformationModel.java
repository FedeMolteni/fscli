package ch.supsi.fscli.backend.business.pom;

import ch.supsi.fscli.backend.application.pom.PomInformationController;

import java.io.InputStream;
import java.util.Properties;

public class PomInformationModel {
    public static PomInformationModel myself;

    public static PomInformationModel getInstance() {
        if (myself == null) {
            myself = new PomInformationModel();
        }

        return myself;
    }

    public String getBackendVersion(){
        Properties props = new Properties();
        try (InputStream in = PomInformationController.class.getResourceAsStream("/application.properties")) {
            props.load(in);
        } catch (Exception e) {
            System.err.println("Error: could not load About Dialog!");
        }

        return props.getProperty("app.version", "N/A");
    }

}
