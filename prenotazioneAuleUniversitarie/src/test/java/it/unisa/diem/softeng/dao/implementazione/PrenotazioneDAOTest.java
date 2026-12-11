/**
 * @file PrenotazioneDAOTest.java
 * @brief Classe di test unitario per la classe PrenotazioneDAO.
 *
 * Verifica il corretto funzionamento delle operazioni CRUD (salvataggio,
 * aggiornamento, eliminazione e caricamento con JOIN) su database SQLite
 * sia per prenotazioni singole che ricorrenti.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.model.TipoAttivita;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Suite di test JUnit 5 per la classe PrenotazioneDAO.
 */
public class PrenotazioneDAOTest {

    private File tempDbFile; /**< File temporaneo per il database SQLite di test. */
    private PrenotazioneDAO prenotazioneDAO; /**< Istanza di PrenotazioneDAO sottoposta a test. */
    private Aula aulaTest; /**< Aula di supporto salvata nel DB per soddisfare le JOIN/FK. */
    private Docente docenteTest; /**< Docente di supporto salvato nel DB per soddisfare le JOIN/FK. */

    /**
     * @brief Inizializza un database SQLite temporaneo isolato con un'aula e un docente di prova.
     *
     * @throws IOException Se si verifica un errore nella creazione del file temporaneo.
     */
    private void init() throws IOException {
        tempDbFile = File.createTempFile("test_prenotazioni_", ".db");
        tempDbFile.deleteOnExit();
        String path = tempDbFile.getAbsolutePath();

        DatabaseManager dbManager = new DatabaseManager(path);
        dbManager.inizializzaArchiviazione();

        // Inserisce un'aula e un docente nel DB temporaneo perché caricaTutti() usa INNER JOIN
        aulaTest = new Aula("A01", "Aula P1", "Edificio F3", 0, 150);
        new AulaDAO(dbManager).salva(aulaTest);

        docenteTest = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        new DocenteDAO(path).salva(docenteTest);

        prenotazioneDAO = new PrenotazioneDAO(path);
    }

    /**
     * @brief Verifica che il costruttore lanci IllegalArgumentException se l'URL è null, vuoto o composto da soli spazi.
     */
    @Test
    public void testCostruttoreNonValido() {
        assertThrows(IllegalArgumentException.class, () -> new PrenotazioneDAO(null));
        assertThrows(IllegalArgumentException.class, () -> new PrenotazioneDAO(""));
        assertThrows(IllegalArgumentException.class, () -> new PrenotazioneDAO("   "));
    }

