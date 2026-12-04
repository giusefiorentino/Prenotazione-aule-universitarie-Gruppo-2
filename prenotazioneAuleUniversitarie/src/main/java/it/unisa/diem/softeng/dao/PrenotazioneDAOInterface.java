/**
 * @file PrenotazioneDAOInterface.java
 * @brief   Definizione dell'interfaccia PrenotazioneDAOInterface.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.model.Prenotazione;
import java.util.List;

/**
 * @brief Interfaccia che dichiara i metodi di salvataggio e caricamento degli oggetti di classe Prenotazione su
 * sistema di persistenza
 */
public interface PrenotazioneDAOInterface {
    
    /**
     * @brief Salva tutte le istanze delle prenotazioni presenti nella lista su sistema di persistenza.
     * 
     * @pre prenotazioni != null
     * @post Tutte le istanze di Prenotazione contenute nella lista prenotazioni sono state salvate nel sistema di persistenza.
     * 
     * @param[in] prenotazioni Lista di oggetti della classe Prenotazione
     */
    void salvaTutti(List<Prenotazione> prenotazioni);
    
    /**
     * @brief Restituisce una lista composta da tutte le istanze delle prenotazioni presenti sul sistema di persistenza.
     * 
     * @post Restituisce una lista non nulla (eventualmente vuota) 
     * contenente tutte le istanze di Prenotazione recuperate dal sistema di persistenza.
     * 
     * @return Lista contenente oggetti di tipo Prenotazione
     */
    List<Prenotazione> caricaTutti();
}
