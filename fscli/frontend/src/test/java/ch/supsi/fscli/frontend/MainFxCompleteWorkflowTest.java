package ch.supsi.fscli.frontend;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import org.testfx.matcher.control.TextInputControlMatchers;

import static org.testfx.api.FxAssert.verifyThat;

public class MainFxCompleteWorkflowTest extends AbstractMainGUITest {

    @Test
    public void testCompleteWorkflow() {
        createNewFileSystem();
        testCreateDirectoryStructure();
        testNavigateFileSystem();
        testRemoveDirectory();
    }

    private void createNewFileSystem() {
        step("Create new file system via menu...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#newMenuItem");
            sleep(SLEEP_INTERVAL);
        });
    }

    private void testCreateDirectoryStructure() {
        step("Create a directory structure...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            write("mkdir documents");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(15);
            write("mkdir downloads");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(15);
            write("mkdir pictures");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(14);
            write("ls");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            verifyThat("#outputArea", TextInputControlMatchers.hasText(
                org.hamcrest.Matchers.allOf(
                    org.hamcrest.Matchers.containsString("documents"),
                    org.hamcrest.Matchers.containsString("downloads"),
                    org.hamcrest.Matchers.containsString("pictures")
                )
            ));
        });
    }

    private void testNavigateFileSystem() {
        step("Navigate through the file system...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(2);
            write("cd documents");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(12);
            write("mkdir work");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(10);
            write("cd work");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(7);
            write("pwd");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            verifyThat("#outputArea", TextInputControlMatchers.hasText(
                org.hamcrest.Matchers.containsString("/documents/work")
            ));

            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(3);
            write("cd /");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(4);
            write("pwd");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            verifyThat("#outputArea", TextInputControlMatchers.hasText(
                org.hamcrest.Matchers.containsString("/")
            ));
        });
    }

    private void testRemoveDirectory() {
        step("Remove a directory...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(3);
            write("rm downloads");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(12);
            write("ls");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
        });
    }

}
