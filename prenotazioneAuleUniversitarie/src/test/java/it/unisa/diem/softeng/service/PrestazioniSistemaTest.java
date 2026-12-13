package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.dao.implementazione.AulaDAO;
import it.unisa.diem.softeng.dao.implementazione.DocenteDAO;
import it.unisa.diem.softeng.dao.implementazione.PrenotazioneDAO;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.model.TipoAttivita;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PrestazioniSistemaTest {
    
    private static final boolean POPOLA_DB_APP = Boolean.getBoolean("popolaAppDb"); 
    //private static final boolean POPOLA_DB_APP = true;

    private File tempDbFile;
    private String path;
    private DatabaseManager dbManager;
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

        dbManager = new DatabaseManager(path);
        dbManager.inizializzaArchiviazione();

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + path);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM prenotazioni");
            stmt.executeUpdate("DELETE FROM aule");
            stmt.executeUpdate("DELETE FROM docenti");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        aulaDAO = new AulaDAO(dbManager);
        docenteDAO = new DocenteDAO(dbManager);
    }

    @AfterEach
    public void tearDown() {
        if (!POPOLA_DB_APP && tempDbFile != null && tempDbFile.exists()) {
            tempDbFile.delete();
        }
    }

    @Test
    public void testCarico10000Prenotazioni() throws Exception {
        final int TOTALE_AULE = 100;
        final int TOTALE_DOCENTI = 200;
        final int TOTALE_PRENOTAZIONI = 150_000;

        List<Aula> auleCreate = new ArrayList<>();
        String sqlAule = "INSERT INTO aule (id_aula, nome, edificio, piano, capienza) VALUES (?, ?, ?, ?, ?)";

        List<Docente> docentiCreati = new ArrayList<>();
        String sqlDocenti = "INSERT INTO docenti (email, nome, cognome) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + path);
             PreparedStatement psAule = conn.prepareStatement(sqlAule);
             PreparedStatement psDocenti = conn.prepareStatement(sqlDocenti)) {
            conn.setAutoCommit(false);

            for (int i = 1; i <= TOTALE_AULE; i++) {
                String idAula = String.format("AULA-%04d", i);
                String nomeAula = "F" + i;
                String edificio = "" + (char) ('A' + (i % 6));
                int piano = i % 4;
                int capienza = 50 + (i % 200);

                auleCreate.add(new Aula(idAula, nomeAula, edificio, piano, capienza));

                psAule.setString(1, idAula);
                psAule.setString(2, nomeAula);
                psAule.setString(3, edificio);
                psAule.setInt(4, piano);
                psAule.setInt(5, capienza);
                psAule.addBatch();
            }
            psAule.executeBatch();

            for (int i = 1; i <= TOTALE_DOCENTI; i++) {
                char primaLettera = (char) ('A' + ((i - 1) / 26));
                char secondaLettera = (char) ('A' + ((i - 1) % 26));
                String suffisso = "" + primaLettera + secondaLettera;

                String email = "m.rossi" + i + "@docenti.unisa.it";
                String nome = "MARIO " + suffisso;
                String cognome = "ROSSI " + suffisso;

                docentiCreati.add(new Docente(email, nome, cognome));

                psDocenti.setString(1, email);
                psDocenti.setString(2, nome);
                psDocenti.setString(3, cognome);
                psDocenti.addBatch();
            }
            psDocenti.executeBatch();

            conn.commit();
        }

        LocalDate dataBase = LocalDate.now().plusDays(1);
        String sql = "INSERT INTO prenotazioni (id, id_aula, email_docente, tipo_attivita, denominazione_corso, "
                   + "data, ora_inizio, ora_fine, ricorrente, id_prenotazione_ricorrente, data_termine_ricorrente) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + path);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            for (int i = 1; i <= TOTALE_PRENOTAZIONI; i++) {
                String id = String.format("PREN-%06d", i);
                Aula aulaCorrente = auleCreate.get((i - 1) % TOTALE_AULE);
                Docente docenteCorrente = docentiCreati.get((i - 1) % TOTALE_DOCENTI);
                LocalDate data = dataBase.plusDays(i / 10);
                int ora = 8 + (i % 10);

                ps.setString(1, id);
                ps.setString(2, aulaCorrente.getId());
                ps.setString(3, docenteCorrente.getEmail());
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

        long tAule0 = System.nanoTime();
        AulaService aulaService = new AulaService(aulaDAO);
        long tCaricamentoAuleMs = (System.nanoTime() - tAule0) / 1_000_000L;
        assertEquals(TOTALE_AULE, aulaService.getTutteAule().size());

        long tDocenti0 = System.nanoTime();
        DocenteService docenteService = new DocenteService(docenteDAO);
        long tCaricamentoDocentiMs = (System.nanoTime() - tDocenti0) / 1_000_000L;
        assertEquals(TOTALE_DOCENTI, docenteService.getTuttiDocenti().size());

        long t0 = System.nanoTime();
        PrenotazioneService prenService = new PrenotazioneService(new PrenotazioneDAO(dbManager));
        long tCaricamentoMs = (System.nanoTime() - t0) / 1_000_000L;

        int caricate = prenService.getTuttePrenotazioni().size();
        assertEquals(TOTALE_PRENOTAZIONI, caricate);

        long t1 = System.nanoTime();
        assertEquals(TOTALE_PRENOTAZIONI, prenService.getPrenotazioniOrdinatePerDataEOra().size());
        long tOrdinamentoMs = (System.nanoTime() - t1) / 1_000_000L;

        System.out.println("=== TEST CARICO 100 AULE, 200 DOCENTI, 150.000 PRENOTAZIONI ===");
        System.out.println("Database usato: " + path);
        System.out.println("Tempo caricamento 100 aule da SQLite: " + tCaricamentoAuleMs + " ms");
        System.out.println("Tempo caricamento 200 docenti da SQLite: " + tCaricamentoDocentiMs + " ms");
        System.out.println("Prenotazioni verificate in memoria: " + caricate);
        System.out.println("Tempo caricamento 150.000 prenotazioni da SQLite: " + tCaricamentoMs + " ms");
        System.out.println("Tempo ordinamento 150.000 prenotazioni: " + tOrdinamentoMs + " ms");

        assertTrue(tCaricamentoMs < 5_000, "Caricamento troppo lento: " + tCaricamentoMs + " ms");
        assertTrue(tOrdinamentoMs < 1_500, "Ordinamento troppo lento: " + tOrdinamentoMs + " ms");

        if (!POPOLA_DB_APP) {
            List<Prenotazione> daEliminare = new ArrayList<>(prenService.getTuttePrenotazioni().values());

            long t2 = System.nanoTime();
            prenService.eliminaPrenotazioni(daEliminare);
            long tEliminazioneMs = (System.nanoTime() - t2) / 1_000_000L;

            assertEquals(0, prenService.getTuttePrenotazioni().size());
            System.out.println("Tempo eliminazione 150.000 prenotazioni: " + tEliminazioneMs + " ms");
            assertTrue(tEliminazioneMs < 15_000, "Eliminazione troppo lenta: " + tEliminazioneMs + " ms");
        }
    }
}