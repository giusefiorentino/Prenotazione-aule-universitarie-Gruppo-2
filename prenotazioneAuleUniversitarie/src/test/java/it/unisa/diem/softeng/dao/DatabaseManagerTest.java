package it.unisa.diem.softeng.dao;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DatabaseManagerTest {

    private File tempDbFile;
    private String dbPath;

    @BeforeEach
    public void setUp() throws IOException {
        tempDbFile = File.createTempFile("test_db_manager_", ".db");
        dbPath = tempDbFile.getAbsolutePath();
    }

    @AfterEach
    public void tearDown() {
        if (tempDbFile != null && tempDbFile.exists()) {
            tempDbFile.delete();
        }
    }

    @Test
    public void testCostruttoreNonValido() {
        assertThrows(IllegalArgumentException.class, () -> new DatabaseManager(null));
        assertThrows(IllegalArgumentException.class, () -> new DatabaseManager(""));
        assertThrows(IllegalArgumentException.class, () -> new DatabaseManager("   "));
    }

    @Test
    public void testGetConnectionEInizializzaArchiviazione() throws SQLException {
        DatabaseManager dbManager = new DatabaseManager(dbPath);
        dbManager.inizializzaArchiviazione();

        try (Connection conn = dbManager.getConnection()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());

            DatabaseMetaData metaData = conn.getMetaData();
            try (ResultSet rsAule = metaData.getTables(null, null, "aule", null)) {
                assertTrue(rsAule.next());
            }
            try (ResultSet rsDocenti = metaData.getTables(null, null, "docenti", null)) {
                assertTrue(rsDocenti.next());
            }
            try (ResultSet rsPren = metaData.getTables(null, null, "prenotazioni", null)) {
                assertTrue(rsPren.next());
            }
        }
    }

    @Test
    public void testCostruttoreConPrefissoJdbc() throws SQLException {
        DatabaseManager dbManager = new DatabaseManager("jdbc:sqlite:" + dbPath);
        dbManager.inizializzaArchiviazione();
        try (Connection conn = dbManager.getConnection()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
        }
    }
}