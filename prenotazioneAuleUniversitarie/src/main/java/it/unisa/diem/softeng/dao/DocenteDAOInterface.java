package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.model.Docente;
import java.util.List;

public interface DocenteDAOInterface {
    public void salvaTutti(List<Docente> docenti);
    public List<Docente> caricaTutti();
}
