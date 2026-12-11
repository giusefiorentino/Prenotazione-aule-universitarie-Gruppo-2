/**
 * @file DocenteService.java
 * @brief Definizione della classe DocenteService.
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
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * @brief Classe di servizio per la gestione dei docenti del dipartimento.
 *
 * Si occupa di verificare che i dati dei docenti siano corretti (es. assenza di duplicati),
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
     */
    public DocenteService(DocenteDAOInterface docenteDAO) {
        this.docenteDAO = docenteDAO;
        this.docenti = docenteDAO.caricaTutti();
    }

    /**
     * @brief Restituisce una email istituzionale univoca da assegnare ad un docente.
     *
     * Genera l'indirizzo nel formato "iniziale.cognomeN@studenti.unisa.it" assegnando
     * il primo numero intero positivo disponibile a partire da 1 (es. "m.rossi1@studenti.unisa.it",
     * oppure "m.rossi4@studenti.unisa.it" se ne esistono già 3 con la stessa iniziale e cognome).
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
        if(!nome.matches("[\\p{L} ]+") || !cognome.matches("[\\p{L} ]+")){
            return false;
        }
        return true;
    }

    /**
     * @brief Verifica se esiste già un docente con gli stessi dati anagrafici nella mappa.
     *
     * @param[in] nome Nome del docente da verificare.
     * @param[in] cognome Cognome del docente da verificare.
     * @param[in] emailDaIgnorare Email del docente da escludere dal controllo (null in fase di aggiunta).
     * @return true se esiste un duplicato, false altrimenti.
     */
    private boolean esisteDuplicato(String nome, String cognome, String emailDaIgnorare) {
        String nomePulito = nome.trim();
        String cognomePulito = cognome.trim();

        for (Docente d : docenti.values()) {
            if (emailDaIgnorare != null && emailDaIgnorare.equalsIgnoreCase(d.getEmail())) {
                ;
            } else {
                boolean stessoNome = d.getNome().trim().equalsIgnoreCase(nomePulito);
                boolean stessoCognome = d.getCognome().trim().equalsIgnoreCase(cognomePulito);

                if (stessoNome && stessoCognome) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * @brief Crea e aggiunge un nuovo docente alla mappa in memoria e al meccanismo per la persistenza.
     *
     * @post Se i dati sono validi e non duplicati, viene generata una nuova email univoca, il docente viene aggiunto
     *       alla mappa docenti e salvato tramite docenteDAO; in caso di eccezione, lo stato rimane invariato.
     *
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @throws DatoDuplicatoException Se esiste già un docente con lo stesso nome e cognome.
     * @throws ValidazioneException Se i dati inseriti non sono validi.
     */
    public void aggiungiDocente(String nome, String cognome) throws DatoDuplicatoException, ValidazioneException {
        if (!controlloAttributi(nome, cognome)) {
            throw new ValidazioneException("Dati inseriti non validi: verificare nome e cognome.");
        }

        if (esisteDuplicato(nome, cognome, null)) {
            throw new DatoDuplicatoException("Docente già esistente in elenco.");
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
     * @post Se i dati sono validi e non creano duplicati con altri docenti, il docente viene aggiornato
     *       in memoria (sostituendo la vecchia chiave nella mappa) e persistito tramite docenteDAO;
     *       in caso di eccezione, lo stato rimane invariato.
     *
     * @param[in] nome Nuovo nome da assegnare al docente.
     * @param[in] cognome Nuovo cognome da assegnare al docente.
     * @param[in] docente Oggetto Docente selezionato da modificare.
     * @return Il nuovo oggetto Docente aggiornato (con la nuova email istituzionale).
     * @throws ValidazioneException Se il docente non esiste o se i nuovi dati inseriti non sono validi.
     * @throws DatoDuplicatoException Se esiste già un altro docente con lo stesso nome e cognome.
     */
    public Docente modificaDocente(String nome, String cognome, Docente docente) throws ValidazioneException, DatoDuplicatoException {
        if (docente == null || !docenti.containsKey(docente.getEmail())) {
            throw new ValidazioneException("Docente da modificare non trovato.");
        }

        if (!controlloAttributi(nome, cognome)) {
            throw new ValidazioneException("Dati inseriti non validi: verificare nome e cognome.");
        }

        if (esisteDuplicato(nome, cognome, docente.getEmail())) {
            throw new DatoDuplicatoException("Docente già esistente.");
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
     * @brief Elimina un docente esistente dalla mappa in memoria e dal meccanismo per la persistenza.
     *
     * @pre docente != null
     * @post Il docente con email corrispondente non è più presente in docenti e la modifica è salvata tramite docenteDAO.
     *
     * @param[in] docente Oggetto Docente da eliminare.
     * @throws ValidazioneException Se il docente passato è nullo o non presente nel sistema.
     */
    public void eliminaDocente(Docente docente) throws ValidazioneException {
        if (docente == null || !docenti.containsKey(docente.getEmail())) {
            throw new ValidazioneException("Selezionare un docente valido da eliminare.");
        }

        docenteDAO.elimina(docente.getEmail());
        docenti.remove(docente.getEmail());
    }

    /**
     * @brief Filtra e restituisce i docenti che contengono il testo cercato (nel nome, cognome o email).
     *
     * @post Restituisce una lista non nulla contenente tutti e soli i docenti in docenti che soddisfano il filtro di ricerca,
     *       senza modificare lo stato interno.
     *
     * @param[in] filtroTesto Stringa di testo da ricercare nei campi del docente (se vuoto o null, non applica filtri testuali).
     * @return Lista dei docenti che corrispondono ai criteri di ricerca (lista vuota se nessun docente soddisfa i requisiti).
     */
    public List<Docente> cercaDocenti(String filtroTesto) {
        List<Docente> risultati = new ArrayList<>();
        String filtro = (filtroTesto == null) ? "" : filtroTesto.trim().toLowerCase();

        for (Docente d : docenti.values()) {
            boolean matchTesto = filtro.isEmpty()
                    || d.getNome().toLowerCase().contains(filtro)
                    || d.getCognome().toLowerCase().contains(filtro)
                    || d.getEmail().toLowerCase().contains(filtro);

            if (matchTesto) {
                risultati.add(d);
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