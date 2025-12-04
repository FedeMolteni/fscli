#!/bin/bash

# Script per riorganizzare i package del backend
# Esegue spostamenti e aggiornamenti automatici

BASE_DIR="/Users/federicomolteni/Desktop/UNI/terzo anno/Ingegneria e Sviluppo Software/Progetto/Gruppo_09/fscli/backend/src/main/java/ch/supsi/fscli/backend"

cd "$BASE_DIR" || exit 1

echo "=== Fase 1: Spostamento file business ==="

# Sposta PreferencesModel
if [ -f "business/PreferencesModel.java" ]; then
    sed 's/^package ch.supsi.fscli.backend.business;$/package ch.supsi.fscli.backend.business.preferences;/' business/PreferencesModel.java > business/preferences/PreferencesModel.java
    sed -i '' 's/import ch.supsi.fscli.backend.application.PreferencesBusinessInterface;/import ch.supsi.fscli.backend.application.preferences.PreferencesBusinessInterface;/' business/preferences/PreferencesModel.java
    sed -i '' 's/import ch.supsi.fscli.backend.dataaccess.PreferencesPropertiesDataAccess;/import ch.supsi.fscli.backend.dataaccess.preferences.PreferencesPropertiesDataAccess;/' business/preferences/PreferencesModel.java
    sed -i '' 's/PreferencesDataAccessInterface/ch.supsi.fscli.backend.business.port.PreferencesDataAccessInterface/' business/preferences/PreferencesModel.java
    rm business/PreferencesModel.java
    echo "✓ Spostato PreferencesModel"
fi

# Sposta TranslationsModel
if [ -f "business/TranslationsModel.java" ]; then
    sed 's/^package ch.supsi.fscli.backend.business;$/package ch.supsi.fscli.backend.business.translations;/' business/TranslationsModel.java > business/translations/TranslationsModel.java
    sed -i '' 's/import ch.supsi.fscli.backend.application.TranslationsBusinessInterface;/import ch.supsi.fscli.backend.application.translations.TranslationsBusinessInterface;/' business/translations/TranslationsModel.java
    sed -i '' 's/import ch.supsi.fscli.backend.dataaccess.TranslationsPropertiesDataAccess;/import ch.supsi.fscli.backend.dataaccess.translations.TranslationsPropertiesDataAccess;/' business/translations/TranslationsModel.java
    sed -i '' 's/TranslationsDataAccessInterface/ch.supsi.fscli.backend.business.port.TranslationsDataAccessInterface/' business/translations/TranslationsModel.java
    rm business/TranslationsModel.java
    echo "✓ Spostato TranslationsModel"
fi

# Sposta PomInformationModel
if [ -f "business/PomInformationModel.java" ]; then
    sed 's/^package ch.supsi.fscli.backend.business;$/package ch.supsi.fscli.backend.business.pom;/' business/PomInformationModel.java > business/pom/PomInformationModel.java
    sed -i '' 's/import ch.supsi.fscli.backend.application.PomInformationController;/import ch.supsi.fscli.backend.application.pom.PomInformationController;/' business/pom/PomInformationModel.java
    rm business/PomInformationModel.java
    echo "✓ Spostato PomInformationModel"
fi

echo ""
echo "=== Fase 2: Organizzazione dataaccess ==="

# Crea directory dataaccess
mkdir -p dataaccess/persistence dataaccess/preferences dataaccess/translations

# Sposta PersistanceDataAccess
if [ -f "dataaccess/PersistanceDataAccess.java" ]; then
    sed 's/^package ch.supsi.fscli.backend.dataaccess;$/package ch.supsi.fscli.backend.dataaccess.persistence;/' dataaccess/PersistanceDataAccess.java > dataaccess/persistence/PersistanceDataAccess.java
    sed -i '' 's/import ch.supsi.fscli.backend.business.FileSystemState;/import ch.supsi.fscli.backend.business.persistence.dto.FileSystemState;/' dataaccess/persistence/PersistanceDataAccess.java
    sed -i '' 's/import ch.supsi.fscli.backend.business.PersistanceDataAccessInterface;/import ch.supsi.fscli.backend.business.port.PersistanceDataAccessInterface;/' dataaccess/persistence/PersistanceDataAccess.java
    rm dataaccess/PersistanceDataAccess.java
    echo "✓ Spostato PersistanceDataAccess"
fi

# Sposta PreferencesPropertiesDataAccess
if [ -f "dataaccess/PreferencesPropertiesDataAccess.java" ]; then
    sed 's/^package ch.supsi.fscli.backend.dataaccess;$/package ch.supsi.fscli.backend.dataaccess.preferences;/' dataaccess/PreferencesPropertiesDataAccess.java > dataaccess/preferences/PreferencesPropertiesDataAccess.java
    sed -i '' 's/import ch.supsi.fscli.backend.business.PreferencesDataAccessInterface;/import ch.supsi.fscli.backend.business.port.PreferencesDataAccessInterface;/' dataaccess/preferences/PreferencesPropertiesDataAccess.java
    rm dataaccess/PreferencesPropertiesDataAccess.java
    echo "✓ Spostato PreferencesPropertiesDataAccess"
fi

