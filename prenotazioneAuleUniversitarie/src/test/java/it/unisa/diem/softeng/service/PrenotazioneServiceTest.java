package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.dao.implementazione.AulaDAO;
import it.unisa.diem.softeng.dao.implementazione.DocenteDAO;
import it.unisa.diem.softeng.dao.implementazione.PrenotazioneDAO;
import it.unisa.diem.softeng.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.model.TipoAttivita;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PrenotazioneServiceTest {

    private File tempDbFile;
    private PrenotazioneService prenotazioneService;
    private Aula aula1;
    private Aula aula2;
    private Docente docente1;
    private Docente docente2;

    @BeforeEach
    public void setUp() throws IOException {
        tempDbFile = File.createTempFile("test_prenotazione_service_", ".db");
        String path = tempDbFile.getAbsolutePath();
        DatabaseManager dbManager = new DatabaseManager(path);
        dbManager.inizializzaArchiviazione();

        AulaDAO aulaDAO = new AulaDAO(dbManager);
        DocenteDAO docenteDAO = new DocenteDAO(dbManager);
        PrenotazioneDAO prenotazioneDAO = new PrenotazioneDAO(dbManager);

        aula1 = new Aula("AULA-0001", "AULA P1", "EDIFICIO F", 1, 100);
        aula2 = new Aula("AULA-0002", "AULA P2", "EDIFICIO F", 1, 80);
        aulaDAO.salva(aula1);
        aulaDAO.salva(aula2);

        docente1 = new Docente("m.rossi1@docenti.unisa.it", "MARIO", "ROSSI");
        docente2 = new Docente("l.verdi1@docenti.unisa.it", "LUCA", "VERDI");
        docenteDAO.salva(docente1);
        docenteDAO.salva(docente2);

        prenotazioneService = new PrenotazioneService(prenotazioneDAO);
    }

    @AfterEach
    public void tearDown() {
        if (tempDbFile != null && tempDbFile.exists()) {
            tempDbFile.delete();
        }
    }

    @Test
    public void testPrenotazioneSingolaConflittiEAdiacenza() throws Exception {
        LocalDate domani = LocalDate.now().plusDays(1);

        prenotazioneService.aggiungiPrenotazione(
                aula1, docente1, TipoAttivita.LEZIONE, "Ingegneria del Software",
                domani, LocalTime.of(9, 0), LocalTime.of(11, 0), false, null);
        assertEquals(1, prenotazioneService.getTuttePrenotazioni().size());

        assertThrows(ConflittoPrenotazioneException.class, () -> {
            prenotazioneService.aggiungiPrenotazione(
                    aula1, docente2, TipoAttivita.ESAME, "Analisi 1",
                    domani, LocalTime.of(10, 0), LocalTime.of(12, 0), false, null);
        });

        assertThrows(ConflittoPrenotazioneException.class, () -> {
            prenotazioneService.aggiungiPrenotazione(
                    aula2, docente1, TipoAttivita.SEMINARIO, "Seminario AI",
                    domani, LocalTime.of(10, 30), LocalTime.of(11, 30), false, null);
        });

        prenotazioneService.aggiungiPrenotazione(
                aula1, docente1, TipoAttivita.LEZIONE, "Reti di Calcolatori",
                domani, LocalTime.of(11, 0), LocalTime.of(13, 0), false, null);
        assertEquals(2, prenotazioneService.getTuttePrenotazioni().size());
    }

    @Test
    public void testValidazioneParametriEValoriLimite() {
        LocalDate domani = LocalDate.now().plusDays(1);
        LocalDate ieri = LocalDate.now().minusDays(1);

        assertThrows(ValidazioneException.class, () -> {
            prenotazioneService.aggiungiPrenotazione(
                    aula1, docente1, TipoAttivita.LEZIONE, "Corso",
                    ieri, LocalTime.of(9, 0), LocalTime.of(11, 0), false, null);
        });

        assertThrows(ValidazioneException.class, () -> {
            prenotazioneService.aggiungiPrenotazione(
                    aula1, docente1, TipoAttivita.LEZIONE, "Corso",
                    domani, LocalTime.of(11, 0), LocalTime.of(11, 0), false, null);
        });

        assertThrows(ValidazioneException.class, () -> {
            prenotazioneService.aggiungiPrenotazione(
                    aula1, docente1, TipoAttivita.LEZIONE, "Corso",
                    domani, LocalTime.of(9, 0), LocalTime.of(11, 0), true, ieri);
        });
    }

    @Test
    public void testPrenotazioneRicorrenteEEliminazioneSerie() throws Exception {
        LocalDate inizio = LocalDate.now().plusDays(2);
        LocalDate fine = inizio.plusWeeks(2);

        prenotazioneService.aggiungiPrenotazione(
                aula1, docente1, TipoAttivita.LEZIONE, "Programmazione",
                inizio, LocalTime.of(9, 0), LocalTime.of(11, 0), true, fine);

        assertEquals(3, prenotazioneService.getTuttePrenotazioni().size());

        assertThrows(ConflittoPrenotazioneException.class, () -> {
            prenotazioneService.aggiungiPrenotazione(
                    aula1, docente2, TipoAttivita.LEZIONE, "Fisica",
                    inizio.plusWeeks(1), LocalTime.of(10, 0), LocalTime.of(12, 0), true, fine);
        });

        String idRic = prenotazioneService.getTuttePrenotazioni().values().iterator().next().getIdPrenotazioneRicorrente();
        prenotazioneService.eliminaPrenotazioniRicorrenti(idRic);
        assertTrue(prenotazioneService.getTuttePrenotazioni().isEmpty());
    }

    @Test
    public void testModificaAggiornamentoECancellazioneCascata() throws Exception {
        LocalDate domani = LocalDate.now().plusDays(1);
        prenotazioneService.aggiungiPrenotazione(
                aula1, docente1, TipoAttivita.LEZIONE, "Basi di Dati",
                domani, LocalTime.of(14, 0), LocalTime.of(16, 0), false, null);

        Prenotazione p = prenotazioneService.getTuttePrenotazioni().get("PREN-0001");
        prenotazioneService.modificaPrenotazione(
                aula2, docente1, TipoAttivita.SEMINARIO, "Seminario Basi di Dati",
                domani, LocalTime.of(15, 0), LocalTime.of(17, 0), p);

        assertEquals("AULA-0002", prenotazioneService.getTuttePrenotazioni().get("PREN-0001").getAula().getId());

        assertEquals(1, prenotazioneService.cercaPrenotazioni(aula2.getNome()).size());
        assertEquals(1, prenotazioneService.cercaPrenotazioni(docente1.getCognome()).size());
        assertEquals(1, prenotazioneService.getPrenotazioniOrdinatePerDataEOra().size());

        Aula aula2Aggiornata = new Aula("AULA-0002", "AULA P2 NEW", "EDIFICIO F", 1, 95);
        prenotazioneService.aggiornaAulaNellePrenotazioni(aula2Aggiornata);
        assertEquals(95, prenotazioneService.getTuttePrenotazioni().get("PREN-0001").getAula().getCapienza());

        Docente docente1Aggiornato = new Docente("m.rossi99@docenti.unisa.it", "MARIO", "ROSSI");
        prenotazioneService.aggiornaDocenteNellePrenotazioni("m.rossi1@docenti.unisa.it", docente1Aggiornato);
        assertEquals("m.rossi99@docenti.unisa.it", prenotazioneService.getTuttePrenotazioni().get("PREN-0001").getDocente().getEmail());

        prenotazioneService.eliminaPrenotazioniPerDocente("m.rossi99@docenti.unisa.it");
        assertTrue(prenotazioneService.getTuttePrenotazioni().isEmpty());
    }
}