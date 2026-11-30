/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.PrenotazioneDAOInterface;
import it.unisa.diem.softeng.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author giuse
 */
public class PrenotazioneService {
    private final PrenotazioneDAOInterface prenotazioneDAO;
    private final List<Prenotazione> prenotazioni;

    public PrenotazioneService(PrenotazioneDAOInterface prenotazioneDAO) {
        this.prenotazioneDAO = prenotazioneDAO;
        this.prenotazioni = prenotazioneDAO.caricaTutti();
    }

    public void inserisciPrenotazione(Prenotazione p) throws ConflittoPrenotazioneException, ValidazioneException {
        // Inserimento
    }

    public void modificaPrenotazione(Prenotazione p) throws ConflittoPrenotazioneException, ValidazioneException {
        // Modifica
    }

    public void cancellaPrenotazioneSingola(String idPrenotazione) {
        // Cancellazione singola
    }

    public void cancellaSeriePrenotazioni(String codiceSerie) {
        // Cancellazione serie
    }

    public void cancellaPrenotazioniPerAula(String codiceAula) {
        // Cancellazione a cascata
    }

    public void cancellaPrenotazioniPerDocente(String emailDocente) {
        // Cancellazione a cascata
    }

    public boolean haConflitto(Aula aula, Docente docente, LocalDate data, LocalTime oraInizio, LocalTime oraFine, String idEscluso) {
        return false;
    }

    public List<Prenotazione> filtraPrenotazioni(Aula aula, Docente docente) {
        return new ArrayList<>();
    }

    public List<Prenotazione> getTuttePrenotazioni() {
        return prenotazioni;
    }
}
