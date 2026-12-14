/**
 * @file DocenteService.java
 * @brief Definizione della classe DocenteService.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.DocenteDAOInterface;
import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Docente;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * @brief Classe di servizio per la gestione dei docenti del dipartimento.
 *
 * Si occupa di verificare che i dati dei docenti siano corretti,
 * mantiene aggiornata la mappa dei docenti in memoria e comunica con il DAO
 * per salvare o recuperare i dati dal meccanismo per la persistenza.
 *
 * @invariant docenteDAO != null
 * @invariant docenti != null
 * @invariant La mappa docenti non contiene elementi nulli né due docenti con la stessa email.
 */
public class DocenteService {
    private final DocenteDAOInterface docenteDAO; /**< Oggetto responsabile del salvataggio delle informazioni in maniera persistente. */
    private final Map<String, Docente> docenti; /**< Collezione di docenti presenti nel dipartimento universitario. */

    /**
     * @brief Costruttore della classe DocenteService, serve ad istanziare un nuovo oggetto della classe DocenteService.
     *
     * @pre docenteDAO != null
     * @post L'istanza di DocenteService è inizializzata con il DAO specificato e la mappa
     *       docenti contiene i dati caricati dalla persistenza.
     *
     * @param[in] docenteDAO Oggetto responsabile del salvataggio delle informazioni in maniera persistente.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto durante il caricamento iniziale.
     */
    public DocenteService(DocenteDAOInterface docenteDAO) throws DatabaseNonTrovatoException {
        this.docenteDAO = docenteDAO;
        this.docenti = docenteDAO.caricaTutti();
    }

    /**
     * @brief Restituisce una email istituzionale univoca da assegnare ad un docente.
     *
     * Genera l'indirizzo nel formato "iniziale.cognomeN@docenti.unisa.it" assegnando
     * il primo numero intero positivo disponibile a partire da 1 (es. "m.rossi1@docenti.unisa.it",
     * oppure "m.rossi4@docenti.unisa.it" se ne esistono già 3 con la stessa iniziale e cognome).
     *
     * @pre nome != null && !nome.trim().isEmpty() && cognome != null && !cognome.trim().isEmpty()
     * @post Restituisce una stringa email non nulla, non vuota e non ancora presente tra i docenti registrati.
     *
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @return Email istituzionale univoca.
     */
    private String generaEmail(String nome, String cognome) {
        String nomePulito = nome.trim().toLowerCase().replace(" ", "").replace("'", "");
        String cognomePulito = cognome.trim().toLowerCase().replace(" ", "").replace("'", "");
        String base = nomePulito.charAt(0) + "." + cognomePulito;

        int i = 1;
        while (true) {
            String mailCandidata = base + i + "@docenti.unisa.it";
            if (!docenti.containsKey(mailCandidata)) {
                return mailCandidata;
            }
            i++;
        }
    }

    /**
     * @brief Verifica la validità formale degli attributi anagrafici di un docente.
     *
     * @param[in] nome Nome del docente da validare.
     * @param[in] cognome Cognome del docente da validare.
     * @return true se nome e cognome sono validi, false altrimenti.
     */
    private boolean controlloAttributi(String nome, String cognome) {
        if (nome == null || nome.trim().isEmpty() || cognome == null || cognome.trim().isEmpty()) {
            return false;
        }
        if (!nome.matches("[\\p{L} ']+") || !cognome.matches("[\\p{L} ']+")) {
            return false;
        }
        return true;
    }

