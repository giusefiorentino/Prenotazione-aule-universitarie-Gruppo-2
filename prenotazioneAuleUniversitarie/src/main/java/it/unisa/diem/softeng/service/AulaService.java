/**
 * @file AulaService.java
 * @brief Definizione della classe AulaService.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.AulaDAOInterface;
import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import it.unisa.diem.softeng.exception.DatoDuplicatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Aula;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @brief Classe di servizio per la gestione delle aule del dipartimento.
 *
 * Si occupa di verificare che i dati delle aule siano corretti (es. assenza di duplicati),
 * mantiene aggiornata la lista delle aule in memoria e comunica con il DAO
 * per salvare o recuperare i dati dal meccanismo per la persistenza.
 *
 * @invariant aulaDAO != null
 * @invariant aule != null
 * @invariant La mappa aule non contiene elementi nulli né due aule con lo stesso id.
 */
public class AulaService {
    private final AulaDAOInterface aulaDAO; /**< Oggetto responsabile del salvataggio delle informazioni in maniera persistente. */
    private final Map<String, Aula> aule; /**< Collezione di aule presenti nel dipartimento universitario. */

    /**
     * @brief Costruttore della classe AulaService, serve ad istanziare un nuovo oggetto della classe AulaService.
     *
     * @pre aulaDAO != null
     * @post L'istanza di AulaService è inizializzata con il DAO specificato e la mappa aule contiene i dati caricati dalla persistenza.
     *
     * @param[in] aulaDAO Oggetto responsabile del salvataggio delle informazioni in maniera persistente.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto durante il caricamento iniziale.
     */
    public AulaService(AulaDAOInterface aulaDAO) throws DatabaseNonTrovatoException {
        this.aulaDAO = aulaDAO;
        this.aule = aulaDAO.caricaTutti();
    }

    /**
     * @brief Restituisce il primo codice identificativo sequenziale disponibile nel formato "AULA-XXXX".
     *
     * Cerca il numero intero positivo più piccolo non ancora presente come chiave nella mappa aule
     * (es. se esistono AULA-0001, AULA-0002 e AULA-0004, restituisce AULA-0003).
     *
     * @post Restituisce una stringa non nulla nel formato "AULA-XXXX" non ancora utilizzata come chiave in aule.
     *
     * @return Codice identificativo univoco più piccolo disponibile.
     */
    private String generaID() {
        int numero = 1;
        while (true) {
            String idCandidato = String.format("AULA-%04d", numero);
            if (!aule.containsKey(idCandidato)) {
                return idCandidato;
            }
            numero++;
        }
    }

    /**
     * @brief Verifica la validità formale degli attributi di un'aula.
     *
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Edificio in cui si trova l'aula.
     * @param[in] capienza Numero massimo di posti.
     * @return true se tutti gli attributi sono validi, false altrimenti.
     */
    private boolean controlloAttributi(String nome, String edificio, int capienza) {
        if (nome == null || nome.trim().isEmpty() || edificio == null || edificio.trim().isEmpty() || capienza < 1) {
            return false;
        }
        return true;
    }

