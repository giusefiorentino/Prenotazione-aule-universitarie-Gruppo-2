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
 */
public class DocenteService {
    private final DocenteDAOInterface docenteDAO; /**< Oggetto responsabile del salvataggio delle informazioni in maniera persistente. */
    private final List<Docente> docenti; /**< Collezione di docenti presenti nel dipartimento universitario. */

    /**
     * @brief Costruttore della classe DocenteService, serve ad istanziare un nuovo oggetto della classe DocenteService.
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
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @return Email istituzionale univoca.
     */
    public String generaEmail(String nome, String cognome){
        //
        return "";
    }
    
    /**
     * @brief Aggiunge un docente al suo attributo docenti e al meccanismo per la persistenza solo se è verificata la validità dei dati.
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
     * @param[in] docente Oggetto Docente contenente la mail del docente da eliminare.
     */
    public void eliminaDocente(Docente docente) {
        // Logica eliminazione
    }

    /**
     * @brief Filtra e restituisce i docenti che contengono il testo cercato (cognome o email).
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
     * @return Lista ordinata per cognome e nome dei docenti.
     */
    public List<Docente> getDocentiOrdinatiPerCognome() {
        return new ArrayList<>();
    }

    /**
     * @brief Restituisce tutti i docenti presenti nel meccanismo per la persistenza.
     * 
     * @return lista dei docenti presenti nel meccanismo per la persistenza.
     */
    public List<Docente> getTuttiDocenti() {
        return docenti;
    }
}