    /**
     * @brief Crea e aggiunge un nuovo docente alla mappa in memoria e al meccanismo per la persistenza.
     *
     * @post Se i dati sono validi, viene generata una nuova email univoca, il docente viene aggiunto
     *       alla mappa docenti e salvato tramite docenteDAO; in caso di eccezione, lo stato rimane invariato.
     *
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @throws ValidazioneException Se i dati inseriti non sono validi.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    public void aggiungiDocente(String nome, String cognome) throws ValidazioneException, DatabaseNonTrovatoException {
        if (!controlloAttributi(nome, cognome)) {
            throw new ValidazioneException("Dati inseriti non validi: verificare nome e cognome.");
        }

        String email = generaEmail(nome, cognome);
        Docente nuovoDocente = new Docente(email, nome.trim().toUpperCase(), cognome.trim().toUpperCase());

        docenteDAO.salva(nuovoDocente);
        docenti.put(email, nuovoDocente);
    }

    /**
     * @brief Aggiorna i dati anagrafici e rigenera l'email istituzionale di un docente esistente.
     *
     * @pre docente != null
     * @post Se i dati sono validi, il docente viene aggiornato
     *       in memoria (sostituendo la vecchia chiave nella mappa) e persistito tramite docenteDAO;
     *       in caso di eccezione, lo stato rimane invariato.
     *
     * @param[in] nome Nuovo nome da assegnare al docente.
     * @param[in] cognome Nuovo cognome da assegnare al docente.
     * @param[in] docente Oggetto Docente selezionato da modificare.
     * @return Il nuovo oggetto Docente aggiornato (con la nuova email istituzionale).
     * @throws ValidazioneException Se il docente non esiste o se i nuovi dati inseriti non sono validi.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    public Docente modificaDocente(String nome, String cognome, Docente docente) throws ValidazioneException, DatabaseNonTrovatoException {
        if (docente == null || !docenti.containsKey(docente.getEmail())) {
            throw new ValidazioneException("Docente da modificare non trovato.");
        }

        if (!controlloAttributi(nome, cognome)) {
            throw new ValidazioneException("Dati inseriti non validi: verificare nome e cognome.");
        }

        String vecchiaEmail = docente.getEmail();
        String nuovaEmail = generaEmail(nome, cognome);
        Docente docenteAggiornato = new Docente(nuovaEmail, nome.trim().toUpperCase(), cognome.trim().toUpperCase());

        docenteDAO.aggiornaConEmail(vecchiaEmail, docenteAggiornato);
        docenti.remove(vecchiaEmail);
        docenti.put(nuovaEmail, docenteAggiornato);

        return docenteAggiornato;
    }

    /**
     * @brief Elimina tutte le istanze di Docente presenti nella lista passata come parametro.
     *
     * @pre docentiDaEliminare != null && !docentiDaEliminare.isEmpty()
     * @post Il sistema di persistenza non contiene alcun docente presente nella lista passata come parametro.
     *
     * @param[in] docentiDaEliminare Lista contenente i docenti da eliminare.
     * @throws ValidazioneException Se la lista dei docenti da eliminare è nulla o vuota.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    public void eliminaDocenti(List<Docente> docentiDaEliminare) throws ValidazioneException, DatabaseNonTrovatoException {
        if (docentiDaEliminare == null || docentiDaEliminare.isEmpty()) {
            throw new ValidazioneException("Docenti da eliminare non validi.");
        }

        docenteDAO.elimina(docentiDaEliminare);
        for (Docente d : docentiDaEliminare) {
            docenti.remove(d.getEmail());
        }
    }

    /**
     * @brief Filtra e restituisce i docenti che contengono il testo cercato (nel nome o cognome).
     *
     * @post Restituisce una lista non nulla contenente tutti e soli i docenti in docenti che soddisfano il filtro di ricerca,
     *       senza modificare lo stato interno.
     *
     * @param[in] filtroTesto Stringa di testo da ricercare nei campi del docente (se vuoto o null, non applica filtri testuali).
     * @return Lista dei docenti che corrispondono ai criteri di ricerca (lista vuota se nessun docente soddisfa i requisiti).
     */
    public List<Docente> cercaDocenti(String filtroTesto) {
        List<Docente> tuttiOrdinati = getDocentiOrdinatiPerCognome();
        if (filtroTesto == null || filtroTesto.trim().isEmpty()) {
            return tuttiOrdinati;
        }
        String filtro = filtroTesto.trim().toLowerCase();

        List<Docente> risultati = new ArrayList<>();
        for (Docente d : tuttiOrdinati) {
            if (d != null) {
                if (d.getCognome().toLowerCase().contains(filtro)
                        || d.getNome().toLowerCase().contains(filtro)
                        || d.getEmail().toLowerCase().contains(filtro)) 
                {
                    risultati.add(d);
                }
            }
        }
        return risultati;
    }

    /**
     * @brief Ritorna una lista di docenti ordinata per cognome e poi nome.
     *
     * @post Restituisce una nuova lista non nulla contenente tutti i docenti ordinati alfabeticamente per cognome e nome,
     *       senza modificare l'ordine della mappa interna.
     *
     * @return Lista ordinata per cognome e nome dei docenti.
     */
    public List<Docente> getDocentiOrdinatiPerCognome() {
        List<Docente> docentiOrdinati = new ArrayList<>(docenti.values());

        docentiOrdinati.sort(Comparator.comparing(Docente::getCognome, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Docente::getNome, String.CASE_INSENSITIVE_ORDER));

        return docentiOrdinati;
    }

    /**
     * @brief Restituisce tutti i docenti presenti nel meccanismo per la persistenza.
     *
     * @post Restituisce una mappa non nulla contenente i docenti gestiti dal service.
     *
     * @return Mappa dei docenti presenti nel meccanismo per la persistenza.
     */
    public Map<String, Docente> getTuttiDocenti() {
        return docenti;
    }
}