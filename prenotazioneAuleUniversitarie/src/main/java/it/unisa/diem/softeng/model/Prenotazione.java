/**
 * @file Prenotazione.java
 * @brief   Definizione della classe Prenotazione.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/**
 * @brief Rappresenta una prenotazione da parte di un docente di un'aula di un dipartimento universitario.
 * 
 * @invariant id != null && !id.trim().isEmpty()
 * @invariant aula != null
 * @invariant docente != null
 * @invariant tipo != null
 * @invariant denominazioneCorso != null && !denominazioneCorso.trim().isEmpty()
 * @invariant data != null
 * @invariant oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
 * @invariant !ricorrente || (idPrenotazioneRicorrente != null && !idPrenotazioneRicorrente.trim().isEmpty() && dataTerminePrenotazioneRicorrente != null && !dataTerminePrenotazioneRicorrente.isBefore(data))
 */
public class Prenotazione {
    private final String id; /**< Codice identificativo univoco della prenotazione */
    private Aula aula; /**< Aula prenotata */
    private Docente docente; /**< Docente responsabile della prenotazione */
    
    private TipoAttivita tipo; /**< Tipo di attività da svolgere nell'aula prenotata */
    private String denominazioneCorso; /**< Nome attività */
    
    private LocalDate data; /**< Data della prenotazione */
    private LocalTime oraInizio; /**< Ora inizio prenotazione */
    private LocalTime oraFine; /**< Ora fine prenotazione */
    
    private boolean ricorrente; /**< True se fa parte di una prenotazione ricorrente */
    private String idPrenotazioneRicorrente; /**< ID condiviso da tutte le prenotazioni della stessa prenotazione ricorrente */
    private LocalDate dataTerminePrenotazioneRicorrente; /**< Data limite della prenotazione ricorrente (valida se ricorrente == true) */

    /**
     * @brief Costruttore della classe Prenotazione, serve ad istanziare un nuovo oggetto della classe Prenotazione.
     * 
     * @pre id != null && !id.trim().isEmpty()
     * @pre aula != null && docente != null && tipo != null
     * @pre denominazioneCorso != null && !denominazioneCorso.trim().isEmpty()
     * @pre data != null && oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
     * @pre !ricorrente || (idPrenotazioneRicorrente != null && !idPrenotazioneRicorrente.trim().isEmpty() && dataTerminePrenotazioneRicorrente != null && !dataTerminePrenotazioneRicorrente.isBefore(data))
     * @post Viene creata una nuova istanza valida di Prenotazione con gli attributi inizializzati ai valori passati come parametri.
     * 
     * @param[in] id Codice identificativo univoco.
     * @param[in] aula Aula prenotata.
     * @param[in] docente Docente responsabile della prenotazione.
     * @param[in] tipo Tipo di attività da svolgere nell'aula prenotata.
     * @param[in] denominazioneCorso Nome attività.
     * @param[in] data Data della prenotazione.
     * @param[in] oraInizio Ora inizio prenotazione.
     * @param[in] oraFine Ora fine prenotazione.
     * @param[in] ricorrente Specifica se fa parte di una prenotazione ricorrente.
     * @param[in] idPrenotazioneRicorrente Codice identificativo condiviso da tutte le prenotazioni della stessa prenotazione ricorrente.
     * @param[in] dataTerminePrenotazioneRicorrente Data limite della prenotazione ricorrente (valida se ricorrente == true).
     */
    public Prenotazione(String id, Aula aula, Docente docente, TipoAttivita tipo, String denominazioneCorso, LocalDate data, LocalTime oraInizio, LocalTime oraFine, boolean ricorrente, String idPrenotazioneRicorrente, LocalDate dataTerminePrenotazioneRicorrente) {
        this.id = id;
        this.aula = aula;
        this.docente = docente;
        this.tipo = tipo;
        this.denominazioneCorso = denominazioneCorso;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.ricorrente = ricorrente;
        this.idPrenotazioneRicorrente = idPrenotazioneRicorrente;
        this.dataTerminePrenotazioneRicorrente = dataTerminePrenotazioneRicorrente;
    }
    
