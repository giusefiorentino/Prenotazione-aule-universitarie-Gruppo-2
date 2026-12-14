/**
 * @file PrenotazioneDAOInterface.java
 * @brief Definizione dell'interfaccia PrenotazioneDAOInterface.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import it.unisa.diem.softeng.model.Prenotazione;
import java.util.List;
import java.util.Map;

/**
 * @brief Interfaccia che dichiara le operazioni CRUD di persistenza per gli oggetti di classe Prenotazione.
 */
public interface PrenotazioneDAOInterface {

    /**
     * @brief Salva una nuova istanza di Prenotazione nel sistema di persistenza.
     *
     * @pre prenotazione != null
     * @post L'istanza di Prenotazione passata come parametro è salvata in maniera persistente.
     *
     * @param[in] prenotazione Oggetto della classe Prenotazione da salvare.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    void salva(Prenotazione prenotazione) throws DatabaseNonTrovatoException;

    /**
     * @brief Aggiorna i dati di un'istanza di Prenotazione già presente nel sistema di persistenza.
     *
     * @pre prenotazione != null
     * @post I dati della prenotazione corrispondente all'id di prenotazione sono stati aggiornati nel sistema di persistenza.
     *
     * @param[in] prenotazione Oggetto della classe Prenotazione contenente l'id della prenotazione da aggiornare e i nuovi valori.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    void aggiorna(Prenotazione prenotazione) throws DatabaseNonTrovatoException;

    /**
     * @brief Elimina un'istanza di Prenotazione dal sistema di persistenza individuandola tramite il suo id.
     *
     * @pre id != null && !id.trim().isEmpty()
     * @post La prenotazione con identificativo pari a id non è più presente nel sistema di persistenza.
     *
     * @param[in] id Codice identificativo univoco della prenotazione da eliminare.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    void elimina(String id) throws DatabaseNonTrovatoException;

    /**
     * @brief Elimina tutte le istanze di Prenotazione presenti nella lista passata come parametro.
     *
     * @post Il sistema di persistenza non contiene alcuna prenotazione presente nella lista passata come parametro.
     *
     * @param[in] prenotazioni Lista contenente le prenotazioni da eliminare.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    void elimina(List<Prenotazione> prenotazioni) throws DatabaseNonTrovatoException;

    /**
     * @brief Restituisce una mappa composta da tutte le istanze delle prenotazioni presenti sul sistema di persistenza.
     *
     * @post Restituisce una mappa non nulla (eventualmente vuota)
     *       contenente tutte le istanze di Prenotazione recuperate dal sistema di persistenza, indicizzate per id.
     *
     * @return Mappa contenente oggetti di tipo Prenotazione associati al proprio identificativo.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    Map<String, Prenotazione> caricaTutti() throws DatabaseNonTrovatoException;
}