    /**
     * @brief Verifica se esiste già un'aula con lo stesso nome, edificio e piano.
     *
     * @param[in] nome Nome dell'aula da controllare.
     * @param[in] edificio Edificio dell'aula da controllare.
     * @param[in] piano Piano dell'aula da controllare.
     * @param[in] idDaIgnorare Identificativo dell'aula da escludere dal controllo (null in fase di creazione).
     * @return true se esiste un'altra aula con gli stessi dati, false altrimenti.
     */
    private boolean esisteDuplicato(String nome, String edificio, int piano, String idDaIgnorare) {
        String nomePulito = nome.trim();
        String edificioPulito = edificio.trim();

        for (Aula a : aule.values()) {
            if (idDaIgnorare != null && idDaIgnorare.equals(a.getId())) {
                ;
            } else {
                boolean stessoNome = a.getNome().trim().equalsIgnoreCase(nomePulito);
                boolean stessoEdificio = a.getEdificio().trim().equalsIgnoreCase(edificioPulito);
                boolean stessoPiano = (a.getPiano() == piano);

                if (stessoNome && stessoEdificio && stessoPiano) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * @brief Crea e aggiunge una nuova aula alla mappa in memoria e al meccanismo per la persistenza.
     *
     * @post Se i dati sono validi e non duplicati, viene generato un nuovo ID univoco, l'aula viene aggiunta
     *       alla mappa aule e salvata tramite aulaDAO; in caso di eccezione, lo stato rimane invariato.
     *
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Edificio dell'aula.
     * @param[in] piano Piano dell'aula.
     * @param[in] capienza Capienza massima dell'aula.
     * @throws DatoDuplicatoException Se esiste già un'aula con lo stesso nome, edificio e piano.
     * @throws ValidazioneException Se i dati inseriti non sono validi.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    public void aggiungiAula(String nome, String edificio, int piano, int capienza) throws DatoDuplicatoException, ValidazioneException, DatabaseNonTrovatoException {
        if (!controlloAttributi(nome, edificio, capienza)) {
            throw new ValidazioneException("Dati inseriti non validi: verificare nome, edificio e capienza.");
        }

        if (esisteDuplicato(nome, edificio, piano, null)) {
            throw new DatoDuplicatoException("Aula già esistente nello stesso edificio e piano.");
        }

        String idAula = generaID();
        Aula nuovaAula = new Aula(idAula, nome.trim().toUpperCase(), edificio.trim().toUpperCase(), piano, capienza);

        aulaDAO.salva(nuovaAula);
        aule.put(idAula, nuovaAula);
    }

    /**
     * @brief Aggiorna i dati di un'aula già esistente mantenendo invariato il suo ID.
     *
     * @pre aula != null
     * @post Se i dati sono validi e non creano duplicati con altre aule, l'aula viene aggiornata
     *       in memoria e persistita tramite aulaDAO; in caso di eccezione, lo stato rimane invariato.
     *
     * @param[in] nome Nuovo nome dell'aula.
     * @param[in] edificio Nuovo edificio dell'aula.
     * @param[in] piano Nuovo piano dell'aula.
     * @param[in] capienza Nuova capienza dell'aula.
     * @param[in] aula Oggetto Aula selezionato da modificare.
     * @return Il nuovo oggetto Aula aggiornato.
     * @throws DatoDuplicatoException Se i nuovi dati coincidono con un'altra aula già presente.
     * @throws ValidazioneException Se i dati inseriti non sono validi o l'aula non esiste.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    public Aula modificaAula(String nome, String edificio, int piano, int capienza, Aula aula) throws DatoDuplicatoException, ValidazioneException, DatabaseNonTrovatoException {
        if (aula == null || !aule.containsKey(aula.getId())) {
            throw new ValidazioneException("Aula da modificare non trovata.");
        }

        if (!controlloAttributi(nome, edificio, capienza)) {
            throw new ValidazioneException("Dati inseriti non validi: verificare nome, edificio e capienza.");
        }

        if (esisteDuplicato(nome, edificio, piano, aula.getId())) {
            throw new DatoDuplicatoException("Aula già esistente nello stesso edificio e piano.");
        }

        Aula aulaAggiornata = new Aula(aula.getId(), nome.trim().toUpperCase(), edificio.trim().toUpperCase(), piano, capienza);
        aulaDAO.aggiorna(aulaAggiornata);
        aule.put(aula.getId(), aulaAggiornata);

        return aulaAggiornata;
    }

    /**
     * @brief Elimina tutte le istanze di Aula presenti nella lista passata come parametro.
     *
     * @pre auleDaEliminare != null && !auleDaEliminare.isEmpty()
     * @post Il sistema di persistenza non contiene alcuna aula presente nella lista passata come parametro.
     *
     * @param[in] auleDaEliminare Lista contenente le aule da eliminare.
     * @throws ValidazioneException Se la lista delle aule da eliminare è nulla o vuota.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    public void eliminaAule(List<Aula> auleDaEliminare) throws ValidazioneException, DatabaseNonTrovatoException {
        if (auleDaEliminare == null || auleDaEliminare.isEmpty()) {
            throw new ValidazioneException("Aule da eliminare non valide.");
        }

        aulaDAO.elimina(auleDaEliminare);
        for (Aula a : auleDaEliminare) {
            aule.remove(a.getId());
        }
    }

    /**
     * @brief Filtra e restituisce le aule che contengono il testo cercato (nell'ID, nome o edificio)
     *        e che soddisfano la capienza minima richiesta.
     *
     * @pre capienzaMinima >= 0
     * @post Restituisce una lista non nulla contenente tutte e sole le aule in aule che soddisfano i criteri di ricerca, senza modificare lo stato interno.
     *
     * @param[in] filtroTesto Stringa di testo da ricercare nei campi dell'aula (se vuoto o null, non applica filtri testuali).
     * @param[in] capienzaMinima Numero minimo di posti che l'aula deve avere.
     * @return Lista delle aule che corrispondono ai criteri di ricerca (lista vuota se nessuna aula soddisfa i requisiti).
     */
    public List<Aula> cercaAule(String filtroTesto, int capienzaMinima) {
        List<Aula> risultati = new ArrayList<>();
        String filtro = (filtroTesto == null) ? "" : filtroTesto.trim().toLowerCase();

        for (Aula a : aule.values()) {
            if (a.getCapienza() >= capienzaMinima) {
                boolean matchTesto = filtro.isEmpty() || a.getId().toLowerCase().contains(filtro) || a.getNome().toLowerCase().contains(filtro) || a.getEdificio().toLowerCase().contains(filtro);

                if (matchTesto) {
                    risultati.add(a);
                }
            }
        }

        return risultati;
    }

    /**
     * @brief Cerca le aule disponibili in una determinata data, potendo specificare ora di inizio e fine.
     *        Viene passata come parametro anche la lista delle aule occupate.
     *
     * @pre data != null && oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine) && idAuleOccupate != null
     * @post Restituisce una lista non nulla delle aule il cui id non è presente in idAuleOccupate, senza modificare lo stato interno.
     *
     * @param[in] data Data per cui verificare la disponibilità delle aule.
     * @param[in] oraInizio Ora d'inizio della fascia oraria richiesta.
     * @param[in] oraFine Ora di fine della fascia oraria richiesta.
     * @param[in] idAuleOccupate Codici identificativi univoci delle aule occupate per data e fascia oraria richiesta.
     * @return Lista delle aule disponibili in data e fascia oraria richiesta.
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine, List<String> idAuleOccupate) {
        List<Aula> auleDisponibili = new ArrayList<>();
        for (Aula a : aule.values()) {
            if (!idAuleOccupate.contains(a.getId())) {
                auleDisponibili.add(a);
            }
        }
        return auleDisponibili;
    }

    /**
     * @brief Filtra le aule in base al testo, alla capienza minima e/o alla disponibilità oraria.
     *
     * @pre capienzaMinima >= 0
     * @post Restituisce la lista delle aule che soddisfano tutti i criteri impostati, senza modificare lo stato interno.
     *
     * @param[in] filtroTesto Testo da ricercare in ID, nome o edificio (null o vuoto per nessun filtro testuale).
     * @param[in] capienzaMinima Numero minimo di posti richiesti (0 se non filtrato per capienza).
     * @param[in] idAuleOccupate Lista degli ID delle aule occupate nella fascia oraria richiesta (null se il filtro orario non è attivo).
     * @return Lista delle aule filtrate.
     */
    public List<Aula> filtraAule(String filtroTesto, int capienzaMinima, List<String> idAuleOccupate) {
        List<Aula> candidate = cercaAule(filtroTesto, capienzaMinima);
        if (idAuleOccupate == null) {
            return candidate;
        }
        List<Aula> risultati = new ArrayList<>();
        for (Aula a : candidate) {
            if (!idAuleOccupate.contains(a.getId())) {
                risultati.add(a);
            }
        }
        return risultati;
    }

    /**
     * @brief Restituisce tutte le aule presenti nel meccanismo per la persistenza.
     *
     * @post Restituisce una mappa non nulla contenente le aule gestite dal service.
     *
     * @return Mappa delle aule presenti nel meccanismo per la persistenza.
     */
    public Map<String, Aula> getTutteAule() {
        return aule;
    }
}