/**
 * @file PrenotazioneService.java
 * @brief Definizione della classe PrenotazioneService.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.PrenotazioneDAOInterface;
import it.unisa.diem.softeng.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * @brief Classe di servizio per la gestione delle prenotazioni del dipartimento.
 *
 * Si occupa di verificare che i dati delle prenotazioni siano corretti (es. assenza di sovrapposizioni
 * di aula o docente), gestisce sia le prenotazioni singole sia quelle ricorrenti settimanali,
 * mantiene aggiornata la mappa delle prenotazioni in memoria e comunica con il DAO
 * per salvare o recuperare i dati dal meccanismo per la persistenza.
 *
 * @invariant prenotazioneDAO != null
 * @invariant prenotazioni != null
 * @invariant La mappa prenotazioni non contiene elementi nulli, né due prenotazioni con lo stesso id,
 *            né prenotazioni sovrapposte nella stessa data per la stessa aula o lo stesso docente.
 */
public class PrenotazioneService {
    private final PrenotazioneDAOInterface prenotazioneDAO; /**< Oggetto responsabile del salvataggio delle informazioni in maniera persistente. */
    private final Map<String, Prenotazione> prenotazioni; /**< Collezione di prenotazioni presenti nel dipartimento universitario. */

    /**
     * @brief Costruttore della classe PrenotazioneService, serve ad istanziare un nuovo oggetto della classe PrenotazioneService.
     *
     * @pre prenotazioneDAO != null
     * @post L'istanza di PrenotazioneService è inizializzata con il DAO specificato e la mappa prenotazioni
     *       contiene i dati caricati dalla persistenza.
     *
     * @param[in] prenotazioneDAO Oggetto responsabile del salvataggio delle informazioni in maniera persistente.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto durante il caricamento iniziale.
     */
    public PrenotazioneService(PrenotazioneDAOInterface prenotazioneDAO) throws DatabaseNonTrovatoException {
        this.prenotazioneDAO = prenotazioneDAO;
        this.prenotazioni = prenotazioneDAO.caricaTutti();
    }

    /**
     * @brief Restituisce il primo codice identificativo sequenziale disponibile nel formato "PREN-XXXX".
     *
     * Cerca il numero intero positivo più piccolo non ancora presente come chiave nella mappa prenotazioni
     * (es. se esistono PREN-0001, PREN-0002 e PREN-0004, restituisce PREN-0003).
     *
     * @post Restituisce una stringa non nulla nel formato "PREN-XXXX" non ancora utilizzata come chiave in prenotazioni.
     *
     * @return Codice identificativo univoco più piccolo disponibile.
     */
    private String generaID() {
        int numero = 1;
        while (true) {
            String idCandidato = String.format("PREN-%06d", numero);
            if (!prenotazioni.containsKey(idCandidato)) {
                return idCandidato;
            }
            numero++;
        }
    }

    /**
     * @brief Restituisce il primo codice identificativo sequenziale disponibile per una serie ricorrente nel formato "RIC-XXXX".
     *
     * @post Restituisce una stringa non nulla nel formato "RIC-XXXX" non ancora associata ad alcuna prenotazione ricorrente.
     *
     * @return Codice identificativo univoco per la serie ricorrente.
     */
    private String generaIdRicorrente() {
        int numero = 1;
        while (true) {
            String idCandidato = String.format("RIC-%06d", numero);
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
            numero++;
        }
    }

