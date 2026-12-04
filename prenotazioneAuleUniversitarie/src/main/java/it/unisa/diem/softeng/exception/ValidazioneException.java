/**
 * @file ValidazioneException.java
 * @brief   Definizione della classe ValidazioneException.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.exception;

/**
 * @brief Eccezione controllata che viene lanciata se i dati inseriti non sono corretti nella forma o nei valori.
 */
public class ValidazioneException extends Exception {
    
    /**
     * @brief Costruttore che istanzia un'eccezione senza messaggio.
     */
    public ValidazioneException() {

    }

    /**
     * @brief Costruttore che istanzia un'eccezione con messaggio passato come parametro.
     * 
     * @param[in] msg Messaggio che spiega il motivo del lancio dell'eccezione.
     */
    public ValidazioneException(String msg) {
        super(msg);
    }
}
