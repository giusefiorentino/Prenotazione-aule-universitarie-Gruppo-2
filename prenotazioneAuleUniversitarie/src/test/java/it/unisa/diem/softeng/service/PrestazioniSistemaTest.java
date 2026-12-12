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
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PrestazioniSistemaTest {

    // Metti true solo se vuoi lasciare prenotazioni.db pieno con 150.000 record per avviare l'app grafica;
    // lascia false per i normali test JUnit automatici (che usano un DB temporaneo pulito).
    private static final boolean POPOLA_DB_APP = Boolean.getBoolean("popolaAppDb");

    private File tempDbFile;
    private String path;
    private AulaDAO aulaDAO;
    private DocenteDAO docenteDAO;

    @BeforeEach
    public void setUp() throws IOException {
        if (POPOLA_DB_APP) {
            path = "prenotazioni.db";
        } else {
            tempDbFile = File.createTempFile("test_carico_150k_", ".db");
            path = tempDbFile.getAbsolutePath();
        }

        DatabaseManager dbManager = new DatabaseManager(path);
        dbManager.inizializzaArchiviazione();

        // Pulisce eventuali dati precedenti se si sta rigenerando prenotazioni.db
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + path);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM prenotazioni");
            stmt.executeUpdate("DELETE FROM aule");
            stmt.executeUpdate("DELETE FROM docenti");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        aulaDAO = new AulaDAO(dbManager);
        docenteDAO = new DocenteDAO(path);
    }

    @AfterEach
    public void tearDown() {
        if (!POPOLA_DB_APP && tempDbFile != null && tempDbFile.exists()) {
            tempDbFile.delete();
        }
    }

    @Test
    public void testCarico150000Prenotazioni() throws Exception {
        final int TOTALE_PRENOTAZIONI = 150_000;

        Aula aulaBase = new Aula("AULA-0001", "AULA F1", "EDIFICIO F", 0, 150);
        aulaDAO.salva(aulaBase);

        Docente docenteBase = new Docente("m.rossi@docenti.unisa.it", "MARIO", "ROSSI");
        docenteDAO.salva(docenteBase);

        LocalDate dataBase = LocalDate.now().plusDays(1);
        String sql = "INSERT INTO prenotazioni (id, id_aula, email_docente, tipo_attivita, denominazione_corso, "
                   + "data, ora_inizio, ora_fine, ricorrente, id_prenotazione_ricorrente, data_termine_ricorrente) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + path);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            for (int i = 1; i <= TOTALE_PRENOTAZIONI; i++) {
                String id = String.format("PREN-%06d", i);
                LocalDate data = dataBase.plusDays(i / 10);
                int ora = 8 + (i % 10);

                ps.setString(1, id);
                ps.setString(2, aulaBase.getId());
                ps.setString(3, docenteBase.getEmail());
                ps.setString(4, TipoAttivita.LEZIONE.name());
                ps.setString(5, "CORSO " + i);
                ps.setString(6, data.toString());
                ps.setString(7, LocalTime.of(ora, 0).toString());
                ps.setString(8, LocalTime.of(ora + 1, 0).toString());
                ps.setInt(9, 0);
                ps.setNull(10, java.sql.Types.VARCHAR);
                ps.setNull(11, java.sql.Types.VARCHAR);
                ps.addBatch();

                if (i % 10_000 == 0) {
                    ps.executeBatch();
                }
            }
            ps.executeBatch();
            conn.commit();
        }

        long t0 = System.nanoTime();
        PrenotazioneService prenService = new PrenotazioneService(new PrenotazioneDAO(path));
        long tCaricamentoMs = (System.nanoTime() - t0) / 1_000_000L;

        int caricate = prenService.getTuttePrenotazioni().size();
        assertEquals(TOTALE_PRENOTAZIONI, caricate);

        long t1 = System.nanoTime();
        assertEquals(TOTALE_PRENOTAZIONI, prenService.getPrenotazioniOrdinatePerDataEOra().size());
        long tOrdinamentoMs = (System.nanoTime() - t1) / 1_000_000L;

        System.out.println("=== TEST CARICO 150.000 PRENOTAZIONI ===");
        System.out.println("Database usato: " + path);
        System.out.println("Prenotazioni verificate in memoria: " + caricate);
        System.out.println("Tempo caricamento 150.000 prenotazioni da SQLite: " + tCaricamentoMs + " ms");
        System.out.println("Tempo ordinamento 150.000 prenotazioni: " + tOrdinamentoMs + " ms");

        assertTrue(tCaricamentoMs < 15_000, "Caricamento troppo lento: " + tCaricamentoMs + " ms");
        assertTrue(tOrdinamentoMs < 5_000, "Ordinamento troppo lento: " + tOrdinamentoMs + " ms");
    }
}