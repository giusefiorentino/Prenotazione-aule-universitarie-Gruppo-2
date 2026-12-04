/**
 * @file DatabaseManager.java
 * @brief   Definizione della classe DatabaseManager.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.dao;

/**
 * @brief Classe utilizzata per gestire il sistema di salvataggio persistente.
 * 
 * Conserva come attributo il percorso di salvataggio del file e permette di inizializzare l'archiviazione
 * su sistema di salvataggio permanente.
 */
public class DatabaseManager {
    private final String storagePath; /**< Percorso in cui viene salvato il file. */

    /**
     * @brief Costruttore della classe DatabaseManager, serve ad istanziare un nuovo oggetto della classe DatabaseManager.
     * 
     * @param[in] storagePath Contiene il percorso del file utilizzato per l'archiviazione persistente.
     */
    public DatabaseManager(String storagePath) {
        this.storagePath = storagePath;
    }

    /**
     * @brief Inizializza l'archivio persistente su file.
     */
    public void inizializzaArchiviazione() {
        // Inizializzazione file o connessione DB
    }
}
