/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.dao;

/**
 *
 * @author giuse
 */
public class DatabaseManager {
    private final String storagePath;

    public DatabaseManager(String storagePath) {
        this.storagePath = storagePath;
    }

    public void inizializzaArchiviazione() {
        // Inizializzazione file o connessione DB
    }
}
