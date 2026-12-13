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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PrenotazioneDAOTest {

    private File tempDbFile;
    private PrenotazioneDAO prenotazioneDAO;
    private Aula aula1;
    private Aula aula2;
    private Docente docente1;

    @BeforeEach
    public void setUp() throws IOException {
        tempDbFile = File.createTempFile("test_prenotazione_dao_", ".db");
        String path = tempDbFile.getAbsolutePath();
        DatabaseManager dbManager = new DatabaseManager(path);
        dbManager.inizializzaArchiviazione();

        AulaDAO aulaDAO = new AulaDAO(dbManager);
        DocenteDAO docenteDAO = new DocenteDAO(dbManager);
        prenotazioneDAO = new PrenotazioneDAO(dbManager);

        aula1 = new Aula("AULA-0001", "AULA P1", "EDIFICIO F", 1, 100);
        aula2 = new Aula("AULA-0002", "AULA P2", "EDIFICIO F", 1, 80);
        aulaDAO.salva(aula1);
        aulaDAO.salva(aula2);

        docente1 = new Docente("m.rossi1@docenti.unisa.it", "MARIO", "ROSSI");
        docenteDAO.salva(docente1);
    }

    @AfterEach
    public void tearDown() {
        if (tempDbFile != null && tempDbFile.exists()) {
            tempDbFile.delete();
        }
    }

    @Test
    public void testCostruttoreNonValido() {
        assertThrows(IllegalArgumentException.class, () -> new PrenotazioneDAO(null));
    }

    @Test
    public void testSalvaCaricaAggiornaEElimina() {
        LocalDate data = LocalDate.of(2026, 12, 20);
        Prenotazione p1 = new Prenotazione("PREN-0001", aula1, docente1, TipoAttivita.LEZIONE,
                "ingegneria del software", data, LocalTime.of(9, 0), LocalTime.of(11, 0),
                false, null, null);

        LocalDate fineRic = LocalDate.of(2027, 1, 10);
        Prenotazione p2 = new Prenotazione("PREN-0002", aula2, docente1, TipoAttivita.SEMINARIO,
                "seminario ai", data.plusDays(1), LocalTime.of(14, 0), LocalTime.of(16, 0),
                true, "RIC-0001", fineRic);

        prenotazioneDAO.salva(p1);
        prenotazioneDAO.salva(p2);

        Map<String, Prenotazione> tutte = prenotazioneDAO.caricaTutti();
        assertEquals(2, tutte.size());
        assertEquals("INGEGNERIA DEL SOFTWARE", tutte.get("PREN-0001").getDenominazioneCorso());
        assertFalse(tutte.get("PREN-0001").isRicorrente());
        assertTrue(tutte.get("PREN-0002").isRicorrente());
        assertEquals("RIC-0001", tutte.get("PREN-0002").getIdPrenotazioneRicorrente());
        assertEquals(fineRic, tutte.get("PREN-0002").getDataTerminePrenotazioneRicorrente());

        Prenotazione p1Agg = new Prenotazione("PREN-0001", aula2, docente1, TipoAttivita.ESAME,
                "esame is", data, LocalTime.of(10, 0), LocalTime.of(13, 0),
                false, null, null);
        prenotazioneDAO.aggiorna(p1Agg);

        Prenotazione ricaricata = prenotazioneDAO.caricaTutti().get("PREN-0001");
        assertEquals("AULA-0002", ricaricata.getAula().getId());
        assertEquals(TipoAttivita.ESAME, ricaricata.getTipo());
        assertEquals("ESAME IS", ricaricata.getDenominazioneCorso());

        prenotazioneDAO.elimina("PREN-0001");
        assertEquals(1, prenotazioneDAO.caricaTutti().size());
        assertFalse(prenotazioneDAO.caricaTutti().containsKey("PREN-0001"));

        prenotazioneDAO.elimina(new ArrayList<>(prenotazioneDAO.caricaTutti().values()));
        assertTrue(prenotazioneDAO.caricaTutti().isEmpty());
    }

    @Test
    public void testParametriNonValidi() {
        assertThrows(IllegalArgumentException.class, () -> prenotazioneDAO.salva(null));
        assertThrows(IllegalArgumentException.class, () -> prenotazioneDAO.aggiorna(null));
        assertThrows(IllegalArgumentException.class, () -> prenotazioneDAO.elimina((String) null));
        assertThrows(IllegalArgumentException.class, () -> prenotazioneDAO.elimina("  "));
        assertThrows(IllegalArgumentException.class, () -> prenotazioneDAO.elimina((List<Prenotazione>) null));

        List<Prenotazione> listaConNull = new ArrayList<>();
        listaConNull.add(null);
        assertThrows(IllegalArgumentException.class, () -> prenotazioneDAO.elimina(listaConNull));
    }
}