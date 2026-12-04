/**
 * @file DocenteService.java
 * @brief   Definizione della classe DocenteService.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.DocenteDAOInterface;
import it.unisa.diem.softeng.exception.DatoDuplicatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Docente;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Classe di servizio per la gestione dei docenti del dipartimento.
 *
 * Si occupa di verificare che i dati dei docenti siano corretti (es. assenza di duplicati),
 * mantiene aggiornata la lista dei docenti in memoria e comunica con il DAO
 * per salvare o recuperare i dati dal meccanismo per la persistenza.
 * 
 * @invariant docenteDAO != null
 * @invariant docenti != null
 * @invariant La lista docenti non contiene elementi nulli né due docenti con la stessa email.
 */
public class DocenteService {
    private final DocenteDAOInterface docenteDAO; /**< Oggetto responsabile del salvataggio delle informazioni in maniera persistente. */
    private final List<Docente> docenti; /**< Collezione di docenti presenti nel dipartimento universitario. */

    /**
     * @brief Costruttore della classe DocenteService, serve ad istanziare un nuovo oggetto della classe DocenteService.
     * 
     * @pre docenteDAO != null
     * @post L'istanza di DocenteService è inizializzata con il DAO specificato e la lista
     * docenti contiene i dati caricati dalla persistenza.
     * 
     * @param[in] docenteDAO Oggetto responsabile del salvataggio delle informazioni in maniera persistente.
     */
    public DocenteService(DocenteDAOInterface docenteDAO) {
        this.docenteDAO = docenteDAO;
        this.docenti = docenteDAO.caricaTutti();
    }
    
    /**
     * @brief Restituisce una email istituzionale univoca da assegnare ad un docente.
     * 
     * @pre nome != null && !nome.trim().isEmpty() && cognome != null && !cognome.trim().isEmpty()
     * @post Restituisce una stringa email non nulla, non vuota e non ancora presente tra i docenti registrati.
     * 
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @return Email istituzionale univoca.
     */
    public String generaEmail(String nome, String cognome){
        //
        return "";
    }
    
    /**
     * @brief Aggiunge un docente al suo attributo docenti e al meccanismo per la persistenza solo
     * se è verificata la validità dei dati.
     * 
     * @pre docente != null
     * @post Se il docente è valido e non duplicato, viene aggiunto alla lista docenti e salvato tramite docenteDAO;
     * in caso di eccezione, lo stato di docenti rimane invariato.
     * 
     * @param[in] docente Oggetto che verrà potenzialmente inserito nella lista.
     * @throws DatoDuplicatoException Viene lanciata se il dato è già presente in elenco.
     * @throws ValidazioneException Viene lanciata se i dati inseriti non sono corretti nella forma o nei valori.
     */
    public void aggiungiDocente(Docente docente) throws DatoDuplicatoException, ValidazioneException {
        // Logica aggiunta
    }

    /**
     * @brief Aggiorna i dati di un docente già esistente nel meccanismo per la persistenza e nella lista,
     * individuandolo tramite la sua email e sovrascrivendo gli altri attributi.
     * 
     * @pre docente != null
     * @post Se i dati sono validi e l'email esiste in docenti, il docente corrispondente viene aggiornato
     * in memoria e salvato tramite docenteDAO; in caso di eccezione, lo stato rimane invariato.
     * 
     * @param[in] docente Oggetto Docente contenente la mail del docente da modificare e i nuovi valori degli attributi.
     * @throws ValidazioneException Viene lanciata se i dati inseriti non sono corretti nella forma o nei valori.
     */
    public void modificaDocente(Docente docente) throws ValidazioneException {
        // Logica modifica
    }

    /**
     * @brief Elimina un docente già esistente nel meccanismo per la persistenza e nella lista,
     * individuandolo tramite la sua email.
     * 
     * @pre docente != null
     * @post Il docente con email corrispondente non è più presente
     * nella lista docenti e la modifica è persistita tramite docenteDAO.
     * 
     * @param[in] docente Oggetto Docente contenente la mail del docente da eliminare.
     */
    public void eliminaDocente(Docente docente) {
        // Logica eliminazione
    }

    /**
     * @brief Filtra e restituisce i docenti che contengono il testo cercato (cognome o email).
     *
     * @post Restituisce una lista non nulla contenente tutti e soli i docenti in docenti che soddisfano il filtro di ricerca,
     * senza modificare lo stato interno.
     * 
     * @param[in] filtroTesto Stringa di testo da ricercare nei campi del docente (se vuoto o null, non applica filtri testuali).
     * @return Lista dei docenti che corrispondono ai criteri di ricerca (lista vuota se nessun docente soddisfa i requisiti).
     */
    public List<Docente> cercaDocenti(String filtroTesto) {
        return new ArrayList<>();
    }

    /**
     * @brief Ritorna una lista di docenti ordinata per cognome e poi nome.
     * 
     * @post Restituisce una nuova lista non nulla contenente tutti i docenti ordinati alfabeticamente per cognome e nome,
     * senza modificare l'ordine della lista interna.
     * 
     * @return Lista ordinata per cognome e nome dei docenti.
     */
    public List<Docente> getDocentiOrdinatiPerCognome() {
        return new ArrayList<>();
    }

    /**
     * @brief Restituisce tutti i docenti presenti nel meccanismo per la persistenza.
     * 
     * @post Restituisce una lista non nulla contenente i docenti gestiti dal service.
     * 
     * @return lista dei docenti presenti nel meccanismo per la persistenza.
     */
    public List<Docente> getTuttiDocenti() {
        return docenti;
    }
}
