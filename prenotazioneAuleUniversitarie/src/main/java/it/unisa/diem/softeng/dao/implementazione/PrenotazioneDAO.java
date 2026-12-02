package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.PrenotazioneDAOInterface;
import it.unisa.diem.softeng.model.Prenotazione;
import java.util.ArrayList;
import java.util.List;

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