# Sposta TranslationsPropertiesDataAccess
if [ -f "dataaccess/TranslationsPropertiesDataAccess.java" ]; then
    sed 's/^package ch.supsi.fscli.backend.dataaccess;$/package ch.supsi.fscli.backend.dataaccess.translations;/' dataaccess/TranslationsPropertiesDataAccess.java > dataaccess/translations/TranslationsPropertiesDataAccess.java
    sed -i '' 's/import ch.supsi.fscli.backend.business.TranslationsDataAccessInterface;/import ch.supsi.fscli.backend.business.port.TranslationsDataAccessInterface;/' dataaccess/translations/TranslationsPropertiesDataAccess.java
    rm dataaccess/TranslationsPropertiesDataAccess.java
    echo "✓ Spostato TranslationsPropertiesDataAccess"
fi

echo ""
echo "=== Fase 3: Organizzazione application ==="

# Crea directory application
mkdir -p application/filesystem application/persistence application/preferences application/translations application/pom

# Sposta FileSystemBusinessInterface
if [ -f "application/FileSystemBusinessInterface.java" ]; then
    sed 's/^package ch.supsi.fscli.backend.application;$/package ch.supsi.fscli.backend.application.filesystem;/' application/FileSystemBusinessInterface.java > application/filesystem/FileSystemBusinessInterface.java
    rm application/FileSystemBusinessInterface.java
    echo "✓ Spostato FileSystemBusinessInterface"
fi

# Sposta PersistanceController e PersistanceBusinessInterface
if [ -f "application/PersistanceController.java" ]; then
    sed 's/^package ch.supsi.fscli.backend.application;$/package ch.supsi.fscli.backend.application.persistence;/' application/PersistanceController.java > application/persistence/PersistanceController.java
    sed -i '' 's/import ch.supsi.fscli.backend.business.PersistanceModel;/import ch.supsi.fscli.backend.business.persistence.PersistanceModel;/' application/persistence/PersistanceController.java
    rm application/PersistanceController.java
    echo "✓ Spostato PersistanceController"
fi

if [ -f "application/PersistanceBusinessInterface.java" ]; then
    sed 's/^package ch.supsi.fscli.backend.application;$/package ch.supsi.fscli.backend.application.persistence;/' application/PersistanceBusinessInterface.java > application/persistence/PersistanceBusinessInterface.java
    rm application/PersistanceBusinessInterface.java
    echo "✓ Spostato PersistanceBusinessInterface"
fi

# Sposta PreferencesController e PreferencesBusinessInterface
if [ -f "application/PreferencesController.java" ]; then
    sed 's/^package ch.supsi.fscli.backend.application;$/package ch.supsi.fscli.backend.application.preferences;/' application/PreferencesController.java > application/preferences/PreferencesController.java
    sed -i '' 's/import ch.supsi.fscli.backend.business.PreferencesModel;/import ch.supsi.fscli.backend.business.preferences.PreferencesModel;/' application/preferences/PreferencesController.java
    rm application/PreferencesController.java
    echo "✓ Spostato PreferencesController"
fi

if [ -f "application/PreferencesBusinessInterface.java" ]; then
    sed 's/^package ch.supsi.fscli.backend.application;$/package ch.supsi.fscli.backend.application.preferences;/' application/PreferencesBusinessInterface.java > application/preferences/PreferencesBusinessInterface.java
    rm application/PreferencesBusinessInterface.java
    echo "✓ Spostato PreferencesBusinessInterface"
fi

# Sposta TranslationsController e TranslationsBusinessInterface
if [ -f "application/TranslationsController.java" ]; then
    sed 's/^package ch.supsi.fscli.backend.application;$/package ch.supsi.fscli.backend.application.translations;/' application/TranslationsController.java > application/translations/TranslationsController.java
    sed -i '' 's/import ch.supsi.fscli.backend.business.TranslationsModel;/import ch.supsi.fscli.backend.business.translations.TranslationsModel;/' application/translations/TranslationsController.java
    rm application/TranslationsController.java
    echo "✓ Spostato TranslationsController"
fi

if [ -f "application/TranslationsBusinessInterface.java" ]; then
    sed 's/^package ch.supsi.fscli.backend.application;$/package ch.supsi.fscli.backend.application.translations;/' application/TranslationsBusinessInterface.java > application/translations/TranslationsBusinessInterface.java
    rm application/TranslationsBusinessInterface.java
    echo "✓ Spostato TranslationsBusinessInterface"
fi

# Sposta PomInformationController
if [ -f "application/PomInformationController.java" ]; then
    sed 's/^package ch.supsi.fscli.backend.application;$/package ch.supsi.fscli.backend.application.pom;/' application/PomInformationController.java > application/pom/PomInformationController.java
    sed -i '' 's/import ch.supsi.fscli.backend.business.PomInformationModel;/import ch.supsi.fscli.backend.business.pom.PomInformationModel;/' application/pom/PomInformationController.java
    rm application/PomInformationController.java
    echo "✓ Spostato PomInformationController"
fi

echo ""
echo "=== Refactoring completato! ==="
echo ""
echo "Prossimi passi:"
echo "1. Aggiorna i test in src/test/java con i nuovi package"
echo "2. Esegui: mvn clean compile per verificare"
echo "3. Aggiusta eventuali import mancanti nell'IDE"
