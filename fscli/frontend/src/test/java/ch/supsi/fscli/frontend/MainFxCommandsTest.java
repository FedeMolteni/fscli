package ch.supsi.fscli.frontend;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import org.testfx.matcher.control.TextInputControlMatchers;

import static org.testfx.api.FxAssert.verifyThat;

public class MainFxCommandsTest extends AbstractMainGUITest {

    @Test
    public void testBasicCommands() {
        createNewFileSystem();
        //testHelloCommand();
        testPwdCommand();
        testMkdirCommand();
        testCdCommand();
        testLsCommand();
        testClearCommand();
        testHelpCommand();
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

//    private void testHelloCommand() {
//        step("Test hello command...", () -> {
//            sleep(SLEEP_INTERVAL);
//            clickOn("#commandLine");
//            write("hello");
//            type(KeyCode.ENTER);
//
//            sleep(SLEEP_INTERVAL);
//            verifyThat("#outputArea", TextInputControlMatchers.hasText(
//                org.hamcrest.Matchers.containsString("Hello")
//            ));
//        });
//    }

    private void testPwdCommand() {
        step("Test pwd command...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(5);
            write("pwd");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            verifyThat("#outputArea", TextInputControlMatchers.hasText(
                org.hamcrest.Matchers.containsString("/")
            ));
        });
    }

    private void testMkdirCommand() {
        step("Test mkdir command...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(3);
            write("mkdir testdir");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
        });
    }

    private void testCdCommand() {
        step("Test cd command...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(13);
            write("cd testdir");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);

            clickOn("#commandLine");
            eraseText(10);
            write("pwd");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            verifyThat("#outputArea", TextInputControlMatchers.hasText(
                org.hamcrest.Matchers.containsString("/testdir")
            ));
        });
    }

    private void testLsCommand() {
        step("Test ls command...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(3);
            write("cd /");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(4);
            write("ls");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            verifyThat("#outputArea", TextInputControlMatchers.hasText(
                org.hamcrest.Matchers.containsString("testdir")
            ));
        });
    }

    private void testClearCommand() {
        step("Test clear command...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(2);
            write("clear");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
        });
    }

    private void testHelpCommand() {
        step("Test help command...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#commandLine");
            eraseText(5);
            write("help");
            type(KeyCode.ENTER);

            sleep(SLEEP_INTERVAL);
            verifyThat("#outputArea", TextInputControlMatchers.hasText(
                org.hamcrest.Matchers.containsString("help")
            ));
        });
    }

}
