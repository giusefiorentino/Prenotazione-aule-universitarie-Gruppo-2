package it.unisa.diem.softeng.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class Prenotazione {
    private final String id;
    private Aula aula;
    private Docente docente;
    
    private TipoAttivita tipo;
    private String denominazioneCorso;
    
    private LocalDate data;
     private LocalTime oraInizio;
    private LocalTime oraFine;
    
    private boolean ricorrente; // true se fa parte di una PrenotazioneRicorrente settimanale
    private String idPrenotazioneRicorrente; // ID condiviso da tutte le prenotazioni della stessa PrenotazioneRicorrente
    private LocalDate dataTerminePrenotazioneRicorrente; // Data limite della PrenotazioneRicorrente (valida se ricorrente == true) }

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
    
    public String getId() {
        return id;
    }

    public Aula getAula() {
        return aula;
    }

    public void setAula(Aula aula) {
        this.aula = aula;
    }

    public Docente getDocente() {
        return docente;
    }

    public void setDocente(Docente docente) {
        this.docente = docente;
    }

    public TipoAttivita getTipo() {
        return tipo;
    }

    public void setTipo(TipoAttivita tipo) {
        this.tipo = tipo;
    }

    public String getDenominazioneCorso() {
        return denominazioneCorso;
    }

    public void setDenominazioneCorso(String denominazioneCorso) {
        this.denominazioneCorso = denominazioneCorso;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getOraInizio() {
        return oraInizio;
    }

    public void setOraInizio(LocalTime oraInizio) {
        this.oraInizio = oraInizio;
    }

    public LocalTime getOraFine() {
        return oraFine;
    }

    public void setOraFine(LocalTime oraFine) {
        this.oraFine = oraFine;
    }

    public boolean isRicorrente() {
        return ricorrente;
    }

    public void setRicorrente(boolean ricorrente) {
        this.ricorrente = ricorrente;
    }

    public String getIdPrenotazioneRicorrente() {
        return idPrenotazioneRicorrente;
    }

    public void setIdPrenotazioneRicorrente(String idPrenotazioneRicorrente) {
        this.idPrenotazioneRicorrente = idPrenotazioneRicorrente;
    }

    public LocalDate getDataTerminePrenotazioneRicorrente() {
        return dataTerminePrenotazioneRicorrente;
    }

    public void setDataTerminePrenotazioneRicorrente(LocalDate dataTerminePrenotazioneRicorrente) {
        this.dataTerminePrenotazioneRicorrente = dataTerminePrenotazioneRicorrente;
    }

    @Override
    public int hashCode() {
        int hash = 3;
        hash = 41 * hash + Objects.hashCode(this.id);
        return hash;
    }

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

    @Override
    public String toString() {
        return "Prenotazione{" + "id=" + id + ", aula=" + aula + ", docente=" + docente + ", tipo=" + tipo + ", denominazioneCorso=" + denominazioneCorso + ", data=" + data + ", oraInizio=" + oraInizio + ", oraFine=" + oraFine + ", ricorrente=" + ricorrente + ", idPrenotazioneRicorrente=" + idPrenotazioneRicorrente + ", dataTerminePrenotazioneRicorrente=" + dataTerminePrenotazioneRicorrente + '}';
    }
}
