package ch.supsi.fscli.backend.application.pom;

import ch.supsi.fscli.backend.business.pom.PomInformationModel;
import com.google.inject.Inject;
import com.google.inject.Singleton;

@Singleton
public class PomInformationController implements PomInformationControllerInterface, PomInformationBusinessInterface {

    private final PomInformationModel pomInformationModel;

    @Inject
    public PomInformationController(PomInformationModel pomInformationModel) {
        this.pomInformationModel = pomInformationModel;
    }

    @Override
    public String getBackendVersion() {
        return pomInformationModel.getBackendVersion();
    }
}
