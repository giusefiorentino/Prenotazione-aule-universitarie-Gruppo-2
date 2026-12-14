package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import it.unisa.diem.softeng.model.Docente;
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

class DocenteDAOTest {

    @TempDir
    Path tempDir;

    private String dbPath;
    private DocenteDAO docenteDAO;

    @BeforeEach
    void setUp() {
        dbPath = tempDir.resolve("test_docente_dao.db").toString();
        DatabaseManager dbManager = new DatabaseManager(dbPath);
        dbManager.inizializzaArchiviazione();
        docenteDAO = new DocenteDAO(dbManager);
    }

    @Test
    void testCostruttoreNonValido() {
        assertThrows(IllegalArgumentException.class, () -> new DocenteDAO(null));
    }

    @Test
    void testSalvaCaricaAggiornaEElimina() throws DatabaseNonTrovatoException {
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

        docenteDAO.elimina(Collections.singletonList(d1NuovaMail));

        assertEquals(1, docenteDAO.caricaTutti().size());
        assertFalse(docenteDAO.caricaTutti().containsKey(d1NuovaMail.getEmail()));

        docenteDAO.elimina(new ArrayList<>(docenteDAO.caricaTutti().values()));
        assertTrue(docenteDAO.caricaTutti().isEmpty());
    }

    @Test
    void testVincoliEmailDuplicataLancianoRuntimeException() throws DatabaseNonTrovatoException {
        Docente d1 = new Docente("m.rossi1@docenti.unisa.it", "mario", "rossi");
        Docente d2 = new Docente("l.verdi1@docenti.unisa.it", "luca", "verdi");
        docenteDAO.salva(d1);
        docenteDAO.salva(d2);

        Docente d1Duplicato = new Docente("m.rossi1@docenti.unisa.it", "luigi", "neri");
        assertThrows(RuntimeException.class, () -> docenteDAO.salva(d1Duplicato));

        Docente d1ConMailDiD2 = new Docente("l.verdi1@docenti.unisa.it", "mario", "rossi");
        assertThrows(RuntimeException.class, () -> docenteDAO.aggiornaConEmail("m.rossi1@docenti.unisa.it", d1ConMailDiD2));
    }

    @Test
    void testParametriNonValidi() {
        Docente d = new Docente("m.rossi1@docenti.unisa.it", "MARIO", "ROSSI");
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.salva(null));
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.aggiorna(null));
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.aggiornaConEmail(null, d));
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.aggiornaConEmail("", d));
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.aggiornaConEmail("   ", d));
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.aggiornaConEmail("m.rossi1@docenti.unisa.it", null));
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.elimina(null));
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.elimina(Collections.emptyList()));

        List<Docente> listaConNull = new ArrayList<>();
        listaConNull.add(null);
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.elimina(listaConNull));
    }

    @Test
    void testDatabaseEliminatoLanciaDatabaseNonTrovatoException() {
        Docente d = new Docente("m.rossi1@docenti.unisa.it", "mario", "rossi");
        File dbFile = new File(dbPath);
        assertTrue(dbFile.delete());

        assertThrows(DatabaseNonTrovatoException.class, () -> docenteDAO.salva(d));
        assertThrows(DatabaseNonTrovatoException.class, () -> docenteDAO.aggiorna(d));
        assertThrows(DatabaseNonTrovatoException.class, () -> docenteDAO.aggiornaConEmail("m.rossi1@docenti.unisa.it", d));
        assertThrows(DatabaseNonTrovatoException.class, () -> docenteDAO.elimina(Collections.singletonList(d)));
        assertThrows(DatabaseNonTrovatoException.class, () -> docenteDAO.caricaTutti());
    }
}
