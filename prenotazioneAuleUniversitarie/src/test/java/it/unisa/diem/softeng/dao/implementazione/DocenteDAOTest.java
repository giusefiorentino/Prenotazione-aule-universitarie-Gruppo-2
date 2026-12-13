package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.model.Docente;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DocenteDAOTest {

    private File tempDbFile;
    private DocenteDAO docenteDAO;

    @BeforeEach
    public void setUp() throws IOException {
        tempDbFile = File.createTempFile("test_docente_dao_", ".db");
        DatabaseManager dbManager = new DatabaseManager(tempDbFile.getAbsolutePath());
        dbManager.inizializzaArchiviazione();
        docenteDAO = new DocenteDAO(dbManager);
    }

    @AfterEach
    public void tearDown() {
        if (tempDbFile != null && tempDbFile.exists()) {
            tempDbFile.delete();
        }
    }

    @Test
    public void testCostruttoreNonValido() {
        assertThrows(IllegalArgumentException.class, () -> new DocenteDAO(null));
    }

    @Test
    public void testSalvaCaricaAggiornaEElimina() {
        Docente d1 = new Docente("m.rossi1@docenti.unisa.it", "mario", "rossi");
        Docente d2 = new Docente("l.verdi1@docenti.unisa.it", "luca", "verdi");

        docenteDAO.salva(d1);
        docenteDAO.salva(d2);

        Map<String, Docente> tutti = docenteDAO.caricaTutti();
        assertEquals(2, tutti.size());
        assertEquals("MARIO", tutti.get("m.rossi1@docenti.unisa.it").getNome());

        Docente d1Agg = new Docente("m.rossi1@docenti.unisa.it", "marco", "rossi");
        docenteDAO.aggiorna(d1Agg);
        assertEquals("MARCO", docenteDAO.caricaTutti().get("m.rossi1@docenti.unisa.it").getNome());

        Docente d1NuovaMail = new Docente("m.bianchi1@docenti.unisa.it", "marco", "bianchi");
        docenteDAO.aggiornaConEmail("m.rossi1@docenti.unisa.it", d1NuovaMail);

        Map<String, Docente> dopoCambioMail = docenteDAO.caricaTutti();
        assertFalse(dopoCambioMail.containsKey("m.rossi1@docenti.unisa.it"));
        assertTrue(dopoCambioMail.containsKey("m.bianchi1@docenti.unisa.it"));
        assertEquals("BIANCHI", dopoCambioMail.get("m.bianchi1@docenti.unisa.it").getCognome());

        List<Docente> daEliminare = new ArrayList<>();
        daEliminare.add(d1NuovaMail);
        docenteDAO.elimina(daEliminare);

        assertEquals(1, docenteDAO.caricaTutti().size());
        assertFalse(docenteDAO.caricaTutti().containsKey(d1NuovaMail.getEmail()));

        docenteDAO.elimina(new ArrayList<>(docenteDAO.caricaTutti().values()));
        assertTrue(docenteDAO.caricaTutti().isEmpty());
    }

    @Test
    public void testParametriNonValidi() {
        Docente d = new Docente("m.rossi1@docenti.unisa.it", "MARIO", "ROSSI");
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.salva(null));
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.aggiorna(null));
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.aggiornaConEmail(null, d));
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.aggiornaConEmail("", d));
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.aggiornaConEmail("m.rossi1@docenti.unisa.it", null));
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.elimina(null));

        List<Docente> listaConNull = new ArrayList<>();
        listaConNull.add(null);
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.elimina(listaConNull));
    }
}