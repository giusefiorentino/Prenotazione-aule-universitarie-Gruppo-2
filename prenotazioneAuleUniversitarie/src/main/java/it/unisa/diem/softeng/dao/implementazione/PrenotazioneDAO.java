package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.PrenotazioneDAOInterface;
import it.unisa.diem.softeng.model.Prenotazione;
import java.util.ArrayList;
import java.util.List;

public class PrenotazioneDAO implements PrenotazioneDAOInterface {
    private final String dbPath;

    public PrenotazioneDAO(String url) {
        if (url == null || url.trim().isEmpty())
            throw new IllegalArgumentException("Il percorso del database non può essere nullo o vuoto");
        
        this.dbPath = url.startsWith("jdbc:sqlite:") ? url : "jdbc:sqlite:" + url;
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
