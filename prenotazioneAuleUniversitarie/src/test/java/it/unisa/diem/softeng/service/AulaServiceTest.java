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
    public void testAggiungiAulaValidaEDuplicata() throws Exception {
        aulaService.aggiungiAula("Aula P1", "Edificio F", 1, 120);
        assertEquals(1, aulaService.getTutteAule().size());
        assertTrue(aulaService.getTutteAule().containsKey("AULA-0001"));

        assertThrows(DatoDuplicatoException.class, () -> {
            aulaService.aggiungiAula("aula p1", "edificio f", 1, 80);
        });

        aulaService.aggiungiAula("Aula P1", "Edificio F", 2, 80);
        assertEquals(2, aulaService.getTutteAule().size());
    }

    @Test
    public void testAggiungiAulaParametriNonValidi() {
        assertThrows(ValidazioneException.class, () -> aulaService.aggiungiAula("", "Edificio F", 1, 50));
        assertThrows(ValidazioneException.class, () -> aulaService.aggiungiAula("P1", null, 1, 50));
        assertThrows(ValidazioneException.class, () -> aulaService.aggiungiAula("P1", "Edificio F", 1, 0));
    }

    @Test
    public void testModificaAula() throws Exception {
        aulaService.aggiungiAula("Aula A", "Edificio E", 0, 100);
        aulaService.aggiungiAula("Aula B", "Edificio E", 0, 150);
        Aula aulaA = aulaService.getTutteAule().get("AULA-0001");

        Aula aggiornata = aulaService.modificaAula("Aula A1", "Edificio E", 1, 110, aulaA);
        assertEquals("AULA-0001", aggiornata.getId());
        assertEquals("AULA A1", aggiornata.getNome());
        assertEquals(110, aggiornata.getCapienza());

        assertThrows(DatoDuplicatoException.class, () -> {
            aulaService.modificaAula("Aula B", "Edificio E", 0, 110, aggiornata);
        });

        assertThrows(ValidazioneException.class, () -> {
            aulaService.modificaAula("Aula X", "Edificio E", 0, 50, null);
        });
    }

    @Test
    public void testEliminaAula() throws Exception {
        aulaService.aggiungiAula("Aula Magna", "Edificio C", 0, 300);
        Aula aula = aulaService.getTutteAule().get("AULA-0001");

        aulaService.eliminaAula(aula);
        assertTrue(aulaService.getTutteAule().isEmpty());

        assertThrows(ValidazioneException.class, () -> aulaService.eliminaAula(null));
        assertThrows(ValidazioneException.class, () -> aulaService.eliminaAula(aula));
    }

    @Test
    public void testCercaAuleECercaDisponibili() throws Exception {
        aulaService.aggiungiAula("Lab Informatica", "Edificio F", 1, 40);
        aulaService.aggiungiAula("Aula Grande", "Edificio F", 0, 200);
        aulaService.aggiungiAula("Aula Studio", "Edificio D", 2, 60);

        List<Aula> filtrate = aulaService.cercaAule("edificio f", 50);
        assertEquals(1, filtrate.size());
        assertEquals("AULA GRANDE", filtrate.get(0).getNome());

        List<Aula> disponibili = aulaService.cercaAuleDisponibili(
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                Arrays.asList("AULA-0001", "AULA-0003")
        );
        assertEquals(1, disponibili.size());
        assertEquals("AULA-0002", disponibili.get(0).getId());
        assertEquals(3, aulaService.cercaAuleDisponibili(LocalDate.now(), LocalTime.of(9, 0), LocalTime.of(10, 0), Collections.emptyList()).size());
    }
}