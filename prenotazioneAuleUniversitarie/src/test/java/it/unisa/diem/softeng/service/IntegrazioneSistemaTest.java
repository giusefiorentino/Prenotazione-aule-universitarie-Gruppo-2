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

public class IntegrazioneSistemaTest {

    private File tempDbFile;
    private String dbPath;

    @BeforeEach
    public void setUp() throws IOException {
        tempDbFile = File.createTempFile("test_integrazione_sistema_", ".db");
        dbPath = tempDbFile.getAbsolutePath();
        DatabaseManager dbManager = new DatabaseManager(dbPath);
        dbManager.inizializzaArchiviazione();
    }

    @AfterEach
    public void tearDown() {
        if (tempDbFile != null && tempDbFile.exists()) {
            tempDbFile.delete();
        }
    }

    @Test
    public void testFlussoEndToEndEPersistenzaRiavvio() throws Exception {
        DatabaseManager db1 = new DatabaseManager(dbPath);
        AulaService aulaService1 = new AulaService(new AulaDAO(db1));
        DocenteService docenteService1 = new DocenteService(new DocenteDAO(dbPath));
        PrenotazioneService prenService1 = new PrenotazioneService(new PrenotazioneDAO(dbPath));

        aulaService1.aggiungiAula("Aula P1", "Edificio F", 1, 120);
        docenteService1.aggiungiDocente("Mario", "Rossi");

        Aula aula = aulaService1.getTutteAule().get("AULA-0001");
        Docente docente = docenteService1.getTuttiDocenti().get("m.rossi1@docenti.unisa.it");

        LocalDate data = LocalDate.now().plusDays(3);
        prenService1.aggiungiPrenotazione(
                aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0), false, null);

        // Simula chiusura e riapertura dell'applicazione ricaricando i Service dal file SQLite
        DatabaseManager db2 = new DatabaseManager(dbPath);
        AulaService aulaService2 = new AulaService(new AulaDAO(db2));
        DocenteService docenteService2 = new DocenteService(new DocenteDAO(dbPath));
        PrenotazioneService prenService2 = new PrenotazioneService(new PrenotazioneDAO(dbPath));

        assertEquals(1, aulaService2.getTutteAule().size());
        assertEquals(1, docenteService2.getTuttiDocenti().size());
        assertEquals(1, prenService2.getTuttePrenotazioni().size());
        assertEquals("INGEGNERIA DEL SOFTWARE",
                prenService2.getTuttePrenotazioni().get("PREN-0001").getDenominazioneCorso());

        // Verifica coerenza dell'eliminazione in cascata aula -> prenotazioni
        prenService2.cancellaPrenotazioniPerAula(aula.getId());
        aulaService2.eliminaAula(aula);

        PrenotazioneService prenService3 = new PrenotazioneService(new PrenotazioneDAO(dbPath));
        assertTrue(prenService3.getTuttePrenotazioni().isEmpty());
    }
}