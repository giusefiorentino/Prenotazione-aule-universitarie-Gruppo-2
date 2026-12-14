package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.dao.implementazione.AulaDAO;
import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import it.unisa.diem.softeng.exception.DatoDuplicatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Aula;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class AulaServiceTest {

    @TempDir
    Path tempDir;

    private String dbPath;
    private AulaService aulaService;

    @BeforeEach
    void setUp() throws DatabaseNonTrovatoException {
        dbPath = tempDir.resolve("test_aula_service.db").toString();
        DatabaseManager dbManager = new DatabaseManager(dbPath);
        dbManager.inizializzaArchiviazione();
        AulaDAO aulaDAO = new AulaDAO(dbManager);
        aulaService = new AulaService(aulaDAO);
    }

    @Test
    void testCostruttoreNull() {
        assertThrows(NullPointerException.class, () -> new AulaService(null));
    }

    @Test
    void testAggiungiAulaGenerazioneIdEDuplicati() throws Exception {
        aulaService.aggiungiAula("Aula P1", "Edificio F", 1, 100);
        aulaService.aggiungiAula("Aula P2", "Edificio F", 1, 80);

        assertEquals(2, aulaService.getTutteAule().size());
        assertTrue(aulaService.getTutteAule().containsKey("AULA-0001"));
        assertTrue(aulaService.getTutteAule().containsKey("AULA-0002"));

        assertThrows(DatoDuplicatoException.class, () -> {
            aulaService.aggiungiAula("  aula p1 ", "EDIFICIO F", 1, 120);
        });

        aulaService.aggiungiAula("Aula P1", "Edificio F", 2, 100);
        assertEquals(3, aulaService.getTutteAule().size());
    }

    @Test
    void testAggiungiAulaValidazione() {
        assertThrows(ValidazioneException.class, () -> aulaService.aggiungiAula("", "Edificio F", 1, 50));
        assertThrows(ValidazioneException.class, () -> aulaService.aggiungiAula(null, "Edificio F", 1, 50));
        assertThrows(ValidazioneException.class, () -> aulaService.aggiungiAula("Aula P1", "   ", 1, 50));
        assertThrows(ValidazioneException.class, () -> aulaService.aggiungiAula("Aula P1", null, 1, 50));
        assertThrows(ValidazioneException.class, () -> aulaService.aggiungiAula("Aula P1", "Edificio F", 1, 0));
        assertThrows(ValidazioneException.class, () -> aulaService.aggiungiAula("Aula P1", "Edificio F", 1, -10));
    }

    @Test
    void testModificaEEliminaAulaConRiutilizzoId() throws Exception {
        aulaService.aggiungiAula("Aula 1", "Edificio E", 0, 60);
        aulaService.aggiungiAula("Aula 2", "Edificio E", 0, 70);

        Aula a1 = aulaService.getTutteAule().get("AULA-0001");

        Aula stessaAulaCapienzaMod = aulaService.modificaAula("Aula 1", "Edificio E", 0, 150, a1);
        assertEquals(150, stessaAulaCapienzaMod.getCapienza());

        Aula modificata = aulaService.modificaAula("Aula Magna", "Edificio E", 0, 200, stessaAulaCapienzaMod);
        assertEquals("AULA MAGNA", modificata.getNome());
        assertEquals(200, aulaService.getTutteAule().get("AULA-0001").getCapienza());

        assertThrows(DatoDuplicatoException.class, () -> {
            aulaService.modificaAula("Aula 2", "Edificio E", 0, 200, modificata);
        });

        Aula aulaInesistente = new Aula("AULA-9999", "FINTA", "EDIFICIO X", 1, 50);
        assertThrows(ValidazioneException.class, () -> aulaService.modificaAula("Nuova", "Edificio E", 0, 100, null));
        assertThrows(ValidazioneException.class, () -> aulaService.modificaAula("Nuova", "Edificio E", 0, 100, aulaInesistente));
        assertThrows(ValidazioneException.class, () -> aulaService.modificaAula("", "Edificio E", 0, 100, modificata));

        aulaService.eliminaAule(Collections.singletonList(modificata));
        assertFalse(aulaService.getTutteAule().containsKey("AULA-0001"));

        aulaService.aggiungiAula("Aula 3", "Edificio E", 1, 90);
        assertTrue(aulaService.getTutteAule().containsKey("AULA-0001"));

        assertThrows(ValidazioneException.class, () -> aulaService.eliminaAule(null));
        assertThrows(ValidazioneException.class, () -> aulaService.eliminaAule(Collections.emptyList()));
    }

    @Test
    void testCercaAuleEAuleDisponibili() throws Exception {
        aulaService.aggiungiAula("Aula P1", "Edificio F", 1, 100);
        aulaService.aggiungiAula("Aula P2", "Edificio F", 1, 50);
        aulaService.aggiungiAula("Lab 1", "Edificio E", 0, 30);

        List<Aula> filtrate = aulaService.cercaAule("edificio f", 60);
        assertEquals(1, filtrate.size());
        assertEquals("AULA P1", filtrate.get(0).getNome());

        LocalDate domani = LocalDate.now().plusDays(1);
        List<Aula> disponibili = aulaService.cercaAuleDisponibili(
                domani, LocalTime.of(9, 0), LocalTime.of(11, 0),
                Arrays.asList("AULA-0001", "AULA-0003"));
        assertEquals(1, disponibili.size());
        assertEquals("AULA-0002", disponibili.get(0).getId());

        assertEquals(3, aulaService.cercaAuleDisponibili(
                domani, LocalTime.of(9, 0), LocalTime.of(11, 0),
                Collections.emptyList()).size());
    }

    @Test
    void testDatabaseEliminatoLanciaDatabaseNonTrovatoException() throws Exception {
        aulaService.aggiungiAula("Aula P1", "Edificio F", 1, 100);
        Aula a1 = aulaService.getTutteAule().get("AULA-0001");

        File dbFile = new File(dbPath);
        assertTrue(dbFile.delete());

        assertThrows(DatabaseNonTrovatoException.class, () -> aulaService.aggiungiAula("Aula P2", "Edificio F", 1, 80));
        assertThrows(DatabaseNonTrovatoException.class, () -> aulaService.modificaAula("Aula Mod", "Edificio F", 1, 80, a1));
        assertThrows(DatabaseNonTrovatoException.class, () -> aulaService.eliminaAule(Collections.singletonList(a1)));
    }
}
