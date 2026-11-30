/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.model.Prenotazione;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author raffa
 */
public class PrenotazioneDAO implements PrenotazioneDAOInterface {
    private final String dbPath;

    public PrenotazioneDAO(String dbPath) {
        this.dbPath = dbPath;
    }

    @Override
    public void salvaTutti(List<Prenotazione> prenotazioni) {
        // Implementazione salvataggio
    }

    @Override
    public List<Prenotazione> caricaTutti() {
        return new ArrayList<>();
    }
}
