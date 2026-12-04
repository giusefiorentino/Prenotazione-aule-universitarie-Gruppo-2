/**
 * @file AulaDAO.java
 * @brief   Definizione della classe AulaDAO.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.AulaDAOInterface;
import it.unisa.diem.softeng.model.Aula;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Classe che implementa l'interfaccia AulaDAOInterface.
 * @see AulaDAOInterface
*/
public class AulaDAO implements AulaDAOInterface {
    private final String dbPath; /**< Percorso in cui viene salvato il file. */

    /**
     * @brief Costruttore della classe AulaDAO, serve ad istanziare un nuovo oggetto della classe AulaDAO.
     * 
     * @param[in] url Percorso del file o URL JDBC del database SQLite (non può essere nullo o vuoto).
     * @throws IllegalArgumentException Se il percorso del database è nullo o vuoto.
     */
    public AulaDAO(String url) {
        if (url == null || url.trim().isEmpty())
            throw new IllegalArgumentException("Il percorso del database non può essere nullo o vuoto");
        
        this.dbPath = url.startsWith("jdbc:sqlite:") ? url : "jdbc:sqlite:" + url;
    }

    /**
     * @brief Salva tutte le istanze delle aule presenti nella lista su sistema di persistenza.
     * 
     * @param[in] aule Lista di oggetti della classe Aula
     */
    @Override
    public void salvaTutti(List<Aula> aule) {
        // Implementazione salvataggio
    }

    /**
     * @brief Restituisce una lista composta da tutte le istanze delle aule presenti sul sistema di persistenza.
     * 
     * @return Lista contenente oggetti di tipo Aula
     */
    @Override
    public List<Aula> caricaTutti() {
        return new ArrayList<>();
    }
}
