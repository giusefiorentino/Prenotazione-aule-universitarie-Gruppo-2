/**
 * @file PrenotazioneService.java
 * @brief   Definizione della classe PrenotazioneService.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.PrenotazioneDAOInterface;
import it.unisa.diem.softeng.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Classe di servizio per la gestione delle prenotazioni del dipartimento.
 *
 * Si occupa di verificare che i dati delle prenotazioni siano corretti (es. assenza di sovrapposizioni),
 * mantiene aggiornata la lista delle prenotazioni in memoria e comunica con il DAO
 * per salvare o recuperare i dati dal meccanismo per la persistenza.
 */
public class PrenotazioneService {
    private final PrenotazioneDAOInterface prenotazioneDAO; /**< Oggetto responsabile del salvataggio delle informazioni in maniera persistente. */
    private final List<Prenotazione> prenotazioni; /**< Collezione di prenotazioni presenti nel dipartimento universitario. */

    /**
     * @brief Costruttore della classe PrenotazioneService, serve ad istanziare un nuovo oggetto della classe PrenotazioneService.
     * 
     * @param[in] prenotazioneDAO Oggetto responsabile del salvataggio delle informazioni in maniera persistente.
     */
    public PrenotazioneService(PrenotazioneDAOInterface prenotazioneDAO) {
        this.prenotazioneDAO = prenotazioneDAO;
        this.prenotazioni = prenotazioneDAO.caricaTutti();
    }

    /**
     * @brief Inserisce una prenotazione all'interno del suo attributo prenotazioni e al meccanismo 
     * per la persistenza solo se è verificata la validità dei dati.
     * 
     * @param[in] prenotazione Oggetto che verrà potenzialmente inserito nella lista.
     * @throws ConflittoPrenotazioneException Viene lanciata se la prenotazione entra in conflitto 
     * (per aula o docente) con una già esistente.
     * @throws ValidazioneException Viene lanciata se i dati inseriti non sono corretti nella forma o nei valori.
     */
    public void inserisciPrenotazione(Prenotazione prenotazione) throws ConflittoPrenotazioneException, ValidazioneException {
        // Inserimento
    }

    /**
     * @brief Aggiorna i dati di una prenotazione già esistente nel meccanismo per la persistenza e nella lista,
     * individuandola tramite il suo id e sovrascrivendo gli altri attributi.
     * 
     * @param[in] prenotazione Oggetto Prenotazione contenente l'id della prenotazione da modificare e i nuovi valori degli attributi.
     * @throws ValidazioneException Viene lanciata se i dati inseriti non sono corretti nella forma o nei valori.
     * @throws ConflittoPrenotazioneException Viene lanciata se la prenotazione entra in conflitto
     * (per aula o docente) con una già esistente.
     */
    public void modificaPrenotazione(Prenotazione prenotazione) throws ConflittoPrenotazioneException, ValidazioneException {
        // Modifica
    }

    /**
     * @brief Elimina una prenotazione già esistente nel meccanismo per la persistenza e nella lista,
     * individuandola tramite il suo id.
     * 
     * @param[in] idPrenotazione Stringa contenente l'id della prenotazione da eliminare.
     */
    public void cancellaPrenotazioneSingola(String idPrenotazione) {
        // Cancellazione singola
    }

    /**
     * @brief Elimina dal meccanismo per la persistenza e dalla lista tutte le prenotazioni con attributo 
     * idPrenotazioneRicorrente uguale a quello passato come parametro.
     * 
     * @param[in] idPrenotazioneRicorrente Stringa contenente l'id della prenotazione ricorrente da eliminare.
     */
    public void cancellaPrenotazioniRicorrenti(String idPrenotazioneRicorrente) {
        // Cancellazione serie
    }

    /**
     * @brief Elimina tutte le prenotazioni associate a una specifica aula dal meccanismo
     * per la persistenza e dalla lista, individuandole tramite il codice dell'aula.
     * 
     * @param[in] idAula Codice identificativo univoco dell'aula utilizzata per individuare le prenotazioni da eliminare.
     */
    public void cancellaPrenotazioniPerAula(String idAula) {
        // Cancellazione a cascata
    }

    /**
     * @brief Elimina tutte le prenotazioni associate ad uno specifico docente dal meccanismo
     * per la persistenza e dalla lista, individuandole tramite l'email del docente.
     * 
     * @param[in] emailDocente Stringa rappresentativa dell'email univoca del docente
     * utilizzata per individuare le prenotazioni da eliminare.
     */
    public void cancellaPrenotazioniPerDocente(String emailDocente) {
        // Cancellazione a cascata
    }

    /**
     * @brief Verifica se esiste una sovrapposizione temporale nella data e fascia oraria indicate
     *        per l'aula o per il docente specificati.
     *
     * @param[in] aula Aula per cui verificare eventuali prenotazioni sovrapposte.
     * @param[in] docente Docente per cui verificare eventuali impegni contemporanei.
     * @param[in] data Data della prenotazione da controllare.
     * @param[in] oraInizio Ora di inizio della fascia oraria.
     * @param[in] oraFine Ora di fine della fascia oraria.
     * @param[in] idEscluso Identificativo di una prenotazione da ignorare durante il controllo
     * (utile in fase di modifica; può essere null per nuove prenotazioni).
     * @return true se viene rilevato almeno un conflitto (sull'aula o sul docente), false altrimenti.
     */
    public boolean verificaConflitto(Aula aula, Docente docente, LocalDate data, LocalTime oraInizio, LocalTime oraFine, String idEscluso) {
        return false;
    }

    /**
     * @brief Restituisce una lista contenente tutte le prenotazioni che rispettano i filtri passati come parametro.
     *        Le prenotazioni vengono filtrate solo per i parametri diversi da null; se tutti i parametri
     *        sono null, viene restituita l'intera lista delle prenotazioni esistenti.
     * 
     * @param[in] aula Aula per cui filtrare le prenotazioni (se null, non viene applicato alcun filtro sull'aula).
     * @param[in] docente Docente per cui filtrare le prenotazioni (se null, non viene applicato alcun filtro sul docente).
     * @return Lista delle prenotazioni filtrate (lista vuota se nessuna prenotazione soddisfa i criteri).
     * @see getTuttePrenotazioni()
     */
    public List<Prenotazione> filtraPrenotazioni(Aula aula, Docente docente) {
        return new ArrayList<>();
    }

    /**
     * @brief Restituisce tutte le prenotazioni presenti nel meccanismo per la persistenza.
     * 
     * @return lista delle prenotazioni presenti nel meccanismo per la persistenza.
     */
    public List<Prenotazione> getTuttePrenotazioni() {
        return prenotazioni;
    }
}