    /**
     * @brief Verifica la validità formale degli attributi e dei vincoli temporali di una prenotazione.
     *
     * @param[in] aula Aula associata alla prenotazione.
     * @param[in] docente Docente responsabile dell'attività.
     * @param[in] tipo Tipologia di attività prevista.
     * @param[in] denominazioneCorso Nome del corso o dell'attività.
     * @param[in] data Data in cui si svolge la prenotazione.
     * @param[in] oraInizio Orario di inizio dell'attività.
     * @param[in] oraFine Orario di fine dell'attività.
     * @param[in] ricorrente Flag che indica se la prenotazione è ricorrente.
     * @param[in] dataTermineRicorrenza Data di fine della ricorrenza (obbligatoria se ricorrente è true).
     * @return true se tutti i parametri rispettano i vincoli di validità, false altrimenti.
     */
    private boolean controlloAttributi(Aula aula, Docente docente, TipoAttivita tipo,
            String denominazioneCorso, LocalDate data, LocalTime oraInizio, LocalTime oraFine,
            boolean ricorrente, LocalDate dataTermineRicorrenza) {

        if (aula == null || docente == null || tipo == null
                || denominazioneCorso == null || denominazioneCorso.trim().isEmpty()
                || data == null || oraInizio == null || oraFine == null) {
            return false;
        }

        if (data.isBefore(LocalDate.now()) || oraInizio.isBefore(LocalTime.now()) && LocalDate.now().equals(data)) {
            return false;
        }

        if (!oraFine.isAfter(oraInizio)) {
            return false;
        }

        if (ricorrente && (dataTermineRicorrenza == null || dataTermineRicorrenza.isBefore(data))) {
            return false;
        }

        return true;
    }

