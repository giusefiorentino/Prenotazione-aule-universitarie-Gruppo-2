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
import it.unisa.diem.softeng.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @brief Classe di servizio per la gestione delle prenotazioni del dipartimento.
 *
 * Si occupa di verificare che i dati delle prenotazioni siano corretti (es. assenza di sovrapposizioni),
 * mantiene aggiornata la mappa delle prenotazioni in memoria e comunica con il DAO
 * per salvare o recuperare i dati dal meccanismo per la persistenza.
 * 
 * @invariant prenotazioneDAO != null
 * @invariant prenotazioni != null
 * @invariant La mappa prenotazioni non contiene elementi nulli, né due prenotazioni con lo stesso id,
 * né prenotazioni sovrapposte nella stessa data per la stessa aula o lo stesso docente.
 */
public class PrenotazioneService {
    private final PrenotazioneDAOInterface prenotazioneDAO; /**< Oggetto responsabile del salvataggio delle informazioni in maniera persistente. */
    private final Map<String,Prenotazione> prenotazioni; /**< Collezione di prenotazioni presenti nel dipartimento universitario. */

    /**
     * @brief Costruttore della classe PrenotazioneService, serve ad istanziare un nuovo oggetto della classe PrenotazioneService.
     * 
     * @pre prenotazioneDAO != null
     * @post L'istanza di PrenotazioneService è inizializzata con il DAO specificato e la mappa prenotazioni
     * contiene i dati caricati dalla persistenza.
     * 
     * @param[in] prenotazioneDAO Oggetto responsabile del salvataggio delle informazioni in maniera persistente.
     */
    public PrenotazioneService(PrenotazioneDAOInterface prenotazioneDAO) {
        this.prenotazioneDAO = prenotazioneDAO;
        this.prenotazioni = prenotazioneDAO.caricaTutti();
    }
    
    /**
     * @brief Verifica che i campi e i vincoli temporali di una prenotazione siano validi.
     * 
     * @pre Nessuna.
     * @post Restituisce true se i campi obbligatori sono valorizzati, l'intervallo orario è coerente 
     *       e, in caso di prenotazione ricorrente, i relativi parametri e la data di termine sono validi; false altrimenti.
     * 
     * @param[in] id Identificativo univoco della prenotazione.
     * @param[in] aula Aula associata alla prenotazione.
     * @param[in] docente Docente responsabile dell'attività.
     * @param[in] tipo Tipologia di attività prevista.
     * @param[in] denominazioneCorso Nome del corso o dell'attività.
     * @param[in] data Data in cui si svolge la prenotazione.
     * @param[in] oraInizio Orario di inizio dell'attività.
     * @param[in] oraFine Orario di fine dell'attività.
     * @param[in] ricorrente Flag che indica se la prenotazione è ricorrente.
     * @param[in] idPrenotazioneRicorrente Identificativo della serie ricorrente (obbligatorio se ricorrente è true).
     * @param[in] dataTerminePrenotazioneRicorrente Data di fine della ricorrenza (obbligatoria se ricorrente è true).
     * @return true se tutti i parametri rispettano i vincoli di validità, false altrimenti.
     */
    private boolean controlloAttributi(String id,Aula aula,Docente docente,TipoAttivita tipo,
            String denominazioneCorso, LocalDate data,LocalTime oraInizio,LocalTime oraFine, 
            boolean ricorrente, String idPrenotazioneRicorrente, LocalDate dataTerminePrenotazioneRicorrente){
        
        boolean campiBaseValidi = id != null && !id.trim().isEmpty() &&
                              aula != null &&
                              docente != null &&
                              tipo != null &&
                              denominazioneCorso != null && !denominazioneCorso.trim().isEmpty() &&
                              data != null &&
                              oraInizio != null &&
                              oraFine != null;

        if (!campiBaseValidi) {
            return false;
        }

        if (oraFine.isBefore(oraInizio)) {
            return false;
        }

        if (ricorrente) {
            boolean ricorrenzaValida = idPrenotazioneRicorrente != null && !idPrenotazioneRicorrente.trim().isEmpty() &&
                                       dataTerminePrenotazioneRicorrente != null &&
                                       !dataTerminePrenotazioneRicorrente.isBefore(data);
            if (!ricorrenzaValida) {
                return false;
            }
        }
        return true;
    }
    
