/**
 * @file ConflittoPrenotazioneException.java
 * @brief   Definizione della classe ConflittoPrenotazioneException.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.exception;

/**
 * @brief Eccezione controllata che viene lanciata se la prenotazione entra in conflitto
 * (per aula o docente) con una già esistente.
 */
public class ConflittoPrenotazioneException extends Exception {
    
    /**
     * @brief Costruttore che istanzia un'eccezione senza messaggio.
     */
    public ConflittoPrenotazioneException() {
        
    }

    /**
     * @brief Costruttore che istanzia un'eccezione con messaggio passato come parametro.
     * 
     * @param[in] msg Messaggio che spiega il motivo del lancio dell'eccezione.
     */
    public ConflittoPrenotazioneException(String msg) {
        super(msg);
    }
}
