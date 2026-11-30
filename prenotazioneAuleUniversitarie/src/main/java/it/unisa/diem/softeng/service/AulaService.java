/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.AulaDAOInterface;
import it.unisa.diem.softeng.exception.DatoDuplicatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Aula;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author giuse
 */
public class AulaService {
    private final AulaDAOInterface aulaDAO;
    private final List<Aula> aule;

    public AulaService(AulaDAOInterface aulaDAO) {
        this.aulaDAO = aulaDAO;
        this.aule = aulaDAO.caricaTutti();
    }

    public void aggiungiAula(Aula aula) throws DatoDuplicatoException, ValidazioneException {
        // Logica aggiunta
    }

    public void modificaAula(Aula aula) throws ValidazioneException {
        // Logica modifica
    }

    public void eliminaAula(String codiceAula, PrenotazioneService prenotazioneService) {
        // Logica eliminazione
    }

    public List<Aula> cercaAule(String filtroTesto, int capienzaMinima) {
        return new ArrayList<>();
    }

    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine, PrenotazioneService prenotazioneService) {
        return new ArrayList<>();
    }

    public List<Aula> getTutteAule() {
        return aule;
    }
}