    /**
     * @brief Restituisce l'id della prenotazione.
     * 
     * @return id Attributo del chiamante.
     */
    public String getId() {
        return id;
    }

    /**
     * @brief Restituisce l'aula della prenotazione.
     * 
     * @return aula Attributo del chiamante.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce il docente della prenotazione.
     * 
     * @return docente Attributo del chiamante.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce il tipo di attività della prenotazione.
     * 
     * @return tipo Attributo del chiamante.
     */
    public TipoAttivita getTipo() {
        return tipo;
    }

    /**
     * @brief Restituisce la denominazione del corso della prenotazione.
     * 
     * @return denominazioneCorso Attributo del chiamante.
     */
    public String getDenominazioneCorso() {
        return denominazioneCorso;
    }

    /**
     * @brief Restituisce la data della prenotazione.
     * 
     * @return data Attributo del chiamante.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce l'ora d'inizio della prenotazione.
     * 
     * @return oraInizio Attributo del chiamante.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Restituisce l'ora di fine della prenotazione
     * 
     * @return oraFine Attributo del chiamante.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Restituisce vero (true) se fa parte di una prenotazione ricorrente, falso (false) se non ne fa parte.
     * 
     * @return ricorrente Attributo del chiamante.
     */
    public boolean isRicorrente() {
        return ricorrente;
    }

    /**
     * @brief Restituisce null se la prenotazione non è ricorrente, altrimenti restituisce l'id della prenotazione ricorrente di cui fa parte.
     * 
     * @return idPrenotazioneRicorrente Attributo del chiamante.
     */
    public String getIdPrenotazioneRicorrente() {
        return idPrenotazioneRicorrente;
    }

    /**
     * @brief Restituisce la data di termine della prenotazione ricorrente.
     * 
     * @return dataTerminePrenotazioneRicorrente Attributo del chiamante.
     */
    public LocalDate getDataTerminePrenotazioneRicorrente() {
        return dataTerminePrenotazioneRicorrente;
    }

    /**
     * @brief Imposta l'aula della prenotazione.
     * 
     * @pre aula != null
     * @post L'attributo aula è aggiornato al nuovo valore fornito.
     * 
     * @param[in] aula La nuova aula da assegnare alla prenotazione.
     */
    public void setAula(Aula aula) {
        this.aula = aula;
    }
    
    /**
     * @brief Imposta il docente responsabile della prenotazione.
     * 
     * @pre docente != null
     * @post L'attributo docente è aggiornato al nuovo valore fornito.
     * 
     * @param[in] docente Il nuovo docente da assegnare alla prenotazione.
     */
    public void setDocente(Docente docente) {
        this.docente = docente;
    }

    /**
     * @brief Imposta il tipo di attività della prenotazione.
     * 
     * @pre tipo != null
     * @post L'attributo tipo è aggiornato al nuovo valore fornito.
     * 
     * @param[in] tipo Il nuovo tipo da assegnare alla prenotazione.
     */
    public void setTipo(TipoAttivita tipo) {
        this.tipo = tipo;
    }

    /**
     * @brief Imposta la denominazione del corso della prenotazione.
     * 
     * @pre denominazioneCorso != null && !denominazioneCorso.trim().isEmpty()
     * @post L'attributo denominazioneCorso è aggiornato al nuovo valore fornito.
     * 
     * @param[in] denominazioneCorso La nuova denominazione del corso da assegnare alla prenotazione.
     */
    public void setDenominazioneCorso(String denominazioneCorso) {
        this.denominazioneCorso = denominazioneCorso;
    }

    /**
     * @brief Imposta la data della prenotazione.
     * 
     * @pre data != null
     * @post L'attributo data è aggiornato al nuovo valore fornito.
     * 
     * @param[in] data La nuova data da assegnare alla prenotazione.
     */
    public void setData(LocalDate data) {
        this.data = data;
    }

