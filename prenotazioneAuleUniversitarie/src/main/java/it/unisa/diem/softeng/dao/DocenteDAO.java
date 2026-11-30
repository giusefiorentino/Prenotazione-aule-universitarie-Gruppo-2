/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.model.Docente;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author raffa
 */
public class DocenteDAO implements DocenteDAOInterface{
    private final String dbPath;

    public DocenteDAO(String dbPath) {
        this.dbPath = dbPath;
    }

    @Override
    public void salvaTutti(List<Docente> docenti) {
        // Implementazione salvataggio
    }

    @Override
    public List<Docente> caricaTutti() {
        return new ArrayList<>();
    }
}
