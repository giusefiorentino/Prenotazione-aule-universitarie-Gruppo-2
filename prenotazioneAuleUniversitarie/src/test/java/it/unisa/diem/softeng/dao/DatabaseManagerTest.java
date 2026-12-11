/**
 * @file DatabaseManagerTest.java
 * @brief Test di unità JUnit 5 per la classe DatabaseManager.
 *
 * Verifica la corretta validazione del percorso nel costruttore, l'apertura
 * della connessione SQLite e la creazione delle tabelle del database.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.dao;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DatabaseManagerTest {

    private File tempDbFile;

    @AfterEach
    public void tearDown() {
        if (tempDbFile != null && tempDbFile.exists()) {
            tempDbFile.delete();
        }
    }

    /**
     * @brief Verifica che il costruttore lanci IllegalArgumentException se il percorso è null.
     */
    @Test
    public void testCostruttorePathNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new DatabaseManager(null);
        });
    }

    /**
     * @brief Verifica che il costruttore lanci IllegalArgumentException se il percorso è vuoto o contiene solo spazi.
     */
    @Test
    public void testCostruttorePathVuoto() {
        assertThrows(IllegalArgumentException.class, () -> {
            new DatabaseManager("");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new DatabaseManager("   ");
        });
    }

    /**
     * @brief Verifica la creazione di una connessione attiva passando un percorso file semplice.
     */
    @Test
    public void testGetConnectionConPercorsoFile() throws IOException, SQLException {
        tempDbFile = File.createTempFile("test_db_manager_", ".db");
        DatabaseManager dbManager = new DatabaseManager(tempDbFile.getAbsolutePath());

        try (Connection conn = dbManager.getConnection()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
        }
    }

    /**
     * @brief Verifica la creazione di una connessione attiva passando già il prefisso jdbc:sqlite:.
     */
    @Test
    public void testGetConnectionConPrefissoJdbc() throws IOException, SQLException {
        tempDbFile = File.createTempFile("test_db_jdbc_", ".db");
        DatabaseManager dbManager = new DatabaseManager("jdbc:sqlite:" + tempDbFile.getAbsolutePath());

        try (Connection conn = dbManager.getConnection()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
        }
    }

    /**
     * @brief Verifica che inizializzaArchiviazione() crei le tabelle aule, docenti e prenotazioni
     *        e che sia idempotente (richiamabile più volte senza errori).
     */
    @Test
    public void testInizializzaArchiviazioneCreaTabelle() throws IOException, SQLException {
        tempDbFile = File.createTempFile("test_db_init_", ".db");
        DatabaseManager dbManager = new DatabaseManager(tempDbFile.getAbsolutePath());

        dbManager.inizializzaArchiviazione();
        // Seconda chiamata per verificare che CREATE TABLE IF NOT EXISTS non sollevi eccezioni
        assertDoesNotThrow(dbManager::inizializzaArchiviazione);

        try (Connection conn = dbManager.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            assertTrue(tabellaEsiste(metaData, "aule"), "La tabella 'aule' deve esistere");
            assertTrue(tabellaEsiste(metaData, "docenti"), "La tabella 'docenti' deve esistere");
            assertTrue(tabellaEsiste(metaData, "prenotazioni"), "La tabella 'prenotazioni' deve esistere");
        }
    }

    private boolean tabellaEsiste(DatabaseMetaData metaData, String nomeTabella) throws SQLException {
        try (ResultSet rs = metaData.getTables(null, null, nomeTabella, new String[]{"TABLE"})) {
            return rs.next();
        }
    }
}