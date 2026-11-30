/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.model.Aula;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author raffa
 */
public class AulaDAO implements AulaDAOInterface {
    private final String dbPath;

    public AulaDAO(String dbPath) {
        this.dbPath = dbPath;
    }

    @Override
    public void salvaTutti(List<Aula> aule) {
        // Implementazione salvataggio
    }

    @Override
    public List<Aula> caricaTutti() {
        return new ArrayList<>();
    }
}
