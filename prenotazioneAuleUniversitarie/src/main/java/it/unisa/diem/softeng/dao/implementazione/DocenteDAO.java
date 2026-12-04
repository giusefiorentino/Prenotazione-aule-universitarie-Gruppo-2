/**
 * @file DocenteDAO.java
 * @brief   Definizione della classe DocenteDAO.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.DocenteDAOInterface;
import it.unisa.diem.softeng.model.Docente;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Classe che implementa l'interfaccia DocenteDAOInterface.
 * @see DocenteDAOInterface
*/
public class DocenteDAO implements DocenteDAOInterface{
    private final String dbPath; /**< Percorso in cui viene salvato il file. */

    /**
     * @brief Costruttore della classe DocenteDAO, serve ad istanziare un nuovo oggetto della classe DocenteDAO.
     * 
     * @param[in] url Percorso del file o URL JDBC del database SQLite (non può essere nullo o vuoto).
     * @throws IllegalArgumentException Se il percorso del database è nullo o vuoto.
     */
    public DocenteDAO(String url) {
        if (url == null || url.trim().isEmpty())
            throw new IllegalArgumentException("Il percorso del database non può essere nullo o vuoto");
        
        this.dbPath = url.startsWith("jdbc:sqlite:") ? url : "jdbc:sqlite:" + url;
    }

    /**
     * @brief Salva tutte le istanze dei docenti presenti nella lista su sistema di persistenza.
     * 
     * @param[in] docenti Lista di oggetti della classe Docente
     */
    @Override
    public void salvaTutti(List<Docente> docenti) {
        // Implementazione salvataggio
    }

    /**
     * @brief Restituisce una lista composta da tutte le istanze dei docenti presenti sul sistema di persistenza.
     * 
     * @return Lista contenente oggetti di tipo Docente
     */
    @Override
    public List<Docente> caricaTutti() {
        return new ArrayList<>();
    }
}