    /**
     * @brief Verifica se esiste già una prenotazione in conflitto (stessa aula o stesso docente nella stessa data e fascia oraria).
     *
     * @param[in] aula Aula da verificare.
     * @param[in] docente Docente da verificare.
     * @param[in] data Data della prenotazione da verificare.
     * @param[in] oraInizio Orario di inizio della prenotazione.
     * @param[in] oraFine Orario di fine della prenotazione.
     * @param[in] idDaIgnorare ID della prenotazione da escludere dal controllo (null in fase di aggiunta).
     * @return true se esiste una prenotazione sovrapposta per aula o docente, false altrimenti.
     */
    private boolean esisteConflitto(Aula aula, Docente docente, LocalDate data, LocalTime oraInizio, LocalTime oraFine, String idDaIgnorare) {
        for (Prenotazione p : prenotazioni.values()) {
            if (idDaIgnorare != null && idDaIgnorare.equalsIgnoreCase(p.getId())) {
                ;
            } else {
                boolean stessaData = p.getData().equals(data);
                boolean orarioSovrapposto = oraInizio.isBefore(p.getOraFine()) && oraFine.isAfter(p.getOraInizio());

                if (stessaData && orarioSovrapposto) {
                    boolean stessaAula = p.getAula() != null && p.getAula().equals(aula);
                    boolean stessoDocente = p.getDocente() != null && p.getDocente().equals(docente);

                    if (stessaAula || stessoDocente) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * @brief Crea e aggiunge una o più prenotazioni (singola o ricorrente settimanale) alla mappa e alla persistenza.
     *
     * @post Se i dati sono validi e non esistono conflitti su alcuna data, vengono istanziate le nuove prenotazioni
     *       con ID univoci, salvate tramite prenotazioneDAO e aggiunte alla mappa prenotazioni;
     *       in caso di eccezione, lo stato rimane invariato.
     *
     * @param[in] aula Aula da prenotare.
     * @param[in] docente Docente richiedente.
     * @param[in] tipo Tipologia di attività.
     * @param[in] denominazioneCorso Nome del corso o dell'attività.
     * @param[in] data Data della prenotazione (o data di inizio in caso di ricorrenza).
     * @param[in] oraInizio Orario di inizio.
     * @param[in] oraFine Orario di fine.
     * @param[in] ricorrente true se la prenotazione si ripete settimanalmente, false se è singola.
     * @param[in] dataTermineRicorrenza Data di fine della serie ricorrente (ignorata se ricorrente è false).
     * @throws ConflittoPrenotazioneException Se l'aula o il docente sono già occupati in una delle date richieste.
     * @throws ValidazioneException Se i dati inseriti non sono validi.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    public void aggiungiPrenotazione(Aula aula, Docente docente, TipoAttivita tipo,
            String denominazioneCorso, LocalDate data, LocalTime oraInizio, LocalTime oraFine,
            boolean ricorrente, LocalDate dataTermineRicorrenza) throws ConflittoPrenotazioneException, ValidazioneException, DatabaseNonTrovatoException {

        if (!controlloAttributi(aula, docente, tipo, denominazioneCorso, data, oraInizio, oraFine, ricorrente, dataTermineRicorrenza)) {
            throw new ValidazioneException("Dati inseriti non validi: verificare tutti i campi.");
        }

        if (!ricorrente) {
            if (esisteConflitto(aula, docente, data, oraInizio, oraFine, null)) {
                throw new ConflittoPrenotazioneException("Aula o docente già occupati nella data e fascia oraria selezionate.");
            }

            String idPrenotazione = generaID();
            Prenotazione nuovaPrenotazione = new Prenotazione(
                    idPrenotazione, aula, docente, tipo, denominazioneCorso.trim().toUpperCase(),
                    data, oraInizio, oraFine, false, null, null);

            prenotazioneDAO.salva(nuovaPrenotazione);
            prenotazioni.put(idPrenotazione, nuovaPrenotazione);
            return;
        }

        LocalDate dataCorrente = data;
        while (!dataCorrente.isAfter(dataTermineRicorrenza)) {
            if (esisteConflitto(aula, docente, dataCorrente, oraInizio, oraFine, null)) {
                throw new ConflittoPrenotazioneException("Aula o docente già occupati in data " + dataCorrente + ".");
            }
            dataCorrente = dataCorrente.plusWeeks(1);
        }

        String idRicorrente = generaIdRicorrente();
        dataCorrente = data;
        while (!dataCorrente.isAfter(dataTermineRicorrenza)) {
            String idPrenotazione = generaID();
            Prenotazione nuovaPrenotazione = new Prenotazione(
                    idPrenotazione, aula, docente, tipo, denominazioneCorso.trim().toUpperCase(),
                    dataCorrente, oraInizio, oraFine, true, idRicorrente, dataTermineRicorrenza);

            prenotazioneDAO.salva(nuovaPrenotazione);
            prenotazioni.put(idPrenotazione, nuovaPrenotazione);
            dataCorrente = dataCorrente.plusWeeks(1);
        }
    }

    /**
     * @brief Aggiorna i dati di una prenotazione singola già esistente mantenendo invariato il suo ID.
     *
     * @pre prenotazione != null
     * @post Se i dati sono validi e non creano conflitti con altre prenotazioni, la prenotazione viene aggiornata
     *       in memoria e persistita tramite prenotazioneDAO; in caso di eccezione, lo stato rimane invariato.
     *
     * @param[in] aula Nuova aula assegnata.
     * @param[in] docente Nuovo docente assegnato.
     * @param[in] tipo Nuova tipologia di attività.
     * @param[in] denominazioneCorso Nuova denominazione del corso.
     * @param[in] data Nuova data della prenotazione.
     * @param[in] oraInizio Nuovo orario di inizio.
     * @param[in] oraFine Nuovo orario di fine.
     * @param[in] prenotazione Oggetto Prenotazione selezionato da modificare.
     * @throws ConflittoPrenotazioneException Se i nuovi dati generano una sovrapposizione per aula o docente.
     * @throws ValidazioneException Se i dati inseriti non sono validi o la prenotazione non esiste.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    public void modificaPrenotazione(Aula aula, Docente docente, TipoAttivita tipo,
            String denominazioneCorso, LocalDate data, LocalTime oraInizio, LocalTime oraFine,
            Prenotazione prenotazione) throws ConflittoPrenotazioneException, ValidazioneException, DatabaseNonTrovatoException {

        if (prenotazione == null || !prenotazioni.containsKey(prenotazione.getId())) {
            throw new ValidazioneException("Prenotazione da modificare non trovata.");
        }

        if (!controlloAttributi(aula, docente, tipo, denominazioneCorso, data, oraInizio, oraFine, false, null)) {
            throw new ValidazioneException("Dati inseriti non validi: verificare tutti i campi e gli orari.");
        }

        if (esisteConflitto(aula, docente, data, oraInizio, oraFine, prenotazione.getId())) {
            throw new ConflittoPrenotazioneException("Aula o docente già occupati nella data e fascia oraria selezionate.");
        }

        Prenotazione prenotazioneAggiornata = new Prenotazione(
                prenotazione.getId(), aula, docente, tipo, denominazioneCorso.trim().toUpperCase(),
                data, oraInizio, oraFine,
                prenotazione.isRicorrente(),
                prenotazione.getIdPrenotazioneRicorrente(),
                prenotazione.getDataTerminePrenotazioneRicorrente());

        prenotazioneDAO.aggiorna(prenotazioneAggiornata);
        prenotazioni.put(prenotazione.getId(), prenotazioneAggiornata);
    }

    /**
     * @brief Aggiorna il riferimento all'aula in tutte le prenotazioni a essa associate.
     *
     * @pre nuovaAula != null
     * @post Tutte le prenotazioni riferite all'ID di nuovaAula sono aggiornate in memoria con nuovaAula.
     *
     * @param[in] nuovaAula Oggetto Aula aggiornato.
     * @throws ValidazioneException Se l'aula passata è nulla.
     */
    public void aggiornaAulaNellePrenotazioni(Aula nuovaAula) throws ValidazioneException {
        if (nuovaAula == null) {
            throw new ValidazioneException("Aula non valida per l'aggiornamento delle prenotazioni.");
        }

        for (Prenotazione p : prenotazioni.values()) {
            if (p.getAula() != null && nuovaAula.getId().equalsIgnoreCase(p.getAula().getId())) {
                p.setAula(nuovaAula);
            }
        }
    }

    /**
     * @brief Aggiorna il riferimento al docente (e la relativa email) in tutte le prenotazioni a lui associate.
     *
     * @pre vecchiaEmail != null && !vecchiaEmail.trim().isEmpty()
     * @pre nuovoDocente != null
     * @post Tutte le prenotazioni associabili a vecchiaEmail sono aggiornate con nuovoDocente in memoria e nel DAO.
     *
     * @param[in] vecchiaEmail Precedente indirizzo email istituzionale del docente.
     * @param[in] nuovoDocente Nuovo oggetto Docente aggiornato.
     * @throws ValidazioneException Se i parametri passati non sono validi.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    public void aggiornaDocenteNellePrenotazioni(String vecchiaEmail, Docente nuovoDocente) throws ValidazioneException, DatabaseNonTrovatoException {
        if (vecchiaEmail == null || vecchiaEmail.trim().isEmpty() || nuovoDocente == null) {
            throw new ValidazioneException("Dati non validi per l'aggiornamento delle prenotazioni del docente.");
        }

        String emailPulita = vecchiaEmail.trim();

        for (Prenotazione p : prenotazioni.values()) {
            if (p.getDocente() != null && emailPulita.equalsIgnoreCase(p.getDocente().getEmail())) {
                p.setDocente(nuovoDocente);
                prenotazioneDAO.aggiorna(p);
            }
        }
    }

    /**
     * @brief Elimina tutte le istanze di Prenotazione presenti nella lista passata come parametro.
     *
     * @pre prenotazioniDaEliminare != null && !prenotazioniDaEliminare.isEmpty()
     * @post Il sistema di persistenza non contiene alcuna prenotazione presente nella lista passata come parametro.
     *
     * @param[in] prenotazioniDaEliminare Lista contenente le prenotazioni da eliminare.
     * @throws ValidazioneException Se la lista delle prenotazioni da eliminare è nulla, vuota o contiene elementi non validi.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    public void eliminaPrenotazioni(List<Prenotazione> prenotazioniDaEliminare) throws ValidazioneException, DatabaseNonTrovatoException {
        if (prenotazioniDaEliminare == null || prenotazioniDaEliminare.isEmpty()) {
            throw new ValidazioneException("Prenotazioni da eliminare non valide.");
        }

        for (Prenotazione p : prenotazioniDaEliminare) {
            if (p == null || p.getId() == null || !prenotazioni.containsKey(p.getId())) {
                throw new ValidazioneException("Una o più prenotazioni selezionate non sono valide.");
            }
        }

        prenotazioneDAO.elimina(prenotazioniDaEliminare);
        for (Prenotazione p : prenotazioniDaEliminare) {
            prenotazioni.remove(p.getId());
        }
    }

    /**
     * @brief Elimina tutte le occorrenze appartenenti a una stessa serie ricorrente.
     *
     * @pre idPrenotazioneRicorrente != null && !idPrenotazioneRicorrente.trim().isEmpty()
     * @post Nessuna prenotazione associata a idPrenotazioneRicorrente è più presente in prenotazioni né nel DAO.
     *
     * @param[in] idPrenotazioneRicorrente Codice identificativo della serie ricorrente da eliminare.
     * @throws ValidazioneException Se l'identificativo è nullo, vuoto o non corrisponde ad alcuna serie esistente.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    public void eliminaPrenotazioniRicorrenti(String idPrenotazioneRicorrente) throws ValidazioneException, DatabaseNonTrovatoException {
        if (idPrenotazioneRicorrente == null || idPrenotazioneRicorrente.trim().isEmpty()) {
            throw new ValidazioneException("Selezionare una prenotazione ricorrente valida.");
        }

        String idRicorrentePulito = idPrenotazioneRicorrente.trim();
        List<Prenotazione> daRimuovere = new ArrayList<>();

        for (Prenotazione p : prenotazioni.values()) {
            if (idRicorrentePulito.equals(p.getIdPrenotazioneRicorrente())) {
                daRimuovere.add(p);
            }
        }

        if (daRimuovere.isEmpty()) {
            throw new ValidazioneException("Nessuna prenotazione ricorrente trovata con l'ID specificato.");
        }

        prenotazioneDAO.elimina(daRimuovere);
        for (Prenotazione p : daRimuovere) {
            prenotazioni.remove(p.getId());
        }
    }

    /**
     * @brief Elimina tutte le prenotazioni associate a una specifica aula (usato alla rimozione dell'aula).
     *
     * @pre idAula != null && !idAula.trim().isEmpty()
     * @post Nessuna prenotazione riferita all'aula con idAula è più presente in prenotazioni né nel DAO.
     *
     * @param[in] idAula Identificativo univoco dell'aula.
     * @throws ValidazioneException Se idAula è nullo o vuoto.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    public void eliminaPrenotazioniPerAula(String idAula) throws ValidazioneException, DatabaseNonTrovatoException {
        if (idAula == null || idAula.trim().isEmpty()) {
            throw new ValidazioneException("Codice aula non valido.");
        }

        String idAulaPulito = idAula.trim();
        List<Prenotazione> daRimuovere = new ArrayList<>();

        for (Prenotazione p : prenotazioni.values()) {
            if (p.getAula() != null && idAulaPulito.equalsIgnoreCase(p.getAula().getId())) {
                daRimuovere.add(p);
            }
        }

        if (!daRimuovere.isEmpty()) {
            prenotazioneDAO.elimina(daRimuovere);
            for (Prenotazione p : daRimuovere) {
                prenotazioni.remove(p.getId());
            }
        }
    }

    /**
     * @brief Elimina tutte le prenotazioni associate a uno specifico docente (usato alla rimozione del docente).
     *
     * @pre emailDocente != null && !emailDocente.trim().isEmpty()
     * @post Nessuna prenotazione riferita al docente con emailDocente è più presente in prenotazioni né nel DAO.
     *
     * @param[in] emailDocente Indirizzo email istituzionale del docente.
     * @throws ValidazioneException Se emailDocente è nullo o vuoto.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    public void eliminaPrenotazioniPerDocente(String emailDocente) throws ValidazioneException, DatabaseNonTrovatoException {
        if (emailDocente == null || emailDocente.trim().isEmpty()) {
            throw new ValidazioneException("Email docente non valida.");
        }

        String emailPulita = emailDocente.trim();
        List<Prenotazione> daRimuovere = new ArrayList<>();

        for (Prenotazione p : prenotazioni.values()) {
            if (p.getDocente() != null && emailPulita.equalsIgnoreCase(p.getDocente().getEmail())) {
                daRimuovere.add(p);
            }
        }

        if (!daRimuovere.isEmpty()) {
            prenotazioneDAO.elimina(daRimuovere);
            for (Prenotazione p : daRimuovere) {
                prenotazioni.remove(p.getId());
            }
        }
    }

    /**
     * @brief Restituisce la lista delle prenotazioni ordinate per data e ora che contengono il testo cercato.
     *
     * @post Restituisce una lista non nulla contenente tutte e sole le prenotazioni in prenotazioni
     *       che soddisfano il filtro testuale, senza modificare lo stato interno.
     *
     * @param[in] filtroTesto Stringa di testo da ricercare nei campi della prenotazione (se vuoto o null, non applica filtri testuali).
     * @return Lista delle prenotazioni filtrate.
     */
    public List<Prenotazione> cercaPrenotazioni(String filtroTesto) {
        List<Prenotazione> tuttiOrdinati = getPrenotazioniOrdinatePerDataEOra();
        if (filtroTesto == null || filtroTesto.trim().isEmpty()) {
            return tuttiOrdinati;
        }
        String filtro = filtroTesto.trim().toLowerCase();

        List<Prenotazione> risultati = new ArrayList<>();
        for (Prenotazione p : tuttiOrdinati) {
            if (p.getAula() != null && p.getDocente() != null && p.getDenominazioneCorso() != null) {
                if (p.getId().toLowerCase().contains(filtro)
                        || p.getAula().toString().toLowerCase().contains(filtro)
                        || p.getDocente().toString().toLowerCase().contains(filtro)
                        || p.getData().toString().toLowerCase().contains(filtro)
                        || p.getDenominazioneCorso().toLowerCase().contains(filtro)
                        || p.getTipo().toString().toLowerCase().contains(filtro)) {
                    risultati.add(p);
                }
            }
        }
        return risultati;
    }

    /**
     * @brief Ritorna una lista di prenotazioni ordinata per data e poi ora.
     *
     * @post Restituisce una nuova lista non nulla contenente tutte le prenotazioni ordinate numericamente per data e ora,
     *       senza modificare l'ordine della mappa interna.
     *
     * @return Lista ordinata per data e ora delle prenotazioni.
     */
    public List<Prenotazione> getPrenotazioniOrdinatePerDataEOra() {
        List<Prenotazione> prenotazioniOrdinate = new ArrayList<>(prenotazioni.values());

        prenotazioniOrdinate.sort(Comparator.comparing((Prenotazione p) -> p.getData()).thenComparing(p -> p.getOraInizio()));

        return prenotazioniOrdinate;
    }

    /**
     * @brief Restituisce tutte le prenotazioni presenti nel meccanismo per la persistenza.
     *
     * @post Restituisce una mappa non nulla contenente le prenotazioni gestite dal service.
     *
     * @return Mappa delle prenotazioni presenti nel meccanismo per la persistenza.
     */
    public Map<String, Prenotazione> getTuttePrenotazioni() {
        return prenotazioni;
    }
}