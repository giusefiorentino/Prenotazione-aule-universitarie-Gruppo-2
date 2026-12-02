package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.DocenteDAOInterface;
import it.unisa.diem.softeng.model.Docente;
import java.util.ArrayList;
import java.util.List;

public class DocenteDAO implements DocenteDAOInterface{
    private final String dbPath;

    public DocenteDAO(String url) {
        if (url == null || url.trim().isEmpty())
            throw new IllegalArgumentException("Il percorso del database non può essere nullo o vuoto");
        
        this.dbPath = url.startsWith("jdbc:sqlite:") ? url : "jdbc:sqlite:" + url;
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
