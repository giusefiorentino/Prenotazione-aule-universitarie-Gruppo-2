package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.model.Docente;
import java.util.List;

public interface DocenteDAOInterface {
    void salvaTutti(List<Docente> docenti);
    List<Docente> caricaTutti();
}
