#!/bin/bash

# Script per aggiornare gli import nei test

TEST_DIR="/Users/federicomolteni/Desktop/UNI/terzo anno/Ingegneria e Sviluppo Software/Progetto/Gruppo_09/fscli/backend/src/test/java/ch/supsi/fscli/backend"

cd "$TEST_DIR" || exit 1

echo "=== Aggiornamento import nei test ==="

# Aggiorna FileSystemMapperTest
if [ -f "business/FileSystemMapperTest.java" ]; then
    # Sposta in business/persistence/
    mkdir -p business/persistence
    sed 's/^package ch.supsi.fscli.backend.business;$/package ch.supsi.fscli.backend.business.persistence;/' business/FileSystemMapperTest.java > business/persistence/FileSystemMapperTest.java
    sed -i '' 's/import ch.supsi.fscli.backend.business.FileSystemMapper;/import ch.supsi.fscli.backend.business.persistence.FileSystemMapper;/' business/persistence/FileSystemMapperTest.java
    sed -i '' 's/import ch.supsi.fscli.backend.business.FileSystemState;/import ch.supsi.fscli.backend.business.persistence.dto.FileSystemState;/' business/persistence/FileSystemMapperTest.java
    sed -i '' 's/import ch.supsi.fscli.backend.business.INodeData;/import ch.supsi.fscli.backend.business.persistence.dto.INodeData;/' business/persistence/FileSystemMapperTest.java
    rm business/FileSystemMapperTest.java
    echo "✓ Aggiornato FileSystemMapperTest"
fi

# Aggiorna PersistanceControllerTest
if [ -f "application/PersistanceControllerTest.java" ]; then
    mkdir -p application/persistence
    sed 's/^package ch.supsi.fscli.backend.application;$/package ch.supsi.fscli.backend.application.persistence;/' application/PersistanceControllerTest.java > application/persistence/PersistanceControllerTest.java
    sed -i '' 's/import ch.supsi.fscli.backend.application.PersistanceController;/import ch.supsi.fscli.backend.application.persistence.PersistanceController;/' application/persistence/PersistanceControllerTest.java
    rm application/PersistanceControllerTest.java
    echo "✓ Aggiornato PersistanceControllerTest"
fi

# Aggiorna PreferencesControllerTest
if [ -f "application/PreferencesControllerTest.java" ]; then
    mkdir -p application/preferences
    sed 's/^package ch.supsi.fscli.backend.application;$/package ch.supsi.fscli.backend.application.preferences;/' application/PreferencesControllerTest.java > application/preferences/PreferencesControllerTest.java
    sed -i '' 's/import ch.supsi.fscli.backend.application.PreferencesController;/import ch.supsi.fscli.backend.application.preferences.PreferencesController;/' application/preferences/PreferencesControllerTest.java
    rm application/PreferencesControllerTest.java
    echo "✓ Aggiornato PreferencesControllerTest"
fi

# Aggiorna TranslationsControllerTest
if [ -f "application/TranslationsControllerTest.java" ]; then
    mkdir -p application/translations
    sed 's/^package ch.supsi.fscli.backend.application;$/package ch.supsi.fscli.backend.application.translations;/' application/TranslationsControllerTest.java > application/translations/TranslationsControllerTest.java
    sed -i '' 's/import ch.supsi.fscli.backend.application.TranslationsController;/import ch.supsi.fscli.backend.application.translations.TranslationsController;/' application/translations/TranslationsControllerTest.java
    rm application/TranslationsControllerTest.java
    echo "✓ Aggiornato TranslationsControllerTest"
fi

# Aggiorna PomInformationControllerTest
if [ -f "application/PomInformationControllerTest.java" ]; then
    mkdir -p application/pom
    sed 's/^package ch.supsi.fscli.backend.application;$/package ch.supsi.fscli.backend.application.pom;/' application/PomInformationControllerTest.java > application/pom/PomInformationControllerTest.java
    sed -i '' 's/import ch.supsi.fscli.backend.application.PomInformationController;/import ch.supsi.fscli.backend.application.pom.PomInformationController;/' application/pom/PomInformationControllerTest.java
    rm application/PomInformationControllerTest.java
    echo "✓ Aggiornato PomInformationControllerTest"
fi

echo ""
echo "=== Test aggiornati! ==="
