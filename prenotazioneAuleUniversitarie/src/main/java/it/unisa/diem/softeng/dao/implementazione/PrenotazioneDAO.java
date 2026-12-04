/**
 * @file PrenotazioneDAO.java
 * @brief   Definizione della classe PrenotazioneDAO.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.PrenotazioneDAOInterface;
import it.unisa.diem.softeng.model.Prenotazione;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Classe che implementa l'interfaccia PrenotazioneDAOInterface.
 * @see PrenotazioneDAOInterface
*/
public class PrenotazioneDAO implements PrenotazioneDAOInterface {
    private final String dbPath; /**< Percorso in cui viene salvato il file. */

    /**
     * @brief Costruttore della classe PrenotazioneDAO, serve ad istanziare un nuovo oggetto della classe PrenotazioneDAO.
     * 
     * @param[in] url Percorso del file o URL JDBC del database SQLite (non può essere nullo o vuoto).
     * @throws IllegalArgumentException Se il percorso del database è nullo o vuoto.
     */
    public PrenotazioneDAO(String url) {
        if (url == null || url.trim().isEmpty())
            throw new IllegalArgumentException("Il percorso del database non può essere nullo o vuoto");
        
        this.dbPath = url.startsWith("jdbc:sqlite:") ? url : "jdbc:sqlite:" + url;
    }

    /**
     * @brief Salva tutte le istanze delle prenotazioni presenti nella lista su sistema di persistenza.
     * 
     * @param[in] prenotazioni Lista di oggetti della classe Prenotazione
     */
    @Override
    public void salvaTutti(List<Prenotazione> prenotazioni) {
        // Implementazione salvataggio
    }

    /**
     * @brief Restituisce una lista composta da tutte le istanze delle prenotazioni presenti sul sistema di persistenza.
     * 
     * @return Lista contenente oggetti di tipo Prenotazione
     */
    @Override
    public List<Prenotazione> caricaTutti() {
        return new ArrayList<>();
    }
}
