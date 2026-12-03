package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.AulaDAOInterface;
import it.unisa.diem.softeng.exception.DatoDuplicatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Aula;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AulaService {
    private final AulaDAOInterface aulaDAO;
    private final List<Aula> aule;

    public AulaService(AulaDAOInterface aulaDAO) {
        this.aulaDAO = aulaDAO;
        this.aule = aulaDAO.caricaTutti();
    }
    
    
    public String generaID(){
        
        return "";
        
    }

    public void aggiungiAula(Aula aula) throws DatoDuplicatoException, ValidazioneException {
        // Logica aggiunta
    }

    public void modificaAula(Aula aula) throws ValidazioneException {
        // Logica modifica
    }

    public void eliminaAula(Aula aula) {
        // Logica eliminazione
    }

    public List<Aula> cercaAule(String filtroTesto, int capienzaMinima) {
        return new ArrayList<>();
    }
    
    
    //solo lista degli id delle aule occupate per evitare accoppiamento
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine, List<String> idAuleOccupate) {
        return new ArrayList<>();
    }

    public List<Aula> getTutteAule() {
        return aule;
    }
}
