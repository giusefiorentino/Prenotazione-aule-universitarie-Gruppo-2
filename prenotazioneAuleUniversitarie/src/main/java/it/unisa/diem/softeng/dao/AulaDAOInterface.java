package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.model.Aula;
import java.util.List;

public interface AulaDAOInterface {
    public void salvaTutti(List<Aula> aule);
    public List<Aula> caricaTutti();
}
