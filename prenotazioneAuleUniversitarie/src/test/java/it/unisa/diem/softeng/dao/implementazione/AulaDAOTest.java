package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import it.unisa.diem.softeng.model.Aula;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class AulaDAOTest {

    @TempDir
    Path tempDir;

    private String dbPath;
    private AulaDAO aulaDAO;

    @BeforeEach
    void setUp() {
        dbPath = tempDir.resolve("test_aula_dao.db").toString();
        DatabaseManager dbManager = new DatabaseManager(dbPath);
        dbManager.inizializzaArchiviazione();
        aulaDAO = new AulaDAO(dbManager);
    }

    @Test
    void testCostruttoreNonValido() {
        assertThrows(IllegalArgumentException.class, () -> new AulaDAO(null));
    }

    @Test
    void testSalvaCaricaTuttiAggiornaElimina() throws DatabaseNonTrovatoException {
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

        aulaDAO.elimina(Collections.singletonList(a1Mod));

        assertEquals(1, aulaDAO.caricaTutti().size());
        assertFalse(aulaDAO.caricaTutti().containsKey("AULA-0001"));

        aulaDAO.elimina(new ArrayList<>(aulaDAO.caricaTutti().values()));
        assertTrue(aulaDAO.caricaTutti().isEmpty());
    }

    @Test
    void testSalvaIdDuplicatoLanciaRuntimeException() throws DatabaseNonTrovatoException {
        Aula a1 = new Aula("AULA-0001", "aula p1", "edificio f", 1, 100);
        Aula a1Duplicata = new Aula("AULA-0001", "aula p2", "edificio e", 2, 50);

        aulaDAO.salva(a1);
        assertThrows(RuntimeException.class, () -> aulaDAO.salva(a1Duplicata));
    }

    @Test
    void testParametriNonValidi() {
        assertThrows(IllegalArgumentException.class, () -> aulaDAO.salva(null));
        assertThrows(IllegalArgumentException.class, () -> aulaDAO.aggiorna(null));
        assertThrows(IllegalArgumentException.class, () -> aulaDAO.elimina(null));
        assertThrows(IllegalArgumentException.class, () -> aulaDAO.elimina(Collections.emptyList()));

        List<Aula> listaConNull = new ArrayList<>();
        listaConNull.add(null);
        assertThrows(IllegalArgumentException.class, () -> aulaDAO.elimina(listaConNull));
    }

    @Test
    void testDatabaseEliminatoLanciaDatabaseNonTrovatoException() {
        Aula a1 = new Aula("AULA-0001", "aula p1", "edificio f", 1, 100);
        File dbFile = new File(dbPath);
        assertTrue(dbFile.delete());

        assertThrows(DatabaseNonTrovatoException.class, () -> aulaDAO.salva(a1));
        assertThrows(DatabaseNonTrovatoException.class, () -> aulaDAO.aggiorna(a1));
        assertThrows(DatabaseNonTrovatoException.class, () -> aulaDAO.elimina(Collections.singletonList(a1)));
        assertThrows(DatabaseNonTrovatoException.class, () -> aulaDAO.caricaTutti());
    }
}
