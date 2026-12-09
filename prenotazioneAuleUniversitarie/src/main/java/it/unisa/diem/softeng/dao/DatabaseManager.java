/**
 * @file DatabaseManager.java
 * @brief Definizione della classe DatabaseManager.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * @brief Classe utilizzata per gestire il sistema di salvataggio persistente.
 *
 * Conserva come attributo il percorso di salvataggio del database SQLite, permette di ottenere
 * una connessione attiva e di inizializzare le tabelle necessarie all'archiviazione.
 *
 * @invariant storagePath != null && storagePath.startsWith("jdbc:sqlite:") && storagePath.length() > "jdbc:sqlite:".length()
 */
public class DatabaseManager {
    private final String storagePath; /**< Percorso JDBC del database SQLite. */

    /**
     * @brief Costruttore della classe DatabaseManager, serve ad istanziare un nuovo oggetto della classe DatabaseManager.
     *
     * @pre storagePath != null && !storagePath.trim().isEmpty()
     * @post Viene creata una nuova istanza valida di DatabaseManager con il percorso di archiviazione
     *       normalizzato nel formato JDBC SQLite.
     *
     * @param[in] storagePath Contiene il percorso del file utilizzato per l'archiviazione persistente.
     * @throws IllegalArgumentException Se il percorso del database è nullo o vuoto.
     */
    public DatabaseManager(String storagePath) {
        if (storagePath == null || storagePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Il percorso del database non può essere nullo o vuoto");
        }
        this.storagePath = storagePath.startsWith("jdbc:sqlite:") ? storagePath : "jdbc:sqlite:" + storagePath;
    }

    /**
     * @brief Apre e restituisce una connessione al database SQLite.
     *
     * @post Restituisce una connessione valida e aperta verso il database indicato da storagePath.
     *
     * @return Oggetto Connection verso il database SQLite.
     * @throws SQLException Se si verifica un errore durante l'apertura della connessione.
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(storagePath);
    }

    /**
     * @brief Inizializza l'archivio persistente creando le tabelle nel database se non esistono.
     *
     * @post Il database al percorso storagePath è stato creato (se non esistente) e contiene
     *       le tabelle necessarie alle operazioni di lettura e scrittura.
     */
    public void inizializzaArchiviazione() {
        String sqlAule = "CREATE TABLE IF NOT EXISTS aule ("
                       + "id_aula TEXT PRIMARY KEY, "
                       + "nome TEXT NOT NULL, "
                       + "edificio TEXT NOT NULL, "
                       + "piano INTEGER NOT NULL, "
                       + "capienza INTEGER NOT NULL"
                       + ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlAule);
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante l'inizializzazione del database: " + e.getMessage(), e);
        }
    }
}