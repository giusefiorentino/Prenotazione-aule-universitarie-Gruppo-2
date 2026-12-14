package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseManagerTest {

    @TempDir
    Path tempDir;

    private String dbPath;

    @BeforeEach
    void setUp() {
        dbPath = tempDir.resolve("test_db_manager.db").toString();
    }

    @Test
    void testCostruttoreNonValido() {
        assertThrows(IllegalArgumentException.class, () -> new DatabaseManager(null));
        assertThrows(IllegalArgumentException.class, () -> new DatabaseManager(""));
        assertThrows(IllegalArgumentException.class, () -> new DatabaseManager("   "));
    }

    @Test
    void testGetConnectionEInizializzaArchiviazione() throws SQLException, DatabaseNonTrovatoException {
        DatabaseManager dbManager = new DatabaseManager(dbPath);
        dbManager.inizializzaArchiviazione();

        try (Connection conn = dbManager.getConnection()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());

            DatabaseMetaData metaData = conn.getMetaData();
            assertTabellaEsiste(metaData, "aule");
            assertTabellaEsiste(metaData, "docenti");
            assertTabellaEsiste(metaData, "prenotazioni");
        }
    }

    @Test
    void testCostruttoreConPrefissoJdbc() throws SQLException, DatabaseNonTrovatoException {
        DatabaseManager dbManager = new DatabaseManager("jdbc:sqlite:" + dbPath);
        dbManager.inizializzaArchiviazione();

        try (Connection conn = dbManager.getConnection()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
        }
    }

    @Test
    void testGetConnectionFileInesistenteLanciaEccezione() {
        DatabaseManager dbManager = new DatabaseManager(dbPath);
        assertThrows(DatabaseNonTrovatoException.class, dbManager::getConnection);
    }

    @Test
    void testGetConnectionFileVuotoLanciaEccezione() throws IOException {
        File fileVuoto = tempDir.resolve("empty.db").toFile();
        assertTrue(fileVuoto.createNewFile());
        assertEquals(0, fileVuoto.length());

        DatabaseManager dbManager = new DatabaseManager(fileVuoto.getAbsolutePath());
        assertThrows(DatabaseNonTrovatoException.class, dbManager::getConnection);
    }

    @Test
    void testGetConnectionFileEliminatoDopoInizializzazioneLanciaEccezione() {
        DatabaseManager dbManager = new DatabaseManager(dbPath);
        dbManager.inizializzaArchiviazione();

        File dbFile = new File(dbPath);
        assertTrue(dbFile.exists());
        assertTrue(dbFile.delete());

        assertThrows(DatabaseNonTrovatoException.class, dbManager::getConnection);
    }

    @Test
    void testGetConnectionInMemoryNonControllaFile() throws SQLException, DatabaseNonTrovatoException {
        DatabaseManager dbManager = new DatabaseManager(":memory:");
        try (Connection conn = dbManager.getConnection()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
        }
    }

    @Test
    void testInizializzaArchiviazioneSuPercorsoNonValidoLanciaRuntimeException() {
        String percorsoInvalido = tempDir.resolve("cartella_inesistente/sub/test.db").toString();
        DatabaseManager dbManager = new DatabaseManager(percorsoInvalido);

        assertThrows(RuntimeException.class, dbManager::inizializzaArchiviazione);
    }

    private void assertTabellaEsiste(DatabaseMetaData metaData, String nomeTabella) throws SQLException {
        try (ResultSet rs = metaData.getTables(null, null, nomeTabella, null)) {
            assertTrue(rs.next(), "La tabella '" + nomeTabella + "' dovrebbe esistere");
        }
    }
}
