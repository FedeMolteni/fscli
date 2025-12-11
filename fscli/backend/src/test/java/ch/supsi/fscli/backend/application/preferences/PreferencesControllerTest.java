package ch.supsi.fscli.backend.application.preferences;

import ch.supsi.fscli.backend.business.preferences.PreferencesConstants;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di integrazione per il PreferencesController.
 * Testa l'intero stack: Controller -> Model -> DataAccess (File I/O).
 * ATTENZIONE: Questo test modifica/crea file nella home directory dell'utente:
 * [user.home]/.fscli/preferences.properties
 * Utilizza @BeforeAll e @AfterAll per il backup e il ripristino.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PreferencesControllerTest {

    private static PreferencesController preferencesController;

    // Usa le costanti condivise per garantire consistenza con il DataAccess
    private static final String PREFERENCES_DIR = PreferencesConstants.getPreferencesDirectoryPath();
    private static final String PREFERENCES_FILE = PreferencesConstants.getPreferencesFilePath();
    private static final Path preferencesFilePath = Path.of(PREFERENCES_FILE);
    private static final Path preferencesDirPath = Path.of(PREFERENCES_DIR);

    private static Properties originalPropertiesBackup;

    @BeforeAll
    static void setUp() throws IOException, NoSuchFieldException, IllegalAccessException {
        // Reset del singleton PreferencesController per garantire test isolati
        Field controllerInstance = PreferencesController.class.getDeclaredField("myself");
        controllerInstance.setAccessible(true);
        controllerInstance.set(null, null);

        // Reset del singleton PreferencesModel
        try {
            Class<?> modelClass = Class.forName("ch.supsi.fscli.backend.business.preferences.PreferencesModel");
            Field modelInstance = modelClass.getDeclaredField("myself");
            modelInstance.setAccessible(true);
            modelInstance.set(null, null);
        } catch (ClassNotFoundException e) {
            System.err.println("Impossibile resettare PreferencesModel: " + e.getMessage());
        }

        // Reset del singleton PreferencesPropertiesDataAccess
        try {
            Class<?> daoClass = Class.forName("ch.supsi.fscli.backend.dataaccess.preferences.PreferencesPropertiesDataAccess");
            Field daoInstance = daoClass.getDeclaredField("dao");
            daoInstance.setAccessible(true);
            daoInstance.set(null, null);
        } catch (ClassNotFoundException e) {
            System.err.println("Impossibile resettare PreferencesPropertiesDataAccess: " + e.getMessage());
        }

        // Esegui un backup delle preferenze utente reali (se esistono)
        originalPropertiesBackup = new Properties();
        if (Files.exists(preferencesFilePath)) {
            System.out.println("Test Setup: Backup delle preferenze esistenti...");
            try (FileInputStream in = new FileInputStream(preferencesFilePath.toFile())) {
                originalPropertiesBackup.load(in);
            }
            // Pulisce il file per un test pulito
            Files.delete(preferencesFilePath);
        } else {
            System.out.println("Test Setup: Nessun file di preferenze trovato. Se ne creerà uno nuovo.");
        }

        // Ottieni l'istanza del controller DOPO aver resettato i singleton
        preferencesController = PreferencesController.getInstance();
    }

    @AfterAll
    static void tearDown() throws IOException {
        // Ripristina le preferenze originali dell'utente
        if (originalPropertiesBackup.isEmpty()) {
            // Non c'era un file originale, quindi cancella quello creato dal test
            System.out.println("Test Teardown: Rimozione del file di preferenze creato...");
            Files.deleteIfExists(preferencesFilePath);

            // Rimuovi la directory se vuota
            if (Files.exists(preferencesDirPath) &&
                    Files.isDirectory(preferencesDirPath) &&
                    Files.list(preferencesDirPath).findAny().isEmpty()) {
                Files.deleteIfExists(preferencesDirPath);
            }
        } else {
            // C'era un file originale, ripristinalo
            System.out.println("Test Teardown: Ripristino delle preferenze originali...");

            // Assicurati che la directory esista
            if (!Files.exists(preferencesDirPath)) {
                Files.createDirectories(preferencesDirPath);
            }

            try (FileOutputStream out = new FileOutputStream(preferencesFilePath.toFile())) {
                originalPropertiesBackup.store(out, "User Preferences restored by test suite");
            }
        }
    }

    @Test
    @Order(1)
    void testSetAndGetPreference() {
        String testKey = "test.preference.key";
        String testValue = "testValue123";

        // 1. Imposta la preferenza usando il controller
        assertDoesNotThrow(() -> preferencesController.setPreference(testKey, testValue));

        // 2. Recupera la preferenza usando il controller e verifica
        Object retrievedValue = preferencesController.getPreference(testKey);
        assertNotNull(retrievedValue, "Il valore recuperato non dovrebbe essere null");
        assertEquals(testValue, retrievedValue.toString());

        // 3. Verifica la persistenza: leggi il file direttamente
        Properties fileProperties = new Properties();
        try (FileInputStream in = new FileInputStream(preferencesFilePath.toFile())) {
            fileProperties.load(in);
        } catch (IOException e) {
            fail("Impossibile leggere il file preferences per la verifica: " + e.getMessage());
        }
        assertEquals(testValue, fileProperties.getProperty(testKey),
                "Il valore nel file dovrebbe corrispondere a quello impostato");
    }

    @Test
    @Order(2)
    void testUpdatePreference() {
        String testKey = "test.preference.key";
        String updatedValue = "updatedValue456";

        // 1. Aggiorna il valore
        assertDoesNotThrow(() -> preferencesController.setPreference(testKey, updatedValue));

        // 2. Recupera e verifica il valore aggiornato
        Object retrievedValue = preferencesController.getPreference(testKey);
        assertNotNull(retrievedValue, "Il valore aggiornato non dovrebbe essere null");
        assertEquals(updatedValue, retrievedValue.toString());

        // 3. Verifica di nuovo la persistenza sul file
        Properties fileProperties = new Properties();
        try (FileInputStream in = new FileInputStream(preferencesFilePath.toFile())) {
            fileProperties.load(in);
        } catch (IOException e) {
            fail("Impossibile leggere il file preferences per la verifica dell'update: " + e.getMessage());
        }
        assertEquals(updatedValue, fileProperties.getProperty(testKey),
                "Il valore aggiornato nel file dovrebbe corrispondere");
    }

    @Test
    @Order(3)
    void testNullAndEmptyInputs() {
        // Test setPreference con input nulli (non dovrebbe lanciare eccezioni)
        assertDoesNotThrow(() -> preferencesController.setPreference(null, "value"));
        assertDoesNotThrow(() -> preferencesController.setPreference("key", null));
        assertDoesNotThrow(() -> preferencesController.setPreference(null, null));

        // Test getPreference con input nulli o vuoti (dovrebbe restituire null)
        assertNull(preferencesController.getPreference(null));
        assertNull(preferencesController.getPreference(""));
    }

    @Test
    @Order(4)
    void testDefaultPreferencesLoading() {
        // Verifica che le preferenze di default vengano caricate
        Object languageTag = preferencesController.getPreference("language-tag");
        assertNotNull(languageTag, "La preferenza 'language-tag' dovrebbe esistere (da default)");
    }

    @Test
    @Order(5)
    void testInvalidValuesFallbackToDefaults() throws Exception {

        Properties invalidPrefs = new Properties();
        invalidPrefs.setProperty("language-tag", "fr-FR");          // NON supportata
        invalidPrefs.setProperty("commandline.columns", "pippo");   // non numerico
        invalidPrefs.setProperty("log.visible-lines", "1");         // < 3
        invalidPrefs.setProperty("output.visible-lines", "2");      // < 3
        invalidPrefs.setProperty("log.font-size", "abc");           // non numerico

        if (!Files.exists(preferencesDirPath)) {
            Files.createDirectories(preferencesDirPath);
        }

        try (FileOutputStream out = new FileOutputStream(preferencesFilePath.toFile())) {
            invalidPrefs.store(out, "Invalid preferences for test");
        }

        // PreferencesController
        Field controllerInstance = PreferencesController.class.getDeclaredField("myself");
        controllerInstance.setAccessible(true);
        controllerInstance.set(null, null);

        // PreferencesModel
        Class<?> modelClass = Class.forName("ch.supsi.fscli.backend.business.preferences.PreferencesModel");
        Field modelInstance = modelClass.getDeclaredField("myself");
        modelInstance.setAccessible(true);
        modelInstance.set(null, null);

        // PreferencesPropertiesDataAccess
        Class<?> daoClass = Class.forName("ch.supsi.fscli.backend.dataaccess.preferences.PreferencesPropertiesDataAccess");
        Field daoInstance = daoClass.getDeclaredField("dao");
        daoInstance.setAccessible(true);
        daoInstance.set(null, null);

        preferencesController = PreferencesController.getInstance();

        assertEquals("en-US",
                preferencesController.getPreference("language-tag"));

        assertEquals("50",
                preferencesController.getPreference("commandline.columns"));

        assertEquals("5",
                preferencesController.getPreference("log.visible-lines"));

        assertEquals("5",
                preferencesController.getPreference("output.visible-lines"));

        assertEquals("14",
                preferencesController.getPreference("log.font-size"));
    }

}