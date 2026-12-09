package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.model.Prenotazione;
import java.util.List;

public interface PrenotazioneDAOInterface {
    public void salvaTutti(List<Prenotazione> prenotazioni);
    public List<Prenotazione> caricaTutti();
}
