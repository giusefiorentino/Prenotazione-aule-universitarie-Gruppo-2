package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.DocenteDAOInterface;
import it.unisa.diem.softeng.exception.DatoDuplicatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Docente;
import java.util.ArrayList;
import java.util.List;

public class DocenteService {
    private final DocenteDAOInterface docenteDAO;
    private final List<Docente> docenti;

    public DocenteService(DocenteDAOInterface docenteDAO) {
        this.docenteDAO = docenteDAO;
        this.docenti = docenteDAO.caricaTutti();
    }
    
    public String generaEmail(String nome, String cognome){
        //
        return "";
    }
    
    public void aggiungiDocente(String nome, String cognome) throws DatoDuplicatoException, ValidazioneException {
        // Logica aggiunta
    }

    public void modificaDocente(Docente docente) throws ValidazioneException {
        // Logica modifica
    }

    public void eliminaDocente(Docente docente) {
        // Logica eliminazione
    }

    public List<Docente> cercaDocenti(String filtro) {
        return new ArrayList<>();
    }

    public List<Docente> getDocentiOrdinatiPerCognome() {
        return new ArrayList<>();
    }

    public List<Docente> getTuttiDocenti() {
        return docenti;
    }
}
