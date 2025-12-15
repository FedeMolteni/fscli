package ch.supsi.fscli.backend.application.pom;

import ch.supsi.fscli.backend.TestInjector;
import ch.supsi.fscli.backend.business.pom.PomInformationModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PomInformationControllerTest {

    private PomInformationController controller;
    private PomInformationModel model;

    @BeforeEach
    void setUp() {
        TestInjector.reset();
        controller = TestInjector.getInstance(PomInformationController.class);
        model = TestInjector.getInstance(PomInformationModel.class);
    }

    @Test
    void testGetBackendVersionReturnsSameAsModel() {
        String modelVersion = model.getBackendVersion();
        String controllerVersion = controller.getBackendVersion();
        assertEquals(modelVersion, controllerVersion,
            "Controller version should match the model version");
    }

    @Test
    void testBackendVersionNotNullOrEmpty() {
        String version = controller.getBackendVersion();
        assertNotNull(version, "Backend version should not be null");
        assertFalse(version.isEmpty(), "Backend version should not be empty");
    }
}

