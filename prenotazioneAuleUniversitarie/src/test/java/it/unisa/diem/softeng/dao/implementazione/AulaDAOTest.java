/**
 * @file AulaDAOTest.java
 * @brief Classe di test unitario per la classe AulaDAO.
 *
 * Verifica il corretto funzionamento delle operazioni CRUD (salvataggio,
 * aggiornamento, eliminazione e caricamento) su database SQLite e il rispetto
 * delle precondizioni sui parametri.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.model.Aula;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Suite di test JUnit 5 per la classe AulaDAO.
 */
public class AulaDAOTest {

    private File tempDbFile; /**< File temporaneo per il database SQLite di test. */
    private DatabaseManager dbManager; /**< Gestore della connessione al database di test. */
    private AulaDAO aulaDAO; /**< Istanza di AulaDAO sottoposta a test. */

    /**
     * @brief Inizializza un database SQLite temporaneo isolato prima di ogni test.
     *
     * @throws IOException Se si verifica un errore nella creazione del file temporaneo.
     */
    private void init() throws IOException {
        tempDbFile = File.createTempFile("test_aule_", ".db");
        tempDbFile.deleteOnExit();
        dbManager = new DatabaseManager(tempDbFile.getAbsolutePath());
        dbManager.inizializzaArchiviazione();
        aulaDAO = new AulaDAO(dbManager);
    }

    /**
     * @brief Verifica che il costruttore lanci IllegalArgumentException se dbManager è null.
     */
    @Test
    public void testCostruttoreNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new AulaDAO(null);
        });
    }

    /**
     * @brief Verifica il corretto salvataggio di un'aula e il successivo recupero tramite caricaTutti().
     *
     * Controlla inoltre che nome ed edificio vengano normalizzati in maiuscolo.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testSalvaECaricaTutti() throws IOException {
        init();
        Aula aula = new Aula("A01", "Aula P1", "Edificio F3", 0, 150);
        aulaDAO.salva(aula);

        Map<String, Aula> aule = aulaDAO.caricaTutti();
        assertNotNull(aule);
        assertEquals(1, aule.size());
        assertTrue(aule.containsKey("A01"));

        Aula recuperata = aule.get("A01");
        assertEquals("AULA P1", recuperata.getNome());
        assertEquals("EDIFICIO F3", recuperata.getEdificio());
        assertEquals(0, recuperata.getPiano());
        assertEquals(150, recuperata.getCapienza());
    }

    /**
     * @brief Verifica che il metodo salva() lanci IllegalArgumentException se l'aula è null.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testSalvaNull() throws IOException {
        init();
        assertThrows(IllegalArgumentException.class, () -> {
            aulaDAO.salva(null);
        });
    }

    /**
     * @brief Verifica l'aggiornamento dei dati di un'aula già presente nel database.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testAggiorna() throws IOException {
        init();
        Aula aula = new Aula("A01", "Aula P1", "Edificio F3", 0, 150);
        aulaDAO.salva(aula);

        Aula aulaAggiornata = new Aula("A01", "Aula Magna", "Edificio E", 1, 300);
        aulaDAO.aggiorna(aulaAggiornata);

        Map<String, Aula> aule = aulaDAO.caricaTutti();
        Aula recuperata = aule.get("A01");
        assertNotNull(recuperata);
        assertEquals("AULA MAGNA", recuperata.getNome());
        assertEquals("EDIFICIO E", recuperata.getEdificio());
        assertEquals(1, recuperata.getPiano());
        assertEquals(300, recuperata.getCapienza());
    }

    /**
     * @brief Verifica che il metodo aggiorna() lanci IllegalArgumentException se l'aula è null.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testAggiornaNull() throws IOException {
        init();
        assertThrows(IllegalArgumentException.class, () -> {
            aulaDAO.aggiorna(null);
        });
    }

    /**
     * @brief Verifica l'eliminazione di una singola aula tramite il suo identificativo.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testElimina() throws IOException {
        init();
        Aula aula1 = new Aula("A01", "Aula P1", "Edificio F3", 0, 150);
        Aula aula2 = new Aula("A02", "Aula P2", "Edificio F3", 1, 100);
        aulaDAO.salva(aula1);
        aulaDAO.salva(aula2);

        aulaDAO.elimina("A01");

        Map<String, Aula> aule = aulaDAO.caricaTutti();
        assertEquals(1, aule.size());
        assertFalse(aule.containsKey("A01"));
        assertTrue(aule.containsKey("A02"));
    }

    /**
     * @brief Verifica che il metodo elimina() lanci IllegalArgumentException per ID nullo, vuoto o composto da soli spazi.
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testEliminaIdNonValido() throws IOException {
        init();
        assertThrows(IllegalArgumentException.class, () -> aulaDAO.elimina(null));
        assertThrows(IllegalArgumentException.class, () -> aulaDAO.elimina(""));
        assertThrows(IllegalArgumentException.class, () -> aulaDAO.elimina("   "));
    }

    /**
     * @brief Verifica lo svuotamento completo della tabella aule tramite eliminaTutti().
     *
     * @throws IOException Se si verifica un errore nella creazione del database di test.
     */
    @Test
    public void testEliminaTutti() throws IOException {
        init();
        aulaDAO.salva(new Aula("A01", "Aula P1", "Edificio F3", 0, 150));
        aulaDAO.salva(new Aula("A02", "Aula P2", "Edificio F3", 1, 100));

        aulaDAO.eliminaTutti();

        Map<String, Aula> aule = aulaDAO.caricaTutti();
        assertTrue(aule.isEmpty());
    }
}