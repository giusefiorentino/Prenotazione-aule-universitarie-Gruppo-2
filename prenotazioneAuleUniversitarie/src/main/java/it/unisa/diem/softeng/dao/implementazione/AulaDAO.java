package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.AulaDAOInterface;
import it.unisa.diem.softeng.model.Aula;
import java.util.ArrayList;
import java.util.List;

public class AulaDAO implements AulaDAOInterface {
    private final String dbPath;

    public AulaDAO(String url) {
        if (url == null || url.trim().isEmpty())
            throw new IllegalArgumentException("Il percorso del database non può essere nullo o vuoto");
        
        this.dbPath = url.startsWith("jdbc:sqlite:") ? url : "jdbc:sqlite:" + url;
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