    /**
     * @brief Imposta l'ora di inizio della prenotazione.
     * 
     * @pre oraInizio != null && (this.oraFine == null || oraInizio.isBefore(this.oraFine))
     * @post L'attributo oraInizio è aggiornato al nuovo valore fornito.
     * 
     * @param[in] oraInizio La nuova ora d'inizio da assegnare alla prenotazione.
     */
    public void setOraInizio(LocalTime oraInizio) {
        this.oraInizio = oraInizio;
    }

    /**
     * @brief Imposta l'ora di fine della prenotazione.
     * 
     * @pre oraFine != null && (this.oraInizio == null || this.oraInizio.isBefore(oraFine))
     * @post L'attributo oraFine è aggiornato al nuovo valore fornito.
     * 
     * @param[in] oraFine La nuova ora di fine da assegnare alla prenotazione.
     */
    public void setOraFine(LocalTime oraFine) {
        this.oraFine = oraFine;
    }

    /**
     * @brief Imposta la ricorrenza della prenotazione.
     * 
     * @param[in] ricorrente La nuova ricorrenza da assegnare alla prenotazione.
     */
    public void setRicorrente(boolean ricorrente) {
        this.ricorrente = ricorrente;
    }

    /**
     * @brief Imposta l'id della prenotazione ricorrente della prenotazione.
     * 
     * @param[in] idPrenotazioneRicorrente Il nuovo id della prenotazione ricorrete da assegnare alla prenotazione.
     */
    public void setIdPrenotazioneRicorrente(String idPrenotazioneRicorrente) {
        this.idPrenotazioneRicorrente = idPrenotazioneRicorrente;
    }    
    
    /**
     * @brief Imposta la data di termine della prenotazione ricorrente della prenotazione.
     * 
     * @param[in] dataTerminePrenotazioneRicorrente La nuova data di termine della prenotazione ricorrente da assegnare alla prenotazione.
     */
    public void setDataTerminePrenotazioneRicorrente(LocalDate dataTerminePrenotazioneRicorrente) {
        this.dataTerminePrenotazioneRicorrente = dataTerminePrenotazioneRicorrente;
    }

    /**
     * @brief Realizza il codice hash della prenotazione a partire dal suo id univoco.
     * 
     * @return Intero che rappresenta il codice hash dell'oggetto della classe Prenotazione.
     */
    @Override
    public int hashCode() {
        int hash = 3;
        hash = 41 * hash + Objects.hashCode(this.id);
        return hash;
    }

    /**
     * @brief Confronta l'oggetto passato come parametro con l'oggetto prenotazione che l'ha chiamato e verifica se sono uguali.
     * 
     * Viene utilizzato l'id (codice identificativo univoco) per stabilire se due oggetti della classe Prenotazione sono uguali.
     * 
     * @param[in] obj Oggetto da confrontare con la prenotazione.
     * @return Vero (true) se sono uguali, falso (false) se sono diversi.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Prenotazione other = (Prenotazione) obj;
        if (!Objects.equals(this.id, other.id)) {
            return false;
        }
        return true;
    }

    /**
     * @brief Realizza una rappresentazione dell'oggetto prenotazione su stringa
     * 
     * @return Stringa rappresentativa dell'oggetto
     */
    @Override
    public String toString() {
        return "Prenotazione{" + "id=" + id + ", aula=" + aula + ", docente=" + docente + ", tipo=" + tipo + ", denominazioneCorso=" + denominazioneCorso + ", data=" + data + ", oraInizio=" + oraInizio + ", oraFine=" + oraFine + ", ricorrente=" + ricorrente + ", idPrenotazioneRicorrente=" + idPrenotazioneRicorrente + ", dataTerminePrenotazioneRicorrente=" + dataTerminePrenotazioneRicorrente + '}';
    }
}
