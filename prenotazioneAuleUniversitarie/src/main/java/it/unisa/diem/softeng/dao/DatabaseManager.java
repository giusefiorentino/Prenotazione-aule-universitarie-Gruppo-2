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
 * 
 * @invariant storagePath != null && !storagePath.trim().isEmpty()
 */
public class DatabaseManager {
    private final String storagePath; /**< Percorso in cui viene salvato il file. */

    /**
     * @brief Costruttore della classe DatabaseManager, serve ad istanziare un nuovo oggetto della classe DatabaseManager.
     * 
     * @pre storagePath != null && !storagePath.trim().isEmpty()
     * @post Viene creata una nuova istanza valida di DatabaseManager con il percorso di archiviazione
     * impostato a storagePath.
     * 
     * @param[in] storagePath Contiene il percorso del file utilizzato per l'archiviazione persistente.
     */
    public DatabaseManager(String storagePath) {
        this.storagePath = storagePath;
    }

    /**
     * @brief Inizializza l'archivio persistente su file.
     * 
     * @post L'archivio persistente al percorso storagePath è stato creato (se non esistente) 
     * ed è pronto per le operazioni di lettura/scrittura.
     */
    public void inizializzaArchiviazione() {
        // Inizializzazione file o connessione DB
    }
}
