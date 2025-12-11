# Guida alla Migrazione dei Test per Dependency Injection

Questa guida spiega come migrare i test esistenti per usare Dependency Injection tramite Guice invece dei pattern Singleton con `getInstance()`.

## Pattern di Base

### PRIMA (con getInstance):
```java
@BeforeEach
void setUp() throws Exception {
    // Reset FileSystem singleton
    Field instance = FileSystem.class.getDeclaredField("myself");
    instance.setAccessible(true);
    instance.set(null, null);

    fs = FileSystem.getInstance();
    command = new SomeCommand(mockTranslations);
}
```

### DOPO (con Guice):
```java
@BeforeEach
void setUp() {
    // Reset injector per avere istanze fresche
    TestInjector.reset();

    // Ottieni istanze tramite Guice
    fs = TestInjector.getInstance(FileSystem.class);
    command = new SomeCommand(mockTranslations);
}
```

## Modifiche Necessarie per Ogni Test

### 1. **Import da Aggiungere**
```java
import ch.supsi.fscli.backend.TestInjector;
```

### 2. **Import da Rimuovere**
```java
import java.lang.reflect.Field;  // Non più necessario
```

### 3. **Modifiche al setUp()**

#### Per Test dei Comandi (es. MakeDirectoryCommandTest, TouchCommandTest, etc.):
```java
@BeforeEach
void setUp() {
    TestInjector.reset();
    fs = TestInjector.getInstance(FileSystem.class);
    mockTranslations = CommandTestHelper.createMockTranslationsController();
    command = new XxxCommand(mockTranslations);
}
```

#### Per Test dei Controller (es. CommandControllerTest):
```java
@BeforeEach
void setUp() {
    TestInjector.reset();
    controller = TestInjector.getInstance(XxxController.class);
    translationsController = TestInjector.getInstance(TranslationsController.class);
}
```

### 4. **Rimuovere i Metodi resetSingleton()**
Tutti i metodi che usano reflection per resettare i singleton possono essere rimossi.

### 5. **Sostituire getInstance() nei Test**

PRIMA:
```java
@Test
void someTest() {
    SomeClass instance = SomeClass.getInstance();
    // ...
}
```

DOPO:
```java
@Test
void someTest() {
    SomeClass instance = TestInjector.getInstance(SomeClass.class);
    // ...
}
```

## Lista dei File da Aggiornare

### Test dei Comandi (in `backend/src/test/java/ch/supsi/fscli/backend/business/commands/`):
- [x] MakeDirectoryCommandTest.java ✅
- [ ] ChangeDirectoryCommandTest.java
- [ ] ClearCommandTest.java
- [ ] HelpCommandTest.java
- [ ] ListCommandTest.java
- [ ] LnCommandTest.java
- [ ] MoveCommandTest.java
- [ ] PrintWorkingDirectoryCommandTest.java
- [ ] RemoveCommandTest.java
- [ ] RemoveDirectoryCommandTest.java
- [ ] TouchCommandTest.java

### Test dei Controller (in `backend/src/test/java/ch/supsi/fscli/backend/application/`):
- [x] CommandControllerTest.java ✅
- [ ] PersistanceControllerTest.java
- [ ] PomInformationControllerTest.java
- [ ] PreferencesControllerTest.java
- [ ] TranslationsControllerTest.java

### Altri Test:
- [ ] FileSystemTest.java
- [ ] FileSystemMapperTest.java
- [ ] CommandsWithTranslationsIntegrationTest.java
- [ ] TranslationsCompletenessTest.java

## Esempio Completo

### PRIMA:
```java
package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

class TouchCommandTest {
    private FileSystem fs;
    private TouchCommand command;
    private TranslationsController mockTranslations;

    @BeforeEach
    void setUp() throws Exception {
        Field instance = FileSystem.class.getDeclaredField("myself");
        instance.setAccessible(true);
        instance.set(null, null);

        fs = FileSystem.getInstance();
        mockTranslations = CommandTestHelper.createMockTranslationsController();
        command = new TouchCommand(mockTranslations);
    }

    @Test
    void executeCreatesFile() {
        command.setArgs(new String[] {"file.txt"});
        command.execute(fs);
        // ...
    }
}
```

### DOPO:
```java
package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.TestInjector;
import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TouchCommandTest {
    private FileSystem fs;
    private TouchCommand command;
    private TranslationsController mockTranslations;

    @BeforeEach
    void setUp() {
        TestInjector.reset();
        fs = TestInjector.getInstance(FileSystem.class);
        mockTranslations = CommandTestHelper.createMockTranslationsController();
        command = new TouchCommand(mockTranslations);
    }

    @Test
    void executeCreatesFile() {
        command.setArgs(new String[] {"file.txt"});
        command.execute(fs);
        // ...
    }
}
```

## Note Importanti

1. **TestInjector.reset()** deve essere chiamato in **ogni** `@BeforeEach` per garantire istanze fresche
2. I **mock** di `TranslationsController` continuano a funzionare come prima usando `CommandTestHelper`
3. **Non** servono più i metodi `resetSingleton()` con reflection
4. Il pattern è lo stesso per tutti i test, cambia solo la classe ottenuta

## Verifica

Dopo aver aggiornato i test, eseguili con:
```bash
mvn test
```

Tutti i test dovrebbero passare come prima, ma ora usando Dependency Injection!
