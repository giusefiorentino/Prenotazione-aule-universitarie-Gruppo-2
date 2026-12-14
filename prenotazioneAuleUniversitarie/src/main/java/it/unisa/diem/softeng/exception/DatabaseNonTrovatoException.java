/**
 * @file DatabaseNonTrovatoException.java
 * @brief   Definizione della classe DatabaseNonTrovatoException.java
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.exception;

/**
 * @brief Eccezione controllata che viene lanciata se il database non viene trovato.
 */
public class DatabaseNonTrovatoException extends Exception {
    
    /**
     * @brief Costruttore che istanzia un'eccezione senza messaggio.
     */
    public DatabaseNonTrovatoException(){
        
    }
    
    /**
     * @brief Costruttore che istanzia un'eccezione con messaggio passato come parametro.
     * 
     * @param[in] msg Messaggio che spiega il motivo del lancio dell'eccezione.
     */
    public DatabaseNonTrovatoException(String message) {
        super(message);
    }
}