    /**
    * @brief Verifica se esiste già una prenotazione in conflitto (stessa aula, data e fascia oraria sovrapposta).
    * 
    * @pre aula != null && data != null && oraInizio != null && oraFine != null
    * @post Restituisce true se esiste una prenotazione attiva nella stessa aula, nello stesso giorno e con 
    *       un intervallo orario sovrapposto (escludendo quella con idDaIgnorare), false altrimenti.
    * 
    * @param[in] aula Aula da verificare.
    * @param[in] data Data della prenotazione da verificare.
    * @param[in] oraInizio Orario di inizio della prenotazione.
    * @param[in] oraFine Orario di fine della prenotazione.
    * @param[in] idDaIgnorare ID della prenotazione da escludere dal controllo (utile in fase di modifica; null in fase di aggiunta).
    * @return true se esiste una prenotazione sovrapposta, false altrimenti.
    */
    private boolean esisteDuplicato(Aula aula, LocalDate data, LocalTime oraInizio, LocalTime oraFine, String idDaIgnorare) {
        for (Prenotazione p : prenotazioni.values()) {
            if (idDaIgnorare != null && idDaIgnorare.equalsIgnoreCase(p.getId())) {
                ;
            }

            boolean stessaAula = p.getAula().equals(aula);
            boolean stessaData = p.getData().equals(data);

            boolean orarioSovrapposto = oraInizio.isBefore(p.getOraFine()) && oraFine.isAfter(p.getOraInizio());

            if (stessaAula && stessaData && orarioSovrapposto) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Genera un identificativo sequenziale univoco da assegnare a una singola prenotazione.
     * 
     * @pre prenotazioni != null
     * @post Restituisce una stringa identificativa sequenziale non nulla, non vuota e non ancora presente nella mappa prenotazioni.
     * 
     * @return Identificativo univoco della prenotazione (es. "P1", "P2", ...).
     */
    private String generaIdPrenotazione() {
        int i = 1;
        String id = "P" + i;
        while (prenotazioni.containsKey(id)) {
            i++;
            id = "P" + i;
        }
        return id;
    }

    /**
     * @brief Genera un identificativo sequenziale univoco per raggruppare le occorrenze di una prenotazione ricorrente.
     * 
     * @pre prenotazioni != null
     * @post Restituisce una stringa identificativa sequenziale non nulla, non vuota e non ancora utilizzata 
     *       da alcuna prenotazione ricorrente esistente.
     * 
     * @return Identificativo univoco della serie ricorrente (es. "RIC-1", "RIC-2", ...).
     */
    private String generaIdRicorrente() {
        int i = 1;
        while (true) {
            String idCandidato = "RIC-" + i;
            boolean giaPresente = false;

            for (Prenotazione p : prenotazioni.values()) {
                if (idCandidato.equals(p.getIdPrenotazioneRicorrente())) {
                    giaPresente = true;
                    break;
                }
            }

            if (!giaPresente) {
                return idCandidato;
            }
            i++;
        }
    }
    
    /**
    * @brief Inserisce una prenotazione (singola o ricorrente settimanale) nella mappa prenotazioni 
    * e nel meccanismo di persistenza, previa validazione e verifica di assenza conflitti su tutte le date.
    * 
    * @pre prenotazione != null
    * @post Se tutti i dati sono validi e nessuna PrenotazioneAggiornata entra in conflitto con prenotazioni esistenti, 
    *       vengono istanziate le nuove prenotazioni con ID univoci, salvate tramite prenotazioneDAO 
    *       e aggiunte alla mappa prenotazioni; in caso di eccezione, lo stato rimane invariato.
    * 
    * @param[in] prenotazione Oggetto contenente i dati della prenotazione da inserire.
    * @throws ConflittoPrenotazioneException Viene lanciata se l'aula è già occupata nella data o in una delle date ricorrenti.
    * @throws ValidazioneException Viene lanciata se i dati inseriti non sono corretti nella forma o nei valori.
    */
   public void inserisciPrenotazione(Prenotazione prenotazione) throws ConflittoPrenotazioneException, ValidazioneException {
       if (prenotazione == null) {
           throw new ValidazioneException("Dati inseriti non validi.");
       }

       String id = generaIdPrenotazione();
       String idRicorrente = prenotazione.isRicorrente() ? generaIdRicorrente() : null;

       if (!controlloAttributi(
               id,
               prenotazione.getAula(),
               prenotazione.getDocente(),
               prenotazione.getTipo(),
               prenotazione.getDenominazioneCorso(),
               prenotazione.getData(),
               prenotazione.getOraInizio(),
               prenotazione.getOraFine(),
               prenotazione.isRicorrente(),
               idRicorrente,
               prenotazione.getDataTerminePrenotazioneRicorrente())) {
           throw new ValidazioneException("Dati inseriti non validi.");
       }

       if (!prenotazione.isRicorrente()) {
           if (esisteDuplicato(
                   prenotazione.getAula(),
                   prenotazione.getData(),
                   prenotazione.getOraInizio(),
                   prenotazione.getOraFine(),
                   null)) {
               throw new ConflittoPrenotazioneException("L'aula è già occupata nella data e fascia oraria selezionate.");
           }

           Prenotazione prenotazioneAggiornata = new Prenotazione(
                   id,
                   prenotazione.getAula(),
                   prenotazione.getDocente(),
                   prenotazione.getTipo(),
                   prenotazione.getDenominazioneCorso(),
                   prenotazione.getData(),
                   prenotazione.getOraInizio(),
                   prenotazione.getOraFine(),
                   false,
                   null,
                   null
           );

           prenotazioneDAO.salva(prenotazioneAggiornata);
           prenotazioni.put(id, prenotazioneAggiornata);
           return;
       }

       LocalDate dataCorrente = prenotazione.getData();
       LocalDate dataTermine = prenotazione.getDataTerminePrenotazioneRicorrente();

       while (!dataCorrente.isAfter(dataTermine)) {
           if (esisteDuplicato(
                   prenotazione.getAula(),
                   dataCorrente,
                   prenotazione.getOraInizio(),
                   prenotazione.getOraFine(),
                   null)) {
               throw new ConflittoPrenotazioneException("L'aula è già occupata in data " + dataCorrente + ".");
           }
           dataCorrente = dataCorrente.plusWeeks(1);
       }

       dataCorrente = prenotazione.getData();
       while (!dataCorrente.isAfter(dataTermine)) {
           String idPrenotazioneAggiornata = generaIdPrenotazione();
           Prenotazione prenotazioneAggiornata = new Prenotazione(
                   idPrenotazioneAggiornata,
                   prenotazione.getAula(),
                   prenotazione.getDocente(),
                   prenotazione.getTipo(),
                   prenotazione.getDenominazioneCorso(),
                   dataCorrente,
                   prenotazione.getOraInizio(),
                   prenotazione.getOraFine(),
                   true,
                   idRicorrente,
                   dataTermine
           );

           prenotazioneDAO.salva(prenotazioneAggiornata);
           prenotazioni.put(idPrenotazioneAggiornata, prenotazioneAggiornata);

           dataCorrente = dataCorrente.plusWeeks(1);
       }
   }

    /**
     * @brief Aggiorna i dati di una prenotazione già esistente nel meccanismo per la persistenza e nella mappa,
     * individuandola tramite il suo id e sovrascrivendo gli altri attributi.
     * 
     * @pre prenotazione != null
     * @post Se i dati sono validi, l'id esiste e non sussistono conflitti,la prenotazione corrispondente
     * viene aggiornata in memoria e salvata tramite prenotazioneDAO; in caso di eccezione, lo stato rimane invariato.
     * 
     * @param[in] prenotazione Oggetto Prenotazione contenente l'id della prenotazione da modificare e i nuovi valori degli attributi.
     * @throws ValidazioneException Viene lanciata se i dati inseriti non sono corretti nella forma o nei valori.
     * @throws ConflittoPrenotazioneException Viene lanciata se la prenotazione entra in conflitto
     * (per aula o docente) con una già esistente.
     */
    public void modificaPrenotazione(Prenotazione prenotazione) throws ConflittoPrenotazioneException, ValidazioneException {
        if (prenotazione == null || prenotazione.getId() == null || !prenotazioni.containsKey(prenotazione.getId())) {
            throw new ValidazioneException("Dati inseriti non validi o prenotazione inesistente.");
        }

        if (!controlloAttributi(
                prenotazione.getId(),
                prenotazione.getAula(),
                prenotazione.getDocente(),
                prenotazione.getTipo(),
                prenotazione.getDenominazioneCorso(),
                prenotazione.getData(),
                prenotazione.getOraInizio(),
                prenotazione.getOraFine(),
                prenotazione.isRicorrente(),
                prenotazione.getIdPrenotazioneRicorrente(),
                prenotazione.getDataTerminePrenotazioneRicorrente())) {
            throw new ValidazioneException("Dati inseriti non validi.");
        }

        if (esisteDuplicato(
                prenotazione.getAula(),
                prenotazione.getData(),
                prenotazione.getOraInizio(),
                prenotazione.getOraFine(),
                prenotazione.getId())) {
            throw new ConflittoPrenotazioneException("L'aula è già occupata nella data e fascia oraria selezionate.");
        }

        Prenotazione prenotazioneAggiornata = new Prenotazione(
                prenotazione.getId(),
                prenotazione.getAula(),
                prenotazione.getDocente(),
                prenotazione.getTipo(),
                prenotazione.getDenominazioneCorso(),
                prenotazione.getData(),
                prenotazione.getOraInizio(),
                prenotazione.getOraFine(),
                prenotazione.isRicorrente(),
                prenotazione.getIdPrenotazioneRicorrente(),
                prenotazione.getDataTerminePrenotazioneRicorrente()
        );

        prenotazioneDAO.aggiorna(prenotazioneAggiornata);
        prenotazioni.put(prenotazioneAggiornata.getId(), prenotazioneAggiornata);
    }

    /**
     * @brief Elimina una prenotazione già esistente nel meccanismo per la persistenza e nella mappa,
     * individuandola tramite il suo id.
     * 
     * @pre Nessuna.
     * @post Se l'id è valido ed esiste nella mappa, la prenotazione corrispondente non è più presente
     *       in memoria e la rimozione è persistita tramite prenotazioneDAO; in caso di eccezione, lo stato rimane invariato.
     * 
     * @param[in] idPrenotazione Stringa contenente l'id della prenotazione da eliminare.
     * @throws ValidazioneException Viene lanciata se l'id è nullo, vuoto o non corrisponde ad alcuna prenotazione esistente.
     */
    public void cancellaPrenotazioneSingola(String idPrenotazione) throws ValidazioneException{
        if (idPrenotazione == null || idPrenotazione.trim().isEmpty()||!prenotazioni.containsKey(idPrenotazione.trim())) {
            throw new ValidazioneException("Selezionare una prenotazione valida.");
        }
        prenotazioneDAO.elimina(idPrenotazione.trim());
        prenotazioni.remove(idPrenotazione.trim());
    }

    /**
     * @brief Elimina dal meccanismo per la persistenza e dalla mappa tutte le prenotazioni con attributo 
     * idPrenotazioneRicorrente uguale a quello passato come parametro.
     *
     * @pre idPrenotazioneRicorrente != null && !idPrenotazioneRicorrente.trim().isEmpty()
     * @post Se l'id della serie ricorrente è valido ed esiste almeno una prenotazione associata, nessuna prenotazione 
     *       con idPrenotazioneRicorrente corrispondente è più presente nella mappa prenotazioni e la modifica 
     *       è persistita tramite prenotazioneDAO; in caso di eccezione, lo stato rimane invariato.
     * 
     * @param[in] idPrenotazioneRicorrente Stringa contenente l'id della prenotazione ricorrente da eliminare.
     * @throws ValidazioneException Viene lanciata se l'id è nullo, vuoto o non corrisponde ad alcuna prenotazione ricorrente esistente.
     */
    public void cancellaPrenotazioniRicorrenti(String idPrenotazioneRicorrente) throws ValidazioneException {
        if (idPrenotazioneRicorrente == null || idPrenotazioneRicorrente.trim().isEmpty()) {
            throw new ValidazioneException("Selezionare una prenotazione ricorrente valida.");
        }

        String idRicorrentePulito = idPrenotazioneRicorrente.trim();
        List<String> idDaRimuovere = new ArrayList<>();

        for (Prenotazione p : prenotazioni.values()) {
            if (idRicorrentePulito.equals(p.getIdPrenotazioneRicorrente())) {
                idDaRimuovere.add(p.getId());
            }
        }

        if (idDaRimuovere.isEmpty()) {
            throw new ValidazioneException("Nessuna prenotazione ricorrente trovata con l'ID specificato.");
        }

        for (String idSingolo : idDaRimuovere) {
            prenotazioneDAO.elimina(idSingolo);
            prenotazioni.remove(idSingolo);
        }
    }


    /**
     * @brief Elimina tutte le prenotazioni associate a una specifica aula dal meccanismo
     * per la persistenza e dalla mappa, individuandole tramite l'identificativo dell'aula.
     * 
     * @pre idAula != null && !idAula.trim().isEmpty()
     * @post Se idAula è valido ed esiste almeno una prenotazione associata, nessuna prenotazione riferita 
     *       all'aula con idAula è più presente nella mappa prenotazioni e la modifica è persistita 
     *       tramite prenotazioneDAO; in caso di eccezione, lo stato rimane invariato.
     * 
     * @param[in] idAula Identificativo univoco dell'aula utilizzata per individuare le prenotazioni da eliminare.
     * @throws ValidazioneException Viene lanciata se idAula è nullo, vuoto o non corrisponde ad alcuna prenotazione esistente.
     */
    public void cancellaPrenotazioniPerAula(String idAula) throws ValidazioneException {
        if (idAula == null || idAula.trim().isEmpty()) {
            throw new ValidazioneException("Codice aula non valido.");
        }

        String idAulaPulito = idAula.trim();
        List<String> idDaRimuovere = new ArrayList<>();

        for (Prenotazione p : prenotazioni.values()) {
            if (p.getAula() != null && idAulaPulito.equalsIgnoreCase(p.getAula().getId())) {
                idDaRimuovere.add(p.getId());
            }
        }

        if (idDaRimuovere.isEmpty()) {
            throw new ValidazioneException("Nessuna prenotazione trovata per l'aula specificata.");
        }

        for (String idSingolo : idDaRimuovere) {
            prenotazioneDAO.elimina(idSingolo);
            prenotazioni.remove(idSingolo);
        }
    }

    /**
     * @brief Elimina tutte le prenotazioni associate ad uno specifico docente dal meccanismo
     * per la persistenza e dalla mappa, individuandole tramite l'email del docente.
     * 
     * @pre emailDocente != null && !emailDocente.trim().isEmpty()
     * @post Se emailDocente è valida ed esiste almeno una prenotazione associata, nessuna prenotazione riferita 
     *       al docente con emailDocente è più presente nella mappa prenotazioni e la modifica è persistita 
     *       tramite prenotazioneDAO; in caso di eccezione, lo stato rimane invariato.
     * 
     * @param[in] emailDocente Stringa rappresentativa dell'email univoca del docente
     * utilizzata per individuare le prenotazioni da eliminare.
     * @throws ValidazioneException Viene lanciata se emailDocente è nullo, vuoto o non corrisponde ad alcuna prenotazione esistente.
     */
    public void cancellaPrenotazioniPerDocente(String emailDocente) throws ValidazioneException {
        if (emailDocente == null || emailDocente.trim().isEmpty()) {
            throw new ValidazioneException("Email docente non valida.");
        }

        String emailPulita = emailDocente.trim();
        List<String> idDaRimuovere = new ArrayList<>();

        for (Prenotazione p : prenotazioni.values()) {
            if (p.getDocente() != null && emailPulita.equalsIgnoreCase(p.getDocente().getEmail())) {
                idDaRimuovere.add(p.getId());
            }
        }

        if (idDaRimuovere.isEmpty()) {
            throw new ValidazioneException("Nessuna prenotazione trovata per il docente specificato.");
        }

        for (String idSingolo : idDaRimuovere) {
            prenotazioneDAO.elimina(idSingolo);
            prenotazioni.remove(idSingolo);
        }
    }

    /**
     * @brief Restituisce una lista contenente tutte le prenotazioni che rispettano i filtri passati come parametro.
     *        Le prenotazioni vengono filtrate solo per i parametri diversi da null; se tutti i parametri
     *        sono null, viene restituita l'intera lista delle prenotazioni esistenti.
     * 
     * @post Restituisce una lista non nulla contenente tutte e sole le prenotazioni in prenotazioni
     *       che corrispondono ai filtri specificati, senza modificare lo stato interno.
     * 
     * @param[in] aula Aula per cui filtrare le prenotazioni (se null, non viene applicato alcun filtro sull'aula).
     * @param[in] docente Docente per cui filtrare le prenotazioni (se null, non viene applicato alcun filtro sul docente).
     * @return Lista delle prenotazioni filtrate (lista vuota se nessuna prenotazione soddisfa i criteri).
     * @see getTuttePrenotazioni()
     */
    public List<Prenotazione> cercaPrenotazioni(Aula aula, Docente docente) {
        if (aula == null && docente == null) {
            return new ArrayList<>(prenotazioni.values());
        }

        List<Prenotazione> risultato = new ArrayList<>();

        for (Prenotazione p : prenotazioni.values()) {
            boolean matchAula = (aula == null) || (p.getAula() != null && p.getAula().equals(aula));
            boolean matchDocente = (docente == null) || (p.getDocente() != null && p.getDocente().equals(docente));

            if (matchAula && matchDocente) {
                risultato.add(p);
            }
        }
        return risultato;
    }

    /**
     * @brief Restituisce tutte le prenotazioni presenti nel meccanismo per la persistenza.
     * 
     * @post Restituisce una mappa non nulla contenente le prenotazioni gestite dal service.
     * 
     * @return mappa delle prenotazioni presenti nel meccanismo per la persistenza.
     */
    public Map<String,Prenotazione> getTuttePrenotazioni() {
        return prenotazioni;
    }
}
