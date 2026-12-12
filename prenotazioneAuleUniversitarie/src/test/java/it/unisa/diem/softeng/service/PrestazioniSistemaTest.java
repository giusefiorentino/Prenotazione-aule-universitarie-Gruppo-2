package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.dao.implementazione.AulaDAO;
import it.unisa.diem.softeng.dao.implementazione.DocenteDAO;
import it.unisa.diem.softeng.dao.implementazione.PrenotazioneDAO;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.TipoAttivita;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PrestazioniSistemaTest {

    private File tempDbFile;
    private AulaService aulaService;
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;

    @BeforeEach
    public void setUp() throws IOException {
        tempDbFile = File.createTempFile("test_prestazioni_sistema_", ".db");
        String path = tempDbFile.getAbsolutePath();
        DatabaseManager dbManager = new DatabaseManager(path);
        dbManager.inizializzaArchiviazione();

        aulaService = new AulaService(new AulaDAO(dbManager));
        docenteService = new DocenteService(new DocenteDAO(path));
        prenotazioneService = new PrenotazioneService(new PrenotazioneDAO(path));
    }

    @AfterEach
    public void tearDown() {
        if (tempDbFile != null && tempDbFile.exists()) {
            tempDbFile.delete();
        }
    }

    @Test
    public void testCaricoOperazioniERicerca() throws Exception {
        for (int i = 1; i <= 30; i++) {
            aulaService.aggiungiAula("Aula " + i, "Edificio F", i % 4, 50 + i);
            docenteService.aggiungiDocente("Nome", "Cognome");
        }

        LocalDate dataBase = LocalDate.now().plusDays(1);
        for (int i = 1; i <= 30; i++) {
            Aula a = aulaService.getTutteAule().get(String.format("AULA-%04d", i));
            Docente d = docenteService.getTuttiDocenti().get("n.cognome" + i + "@docenti.unisa.it");
            prenotazioneService.aggiungiPrenotazione(
                    a, d, TipoAttivita.LEZIONE, "Corso " + i,
                    dataBase.plusDays(i % 10), LocalTime.of(9, 0), LocalTime.of(11, 0), false, null);
        }

        long inizio = System.nanoTime();
        assertEquals(30, prenotazioneService.getPrenotazioniOrdinatePerDataEOra().size());
        assertEquals(30, docenteService.getDocentiOrdinatiPerCognome().size());
        assertFalse(aulaService.cercaAule("EDIFICIO F", 60).isEmpty());
        long durataMs = (System.nanoTime() - inizio) / 1_000_000L;

        assertTrue(durataMs < 2000, "Tempo di risposta troppo elevato: " + durataMs + " ms");
    }
}