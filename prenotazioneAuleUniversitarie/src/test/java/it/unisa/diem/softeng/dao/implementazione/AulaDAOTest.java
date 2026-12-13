package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.model.Aula;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AulaDAOTest {

    private File tempDbFile;
    private AulaDAO aulaDAO;

    @BeforeEach
    public void setUp() throws IOException {
        tempDbFile = File.createTempFile("test_aula_dao_", ".db");
        DatabaseManager dbManager = new DatabaseManager(tempDbFile.getAbsolutePath());
        dbManager.inizializzaArchiviazione();
        aulaDAO = new AulaDAO(dbManager);
    }

    @AfterEach
    public void tearDown() {
        if (tempDbFile != null && tempDbFile.exists()) {
            tempDbFile.delete();
        }
    }

    @Test
    public void testCostruttoreNonValido() {
        assertThrows(IllegalArgumentException.class, () -> new AulaDAO(null));
    }

    @Test
    public void testSalvaCaricaTuttiAggiornaElimina() {
        Aula a1 = new Aula("AULA-0001", "aula p1", "edificio f", 1, 100);
        Aula a2 = new Aula("AULA-0002", "aula p2", "edificio f", 2, 80);

        aulaDAO.salva(a1);
        aulaDAO.salva(a2);

        Map<String, Aula> tutte = aulaDAO.caricaTutti();
        assertEquals(2, tutte.size());
        assertEquals("AULA P1", tutte.get("AULA-0001").getNome());
        assertEquals("EDIFICIO F", tutte.get("AULA-0001").getEdificio());

        Aula a1Mod = new Aula("AULA-0001", "aula magna", "edificio e", 0, 250);
        aulaDAO.aggiorna(a1Mod);

        Aula ricaricata = aulaDAO.caricaTutti().get("AULA-0001");
        assertEquals("AULA MAGNA", ricaricata.getNome());
        assertEquals("EDIFICIO E", ricaricata.getEdificio());
        assertEquals(0, ricaricata.getPiano());
        assertEquals(250, ricaricata.getCapienza());

        List<Aula> daEliminare = new ArrayList<>();
        daEliminare.add(a1Mod);
        aulaDAO.elimina(daEliminare);

        assertEquals(1, aulaDAO.caricaTutti().size());
        assertFalse(aulaDAO.caricaTutti().containsKey("AULA-0001"));

        aulaDAO.elimina(new ArrayList<>(aulaDAO.caricaTutti().values()));
        assertTrue(aulaDAO.caricaTutti().isEmpty());
    }

    @Test
    public void testParametriNonValidi() {
        assertThrows(IllegalArgumentException.class, () -> aulaDAO.salva(null));
        assertThrows(IllegalArgumentException.class, () -> aulaDAO.aggiorna(null));
        assertThrows(IllegalArgumentException.class, () -> aulaDAO.elimina(null));

        List<Aula> listaConNull = new ArrayList<>();
        listaConNull.add(null);
        assertThrows(IllegalArgumentException.class, () -> aulaDAO.elimina(listaConNull));
    }
}