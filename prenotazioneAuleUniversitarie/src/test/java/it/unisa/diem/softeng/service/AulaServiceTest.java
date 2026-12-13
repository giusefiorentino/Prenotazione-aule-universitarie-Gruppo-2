package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.dao.implementazione.AulaDAO;
import it.unisa.diem.softeng.exception.DatoDuplicatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Aula;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AulaServiceTest {

    private File tempDbFile;
    private AulaService aulaService;

    @BeforeEach
    public void setUp() throws IOException {
        tempDbFile = File.createTempFile("test_aula_service_", ".db");
        DatabaseManager dbManager = new DatabaseManager(tempDbFile.getAbsolutePath());
        dbManager.inizializzaArchiviazione();
        AulaDAO aulaDAO = new AulaDAO(dbManager);
        aulaService = new AulaService(aulaDAO);
    }

    @AfterEach
    public void tearDown() {
        if (tempDbFile != null && tempDbFile.exists()) {
            tempDbFile.delete();
        }
    }

    @Test
    public void testAggiungiAulaGenerazioneIdEDuplicati() throws Exception {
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
    public void testAggiungiAulaValidazione() {
        assertThrows(ValidazioneException.class, () -> aulaService.aggiungiAula("", "Edificio F", 1, 50));
        assertThrows(ValidazioneException.class, () -> aulaService.aggiungiAula(null, "Edificio F", 1, 50));
        assertThrows(ValidazioneException.class, () -> aulaService.aggiungiAula("Aula P1", "   ", 1, 50));
        assertThrows(ValidazioneException.class, () -> aulaService.aggiungiAula("Aula P1", "Edificio F", 1, 0));
        assertThrows(ValidazioneException.class, () -> aulaService.aggiungiAula("Aula P1", "Edificio F", 1, -10));
    }

    @Test
    public void testModificaEEliminaAulaConRiutilizzoId() throws Exception {
        aulaService.aggiungiAula("Aula 1", "Edificio E", 0, 60);
        aulaService.aggiungiAula("Aula 2", "Edificio E", 0, 70);

        Aula a1 = aulaService.getTutteAule().get("AULA-0001");
        Aula modificata = aulaService.modificaAula("Aula Magna", "Edificio E", 0, 200, a1);
        assertEquals("AULA MAGNA", modificata.getNome());
        assertEquals(200, aulaService.getTutteAule().get("AULA-0001").getCapienza());

        assertThrows(DatoDuplicatoException.class, () -> {
            aulaService.modificaAula("Aula 2", "Edificio E", 0, 200, modificata);
        });

        List<Aula> daEliminare = new ArrayList<>();
        daEliminare.add(modificata);
        aulaService.eliminaAule(daEliminare);
        assertFalse(aulaService.getTutteAule().containsKey("AULA-0001"));

        aulaService.aggiungiAula("Aula 3", "Edificio E", 1, 90);
        assertTrue(aulaService.getTutteAule().containsKey("AULA-0001"));

        assertThrows(ValidazioneException.class, () -> aulaService.eliminaAule(null));
    }

    @Test
    public void testCercaAuleEAuleDisponibili() throws Exception {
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
}