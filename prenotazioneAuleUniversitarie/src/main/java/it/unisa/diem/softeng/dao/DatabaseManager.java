/**
 * @file DatabaseManager.java
 * @brief Definizione della classe DatabaseManager.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import java.io.File;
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
     *       convertito nel formato JDBC SQLite.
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
     * @throws DatabaseNonTrovatoException Se il file del database non esiste più o è vuoto.
     */
    public Connection getConnection() throws SQLException, DatabaseNonTrovatoException {
        if (storagePath != null && !storagePath.contains(":memory:")) {
            String percorsoFile = storagePath.substring("jdbc:sqlite:".length());
            File dbFile = new File(percorsoFile);
            if (!dbFile.exists() || !dbFile.isFile() || dbFile.length() == 0) {
                throw new DatabaseNonTrovatoException("Il file del database non esiste più: " + percorsoFile);
            }
        }
        return DriverManager.getConnection(storagePath);
    }

    /**
     * @brief Inizializza l'archivio persistente creando le tabelle nel database se non esistono.
     *
     * @post Il database al percorso storagePath è stato creato (se non esistente) e contiene
     *       le tabelle necessarie alle operazioni di lettura e scrittura.
     *
     * @throws RuntimeException Se si verifica un errore SQL durante la creazione delle tabelle.
     */
    public void inizializzaArchiviazione() {
        String sqlAule = "CREATE TABLE IF NOT EXISTS aule ("
                        + "id_aula TEXT PRIMARY KEY, "
                        + "nome TEXT NOT NULL, "
                        + "edificio TEXT NOT NULL, "
                        + "piano INTEGER NOT NULL, "
                        + "capienza INTEGER NOT NULL"
                        + ");";

        String sqlDocenti = "CREATE TABLE IF NOT EXISTS docenti ("
                        + "email TEXT PRIMARY KEY, "
                        + "nome TEXT NOT NULL, "
                        + "cognome TEXT NOT NULL"
                        + ");";

        String sqlPrenotazioni = "CREATE TABLE IF NOT EXISTS prenotazioni ("
                                + "id TEXT PRIMARY KEY, "
                                + "id_aula TEXT NOT NULL, "
                                + "email_docente TEXT NOT NULL, "
                                + "tipo_attivita TEXT NOT NULL, "
                                + "denominazione_corso TEXT NOT NULL, "
                                + "data TEXT NOT NULL, "
                                + "ora_inizio TEXT NOT NULL, "
                                + "ora_fine TEXT NOT NULL, "
                                + "ricorrente INTEGER NOT NULL, "
                                + "id_prenotazione_ricorrente TEXT, "
                                + "data_termine_ricorrente TEXT, "
                                + "FOREIGN KEY (id_aula) REFERENCES aule(id_aula), "
                                + "FOREIGN KEY (email_docente) REFERENCES docenti(email)"
                                + ");";

        try (Connection conn = DriverManager.getConnection(storagePath); Statement stmt = conn.createStatement()) {
            stmt.execute(sqlAule);
            stmt.execute(sqlDocenti);
            stmt.execute(sqlPrenotazioni);
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante l'inizializzazione del database: " + e.getMessage(), e);
        }
    }
}