    /**
     * @brief Verifica il salvataggio e il caricamento di una prenotazione singola (non ricorrente).
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testSalvaECaricaSingola() throws IOException {
        init();
        LocalDate data = LocalDate.of(2026, 12, 15);
        LocalTime inizio = LocalTime.of(9, 0);
        LocalTime fine = LocalTime.of(11, 0);

        Prenotazione p = new Prenotazione(
                "P01", aulaTest, docenteTest, TipoAttivita.LEZIONE,
                "Ingegneria del Software", data, inizio, fine,
                false, null, null
        );
        prenotazioneDAO.salva(p);

        Map<String, Prenotazione> mappa = prenotazioneDAO.caricaTutti();
        assertNotNull(mappa);
        assertEquals(1, mappa.size());
        assertTrue(mappa.containsKey("P01"));

        Prenotazione recuperata = mappa.get("P01");
        assertEquals("INGEGNERIA DEL SOFTWARE", recuperata.getDenominazioneCorso());
        assertEquals(TipoAttivita.LEZIONE, recuperata.getTipo());
        assertEquals(data, recuperata.getData());
        assertEquals(inizio, recuperata.getOraInizio());
        assertEquals(fine, recuperata.getOraFine());
        assertFalse(recuperata.isRicorrente());
        assertNull(recuperata.getIdPrenotazioneRicorrente());
        assertNull(recuperata.getDataTerminePrenotazioneRicorrente());
        assertEquals("A01", recuperata.getAula().getId());
        assertEquals("m.rossi@unisa.it", recuperata.getDocente().getEmail());
    }

    /**
     * @brief Verifica il salvataggio e il caricamento di una prenotazione ricorrente con data di termine.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testSalvaECaricaRicorrente() throws IOException {
        init();
        LocalDate data = LocalDate.of(2026, 10, 1);
        LocalDate dataTermine = LocalDate.of(2026, 12, 20);
        LocalTime inizio = LocalTime.of(14, 0);
        LocalTime fine = LocalTime.of(16, 0);

        Prenotazione p = new Prenotazione(
                "P02", aulaTest, docenteTest, TipoAttivita.SEMINARIO,
                "Seminario AI", data, inizio, fine,
                true, "RIC-100", dataTermine
        );
        prenotazioneDAO.salva(p);

        Map<String, Prenotazione> mappa = prenotazioneDAO.caricaTutti();
        Prenotazione recuperata = mappa.get("P02");
        assertNotNull(recuperata);
        assertTrue(recuperata.isRicorrente());
        assertEquals("RIC-100", recuperata.getIdPrenotazioneRicorrente());
        assertEquals(dataTermine, recuperata.getDataTerminePrenotazioneRicorrente());
    }

    /**
     * @brief Verifica che il metodo salva() lanci IllegalArgumentException se la prenotazione è null.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testSalvaNull() throws IOException {
        init();
        assertThrows(IllegalArgumentException.class, () -> {
            prenotazioneDAO.salva(null);
        });
    }

    /**
     * @brief Verifica l'aggiornamento dei dati di una prenotazione esistente.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testAggiorna() throws IOException {
        init();
        Prenotazione p = new Prenotazione(
                "P01", aulaTest, docenteTest, TipoAttivita.LEZIONE,
                "Analisi 1", LocalDate.of(2026, 11, 10),
                LocalTime.of(9, 0), LocalTime.of(11, 0),
                false, null, null
        );
        prenotazioneDAO.salva(p);

        Prenotazione aggiornata = new Prenotazione(
                "P01", aulaTest, docenteTest, TipoAttivita.ESAME,
                "Appello Analisi 1", LocalDate.of(2026, 11, 12),
                LocalTime.of(10, 0), LocalTime.of(13, 0),
                false, null, null
        );
        prenotazioneDAO.aggiorna(aggiornata);

        Prenotazione recuperata = prenotazioneDAO.caricaTutti().get("P01");
        assertNotNull(recuperata);
        assertEquals(TipoAttivita.ESAME, recuperata.getTipo());
        assertEquals("APPELLO ANALISI 1", recuperata.getDenominazioneCorso());
        assertEquals(LocalDate.of(2026, 11, 12), recuperata.getData());
        assertEquals(LocalTime.of(10, 0), recuperata.getOraInizio());
        assertEquals(LocalTime.of(13, 0), recuperata.getOraFine());
    }

    /**
     * @brief Verifica che il metodo aggiorna() lanci IllegalArgumentException se la prenotazione è null.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testAggiornaNull() throws IOException {
        init();
        assertThrows(IllegalArgumentException.class, () -> {
            prenotazioneDAO.aggiorna(null);
        });
    }

    /**
     * @brief Verifica l'eliminazione di una singola prenotazione tramite il suo ID.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testElimina() throws IOException {
        init();
        Prenotazione p1 = new Prenotazione(
                "P01", aulaTest, docenteTest, TipoAttivita.LEZIONE,
                "Corso 1", LocalDate.of(2026, 11, 10),
                LocalTime.of(9, 0), LocalTime.of(11, 0), false, null, null
        );
        Prenotazione p2 = new Prenotazione(
                "P02", aulaTest, docenteTest, TipoAttivita.LEZIONE,
                "Corso 2", LocalDate.of(2026, 11, 11),
                LocalTime.of(9, 0), LocalTime.of(11, 0), false, null, null
        );
        prenotazioneDAO.salva(p1);
        prenotazioneDAO.salva(p2);

        prenotazioneDAO.elimina("P01");

        Map<String, Prenotazione> mappa = prenotazioneDAO.caricaTutti();
        assertEquals(1, mappa.size());
        assertFalse(mappa.containsKey("P01"));
        assertTrue(mappa.containsKey("P02"));
    }

    /**
     * @brief Verifica che il metodo elimina() lanci IllegalArgumentException per ID nullo, vuoto o composto da soli spazi.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testEliminaIdNonValido() throws IOException {
        init();
        assertThrows(IllegalArgumentException.class, () -> prenotazioneDAO.elimina(null));
        assertThrows(IllegalArgumentException.class, () -> prenotazioneDAO.elimina(""));
        assertThrows(IllegalArgumentException.class, () -> prenotazioneDAO.elimina("   "));
    }

    /**
     * @brief Verifica lo svuotamento completo della tabella prenotazioni tramite eliminaTutti().
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testEliminaTutti() throws IOException {
        init();
        prenotazioneDAO.salva(new Prenotazione(
                "P01", aulaTest, docenteTest, TipoAttivita.LEZIONE,
                "Corso 1", LocalDate.of(2026, 11, 10),
                LocalTime.of(9, 0), LocalTime.of(11, 0), false, null, null
        ));

        prenotazioneDAO.eliminaTutti();
        assertTrue(prenotazioneDAO.caricaTutti().isEmpty());
    }
}