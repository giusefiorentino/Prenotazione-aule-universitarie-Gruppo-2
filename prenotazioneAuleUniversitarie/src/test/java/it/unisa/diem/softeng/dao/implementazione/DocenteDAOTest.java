/**
 * @file DocenteDAOTest.java
 * @brief Classe di test unitario per la classe DocenteDAO.
 *
 * Verifica il corretto funzionamento delle operazioni CRUD (salvataggio,
 * aggiornamento, eliminazione e caricamento) su database SQLite e il rispetto
 * delle precondizioni sui parametri.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.model.Docente;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Suite di test JUnit 5 per la classe DocenteDAO.
 */
public class DocenteDAOTest {

    private File tempDbFile; /**< File temporaneo per il database SQLite di test. */
    private DocenteDAO docenteDAO; /**< Istanza di DocenteDAO sottoposta a test. */

    /**
     * @brief Inizializza un database SQLite temporaneo isolato prima di ogni test.
     *
     * @throws IOException Se si verifica un errore nella creazione del file temporaneo.
     */
    private void init() throws IOException {
        tempDbFile = File.createTempFile("test_docenti_", ".db");
        tempDbFile.deleteOnExit();
        String path = tempDbFile.getAbsolutePath();

        // Crea la struttura delle tabelle sul database temporaneo
        DatabaseManager dbManager = new DatabaseManager(path);
        dbManager.inizializzaArchiviazione();

        docenteDAO = new DocenteDAO(path);
    }

    /**
     * @brief Verifica che il costruttore lanci IllegalArgumentException se l'URL è null, vuoto o composto da soli spazi.
     */
    @Test
    public void testCostruttoreNonValido() {
        assertThrows(IllegalArgumentException.class, () -> new DocenteDAO(null));
        assertThrows(IllegalArgumentException.class, () -> new DocenteDAO(""));
        assertThrows(IllegalArgumentException.class, () -> new DocenteDAO("   "));
    }

    /**
     * @brief Verifica il corretto salvataggio di un docente e il successivo recupero tramite caricaTutti().
     *
     * Controlla inoltre che nome e cognome vengano normalizzati in maiuscolo.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testSalvaECaricaTutti() throws IOException {
        init();
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        docenteDAO.salva(docente);

        Map<String, Docente> docenti = docenteDAO.caricaTutti();
        assertNotNull(docenti);
        assertEquals(1, docenti.size());
        assertTrue(docenti.containsKey("m.rossi@unisa.it"));

        Docente recuperato = docenti.get("m.rossi@unisa.it");
        assertEquals("m.rossi@unisa.it", recuperato.getEmail());
        assertEquals("MARIO", recuperato.getNome());
        assertEquals("ROSSI", recuperato.getCognome());
    }

    /**
     * @brief Verifica che il metodo salva() lanci IllegalArgumentException se il docente è null.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testSalvaNull() throws IOException {
        init();
        assertThrows(IllegalArgumentException.class, () -> {
            docenteDAO.salva(null);
        });
    }

    /**
     * @brief Verifica l'aggiornamento dei dati di un docente già presente nel database.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testAggiorna() throws IOException {
        init();
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        docenteDAO.salva(docente);

        Docente docenteAggiornato = new Docente("m.rossi@unisa.it", "Luigi", "Bianchi");
        docenteDAO.aggiorna(docenteAggiornato);

        Map<String, Docente> docenti = docenteDAO.caricaTutti();
        Docente recuperato = docenti.get("m.rossi@unisa.it");
        assertNotNull(recuperato);
        assertEquals("LUIGI", recuperato.getNome());
        assertEquals("BIANCHI", recuperato.getCognome());
    }

    /**
     * @brief Verifica che il metodo aggiorna() lanci IllegalArgumentException se il docente è null.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testAggiornaNull() throws IOException {
        init();
        assertThrows(IllegalArgumentException.class, () -> {
            docenteDAO.aggiorna(null);
        });
    }

    /**
     * @brief Verifica l'eliminazione di un singolo docente tramite la sua email.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testElimina() throws IOException {
        init();
        Docente d1 = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        Docente d2 = new Docente("l.verdi@unisa.it", "Luca", "Verdi");
        docenteDAO.salva(d1);
        docenteDAO.salva(d2);

        docenteDAO.elimina("m.rossi@unisa.it");

        Map<String, Docente> docenti = docenteDAO.caricaTutti();
        assertEquals(1, docenti.size());
        assertFalse(docenti.containsKey("m.rossi@unisa.it"));
        assertTrue(docenti.containsKey("l.verdi@unisa.it"));
    }

    /**
     * @brief Verifica che il metodo elimina() lanci IllegalArgumentException per email nulla, vuota o composta da soli spazi.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testEliminaEmailNonValida() throws IOException {
        init();
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.elimina(null));
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.elimina(""));
        assertThrows(IllegalArgumentException.class, () -> docenteDAO.elimina("   "));
    }

    /**
     * @brief Verifica lo svuotamento completo della tabella docenti tramite eliminaTutti().
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testEliminaTutti() throws IOException {
        init();
        docenteDAO.salva(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));
        docenteDAO.salva(new Docente("l.verdi@unisa.it", "Luca", "Verdi"));

        docenteDAO.eliminaTutti();

        Map<String, Docente> docenti = docenteDAO.caricaTutti();
        assertTrue(docenti.isEmpty());
    }
}
