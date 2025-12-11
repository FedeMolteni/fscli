package ch.supsi.fscli.frontend;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import org.testfx.matcher.control.TextInputControlMatchers;

import static org.testfx.api.FxAssert.verifyThat;

public class MainFxMenuTest extends AbstractMainGUITest {

    @Test
    public void testMenuOperations() {
        testNewFileSystem();
        testCreateAndResetFileSystem();
        testHelpMenu();
    }

    private void testNewFileSystem() {
        step("Test new file system menu...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#newMenuItem");
            sleep(SLEEP_INTERVAL);
        });
    }

    private void testCreateAndResetFileSystem() {
        step("Test creating directories and resetting file system...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            write("mkdir testdir");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#newMenuItem");

            sleep(SLEEP_INTERVAL);
        });
    }

    private void testHelpMenu() {
        step("Test help menu...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#helpMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#helpMenuItem");

            sleep(SLEEP_INTERVAL);
        });
    }

}
