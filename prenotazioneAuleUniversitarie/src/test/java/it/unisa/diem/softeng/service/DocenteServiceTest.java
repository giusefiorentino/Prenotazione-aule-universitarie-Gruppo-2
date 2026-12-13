package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.dao.implementazione.DocenteDAO;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Docente;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DocenteServiceTest {

    private File tempDbFile;
    private DocenteService docenteService;

    @BeforeEach
    public void setUp() throws IOException {
        tempDbFile = File.createTempFile("test_docente_service_", ".db");
        String path = tempDbFile.getAbsolutePath();
        DatabaseManager dbManager = new DatabaseManager(path);
        dbManager.inizializzaArchiviazione();
        DocenteDAO docenteDAO = new DocenteDAO(dbManager);
        docenteService = new DocenteService(docenteDAO);
    }

    @AfterEach
    public void tearDown() {
        if (tempDbFile != null && tempDbFile.exists()) {
            tempDbFile.delete();
        }
    }

    @Test
    public void testAggiungiDocenteEOmonimia() throws Exception {
        docenteService.aggiungiDocente("Mario", "Rossi");
        docenteService.aggiungiDocente("Marco", "Rossi");

        assertEquals(2, docenteService.getTuttiDocenti().size());
        assertTrue(docenteService.getTuttiDocenti().containsKey("m.rossi1@docenti.unisa.it"));
        assertTrue(docenteService.getTuttiDocenti().containsKey("m.rossi2@docenti.unisa.it"));
    }

    @Test
    public void testAggiungiDocenteNonValido() {
        assertThrows(ValidazioneException.class, () -> docenteService.aggiungiDocente("", "Rossi"));
        assertThrows(ValidazioneException.class, () -> docenteService.aggiungiDocente("Mario", null));
        assertThrows(ValidazioneException.class, () -> docenteService.aggiungiDocente("Mario123", "Rossi"));
    }

    @Test
    public void testModificaEEliminaDocente() throws Exception {
        docenteService.aggiungiDocente("Luigi", "Bianchi");
        Docente originale = docenteService.getTuttiDocenti().get("l.bianchi1@docenti.unisa.it");

        Docente aggiornato = docenteService.modificaDocente("Luca", "Verdi", originale);
        assertEquals("l.verdi1@docenti.unisa.it", aggiornato.getEmail());
        assertFalse(docenteService.getTuttiDocenti().containsKey("l.bianchi1@docenti.unisa.it"));

        List<Docente> daEliminare = new ArrayList<>();
        daEliminare.add(aggiornato);
        docenteService.eliminaDocenti(daEliminare);
        assertTrue(docenteService.getTuttiDocenti().isEmpty());

        assertThrows(ValidazioneException.class, () -> docenteService.eliminaDocenti(null));
    }

    @Test
    public void testCercaEOrdinamentoDocenti() throws Exception {
        docenteService.aggiungiDocente("Anna", "Russo");
        docenteService.aggiungiDocente("Bruno", "Esposito");
        docenteService.aggiungiDocente("Carlo", "Esposito");

        List<Docente> ordinati = docenteService.getDocentiOrdinatiPerCognome();
        assertEquals(3, ordinati.size());
        assertEquals("BRUNO", ordinati.get(0).getNome());
        assertEquals("CARLO", ordinati.get(1).getNome());
        assertEquals("ANNA", ordinati.get(2).getNome());

        List<Docente> filtrati = docenteService.cercaDocenti("esposito");
        assertEquals(2, filtrati.size());
    }
}