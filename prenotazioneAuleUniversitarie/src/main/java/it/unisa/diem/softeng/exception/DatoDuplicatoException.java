/**
 * @file DatoDuplicatoException.java
 * @brief   Definizione della classe DatoDuplicatoException.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.exception;

/**
 * @brief Eccezione controllata che viene lanciata se il dato è già presente in elenco.
 */
public class DatoDuplicatoException extends Exception {
    
    /**
     * @brief Costruttore che istanzia un'eccezione senza messaggio.
     */
    public DatoDuplicatoException() {

    }
    
    /**
     * @brief Costruttore che istanzia un'eccezione con messaggio passato come parametro.
     * 
     * @param[in] msg Messaggio che spiega il motivo del lancio dell'eccezione.
     */
    public DatoDuplicatoException(String msg) {
        super(msg);
    }
}
