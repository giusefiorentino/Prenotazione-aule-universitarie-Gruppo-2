package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.model.Prenotazione;
import java.util.List;

public interface PrenotazioneDAOInterface {
    void salvaTutti(List<Prenotazione> prenotazioni);
    List<Prenotazione> caricaTutti();
}
