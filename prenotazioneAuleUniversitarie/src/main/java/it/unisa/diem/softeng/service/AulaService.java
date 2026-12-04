/**
 * @file AulaService.java
 * @brief   Definizione della classe AulaService.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.AulaDAOInterface;
import it.unisa.diem.softeng.exception.DatoDuplicatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Aula;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Classe di servizio per la gestione delle aule del dipartimento.
 *
 * Si occupa di verificare che i dati delle aule siano corretti (es. assenza di duplicati),
 * mantiene aggiornata la lista delle aule in memoria e comunica con il DAO
 * per salvare o recuperare i dati dal meccanismo per la persistenza.
 */
public class AulaService {
    private final AulaDAOInterface aulaDAO; /**< Oggetto responsabile del salvataggio delle informazioni in maniera persistente. */
    private final List<Aula> aule; /**< Collezione di aule presenti nel dipartimento universitario. */

    /**
     * @brief Costruttore della classe AulaService, serve ad istanziare un nuovo oggetto della classe AulaService.
     * 
     * @param[in] aulaDAO Oggetto responsabile del salvataggio delle informazioni in maniera persistente.
     */
    public AulaService(AulaDAOInterface aulaDAO) {
        this.aulaDAO = aulaDAO;
        this.aule = aulaDAO.caricaTutti();
    }
    
    /**
     * @brief Restituisce un codice identificativo univoco da assegnare ad un'aula.
     * 
     * @return Codice identificativo univoco.
     */
    public String generaID(){
        
        return "";
        
    }

    /**
     * @brief Aggiunge un'aula al suo attributo aule e al meccanismo per la persistenza solo se è verificata la validità dei dati.
     * 
     * @param[in] aula Oggetto che verrà potenzialmente inserito nella lista.
     * @throws DatoDuplicatoException Viene lanciata se il dato è già presente in elenco.
     * @throws ValidazioneException Viene lanciata se i dati inseriti non sono corretti nella forma o nei valori.
     */
    public void aggiungiAula(Aula aula) throws DatoDuplicatoException, ValidazioneException {
        // Logica aggiunta
    }

    /**
     * @brief Aggiorna i dati di un'aula già esistente nel meccanismo per la persistenza e nella lista,
     * individuandola tramite il suo id e sovrascrivendo gli altri attributi.
     * 
     * @param[in] aula Oggetto Aula contenente l'id dell'aula da modificare e i nuovi valori degli attributi.
     * @throws ValidazioneException Viene lanciata se i dati inseriti non sono corretti nella forma o nei valori..
     */
    public void modificaAula(Aula aula) throws ValidazioneException {
        // Logica modifica
    }

    /**
     * @brief Elimina un'aula già esistente nel meccanismo per la persistenza e nella lista,
     * individuandola tramite il suo id.
     * 
     * @param[in] aula Oggetto Aula contenente l'id dell'aula da eliminare.
     */
    public void eliminaAula(Aula aula) {
        // Logica eliminazione
    }

    /**
     * @brief Filtra e restituisce le aule che contengono il testo cercato (nel nome o edificio)
     *        e che soddisfano la capienza minima richiesta.
     *
     * @param[in] filtroTesto Stringa di testo da ricercare nei campi dell'aula (se vuoto o null, non applica filtri testuali).
     * @param[in] capienzaMinima Numero minimo di posti che l'aula deve avere.
     * @return Lista delle aule che corrispondono ai criteri di ricerca (lista vuota se nessuna aula soddisfa i requisiti).
     */
    public List<Aula> cercaAule(String filtroTesto, int capienzaMinima) {
        return new ArrayList<>();
    }
    
    /**
     * @brief Cerca le aule disponibili in una determinata data, potendo specificare ora di inizio, fine.
     * Viene passata come parametro anche la lista delle aule occupate.
     * 
     * @param[in] data Data per cui verificare la disponibilità delle aule.
     * @param[in] oraInizio Ora d'inizio della fascia oraria richiesta.
     * @param[in] oraFine Ora di fine della fascia oraria richiesta.
     * @param[in] idAuleOccupate Codici identificativi univoci delle aule occupate per data e fascia oraria richiesta.
     * @return Lista delle aule disponibili in data e fascia oraria richiesta.
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine, List<String> idAuleOccupate) {
        return new ArrayList<>();
    }

    /**
     * @brief Restituisce tutte le aule presenti nel meccanismo per la persistenza.
     * 
     * @return lista delle aule presenti nel meccanismo per la persistenza.
     */
    public List<Aula> getTutteAule() {
        return aule;
    }
}
