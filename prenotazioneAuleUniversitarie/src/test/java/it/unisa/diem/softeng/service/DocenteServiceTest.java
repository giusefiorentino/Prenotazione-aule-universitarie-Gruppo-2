package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.dao.implementazione.DocenteDAO;
import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Docente;
import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

public class DocenteServiceTest {

    @TempDir
    File tempDir;

    private DocenteService docenteService;

    @BeforeEach
    public void setUp() throws IOException, DatabaseNonTrovatoException {
        File tempDbFile = new File(tempDir, "test_docente_service.db");
        DatabaseManager dbManager = new DatabaseManager(tempDbFile.getAbsolutePath());
        dbManager.inizializzaArchiviazione();
        DocenteDAO docenteDAO = new DocenteDAO(dbManager);
        docenteService = new DocenteService(docenteDAO);
    }

    @AfterEach
    public void tearDown() {
        docenteService = null;
    }

    @Test
    @DisplayName("Inserimento docenti validi, normalizzazione caratteri e gestione omonimia")
    public void testAggiungiDocenteEOmonimia() throws Exception {
        docenteService.aggiungiDocente("Mario", "Rossi");
        docenteService.aggiungiDocente("Marco", "Rossi");
        docenteService.aggiungiDocente("Andrea Francesco", "D'Angelo");

        Map<String, Docente> docenti = docenteService.getTuttiDocenti();

        assertAll("Verifica inserimento, formattazione e generazione email",
            () -> assertEquals(3, docenti.size()),
            () -> assertTrue(docenti.containsKey("m.rossi1@docenti.unisa.it")),
            () -> assertTrue(docenti.containsKey("m.rossi2@docenti.unisa.it")),
            () -> assertTrue(docenti.containsKey("a.dangelo1@docenti.unisa.it")),
            () -> assertEquals("ANDREA FRANCESCO", docenti.get("a.dangelo1@docenti.unisa.it").getNome()),
            () -> assertEquals("D'ANGELO", docenti.get("a.dangelo1@docenti.unisa.it").getCognome())
        );
    }

    @Test
    @DisplayName("Validazione in inserimento con nomi/cognomi null, vuoti o con caratteri non ammessi")
    public void testAggiungiDocenteNonValido() {
        assertAll("Verifica eccezioni ValidazioneException in inserimento",
            () -> assertThrows(ValidazioneException.class, () -> docenteService.aggiungiDocente("", "Rossi")),
            () -> assertThrows(ValidazioneException.class, () -> docenteService.aggiungiDocente("   ", "Rossi")),
            () -> assertThrows(ValidazioneException.class, () -> docenteService.aggiungiDocente("Mario", null)),
            () -> assertThrows(ValidazioneException.class, () -> docenteService.aggiungiDocente("Mario123", "Rossi")),
            () -> assertThrows(ValidazioneException.class, () -> docenteService.aggiungiDocente("Mario", "Rossi-Verdi"))
        );
    }

    @Test
    @DisplayName("Modifica docente esistente con aggiornamento email ed eliminazione")
    public void testModificaEEliminaDocente() throws Exception {
        docenteService.aggiungiDocente("Luigi", "Bianchi");
        Docente originale = docenteService.getTuttiDocenti().get("l.bianchi1@docenti.unisa.it");
        assertNotNull(originale);

        Docente aggiornato = docenteService.modificaDocente("Luca", "Verdi", originale);

        assertAll("Verifica aggiornamento email e rimozione vecchia chiave dalla mappa",
            () -> assertEquals("l.verdi1@docenti.unisa.it", aggiornato.getEmail()),
            () -> assertEquals("LUCA", aggiornato.getNome()),
            () -> assertEquals("VERDI", aggiornato.getCognome()),
            () -> assertFalse(docenteService.getTuttiDocenti().containsKey("l.bianchi1@docenti.unisa.it")),
            () -> assertTrue(docenteService.getTuttiDocenti().containsKey("l.verdi1@docenti.unisa.it"))
        );

        docenteService.eliminaDocenti(Collections.singletonList(aggiornato));
        assertTrue(docenteService.getTuttiDocenti().isEmpty());
    }

    @Test
    @DisplayName("Casi limite su modifica ed eliminazione (docente inesistente, null, lista vuota)")
    public void testModificaEEliminaCasiLimite() throws Exception {
        docenteService.aggiungiDocente("Luigi", "Bianchi");
        Docente originale = docenteService.getTuttiDocenti().get("l.bianchi1@docenti.unisa.it");
        Docente nonPresente = new Docente("x.inesistente1@docenti.unisa.it", "XAVIER", "INESISTENTE");

        assertAll("Verifica controlli di validazione su modifica ed eliminazione",
            () -> assertThrows(ValidazioneException.class, () -> docenteService.modificaDocente("Luca", "Verdi", null)),
            () -> assertThrows(ValidazioneException.class, () -> docenteService.modificaDocente("Luca", "Verdi", nonPresente)),
            () -> assertThrows(ValidazioneException.class, () -> docenteService.modificaDocente("Luca1", "Verdi", originale)),
            () -> assertThrows(ValidazioneException.class, () -> docenteService.eliminaDocenti(null)),
            () -> assertThrows(ValidazioneException.class, () -> docenteService.eliminaDocenti(Collections.emptyList()))
        );
    }

    @Test
    @DisplayName("Ordinamento per cognome e ricerca testuale")
    public void testCercaEOrdinamentoDocenti() throws Exception {
        docenteService.aggiungiDocente("Anna", "Russo");
        docenteService.aggiungiDocente("Bruno", "Esposito");
        docenteService.aggiungiDocente("Carlo", "Esposito");

        List<Docente> ordinati = docenteService.getDocentiOrdinatiPerCognome();
        List<Docente> filtrati = docenteService.cercaDocenti("esposito");
        List<Docente> tuttiConFiltroVuoto = docenteService.cercaDocenti("");

        assertAll("Verifica ordinamento alfabetico e filtri di ricerca",
            () -> assertEquals(3, ordinati.size()),
            () -> assertEquals("BRUNO", ordinati.get(0).getNome()),
            () -> assertEquals("CARLO", ordinati.get(1).getNome()),
            () -> assertEquals("ANNA", ordinati.get(2).getNome()),
            () -> assertEquals(2, filtrati.size()),
            () -> assertEquals(3, tuttiConFiltroVuoto.size())
        );
    }
}
