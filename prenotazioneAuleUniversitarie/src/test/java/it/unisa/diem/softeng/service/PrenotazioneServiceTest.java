package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.dao.implementazione.AulaDAO;
import it.unisa.diem.softeng.dao.implementazione.DocenteDAO;
import it.unisa.diem.softeng.dao.implementazione.PrenotazioneDAO;
import it.unisa.diem.softeng.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.model.TipoAttivita;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

public class PrenotazioneServiceTest {

    @TempDir
    File tempDir;

    private PrenotazioneService prenotazioneService;
    private Aula aula1;
    private Aula aula2;
    private Docente docente1;
    private Docente docente2;

    @BeforeEach
    public void setUp() throws IOException, DatabaseNonTrovatoException {
        File tempDbFile = new File(tempDir, "test_prenotazione_service.db");
        DatabaseManager dbManager = new DatabaseManager(tempDbFile.getAbsolutePath());
        dbManager.inizializzaArchiviazione();

        AulaDAO aulaDAO = new AulaDAO(dbManager);
        DocenteDAO docenteDAO = new DocenteDAO(dbManager);
        PrenotazioneDAO prenotazioneDAO = new PrenotazioneDAO(dbManager);

        aula1 = new Aula("AULA-000001", "AULA P1", "EDIFICIO F", 1, 100);
        aula2 = new Aula("AULA-000002", "AULA P2", "EDIFICIO F", 1, 80);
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
        prenotazioneService = null;
    }

    @Test
    @DisplayName("Prenotazione singola: inserimento valido, conflitti aula/docente e slot adiacenti")
    public void testPrenotazioneSingolaConflittiEAdiacenza() throws Exception {
        LocalDate domani = LocalDate.now().plusDays(1);

        prenotazioneService.aggiungiPrenotazione(
                aula1, docente1, TipoAttivita.LEZIONE, "Ingegneria del Software",
                domani, LocalTime.of(9, 0), LocalTime.of(11, 0), false, null);

        Prenotazione inserita = prenotazioneService.getTuttePrenotazioni().get("PREN-000001");
        assertAll("Verifica inserimento e normalizzazione maiuscolo",
            () -> assertEquals(1, prenotazioneService.getTuttePrenotazioni().size()),
            () -> assertNotNull(inserita),
            () -> assertEquals("INGEGNERIA DEL SOFTWARE", inserita.getDenominazioneCorso())
        );

        assertAll("Verifica rilevamento conflitti su stessa aula e stesso docente",
            () -> assertThrows(ConflittoPrenotazioneException.class, () ->
                prenotazioneService.aggiungiPrenotazione(
                        aula1, docente2, TipoAttivita.ESAME, "Analisi 1",
                        domani, LocalTime.of(10, 0), LocalTime.of(12, 0), false, null)),
            () -> assertThrows(ConflittoPrenotazioneException.class, () ->
                prenotazioneService.aggiungiPrenotazione(
                        aula2, docente1, TipoAttivita.SEMINARIO, "Seminario AI",
                        domani, LocalTime.of(10, 30), LocalTime.of(11, 30), false, null))
        );

        prenotazioneService.aggiungiPrenotazione(
                aula1, docente1, TipoAttivita.LEZIONE, "Reti di Calcolatori",
                domani, LocalTime.of(11, 0), LocalTime.of(13, 0), false, null);

        assertEquals(2, prenotazioneService.getTuttePrenotazioni().size());
    }

    @Test
    @DisplayName("Validazione parametri: campi null, date/orari passati, fasce errate e ricorrenze invalide")
    public void testValidazioneParametriEValoriLimite() {
        LocalDate oggi = LocalDate.now();
        LocalDate domani = oggi.plusDays(1);
        LocalDate ieri = oggi.minusDays(1);
        LocalTime unMinutoFa = LocalTime.now().minusMinutes(1);

        assertAll("Verifica eccezioni ValidazioneException su parametri non validi",
            () -> assertThrows(ValidazioneException.class, () ->
                prenotazioneService.aggiungiPrenotazione(
                        null, docente1, TipoAttivita.LEZIONE, "Corso",
                        domani, LocalTime.of(9, 0), LocalTime.of(11, 0), false, null)),
            () -> assertThrows(ValidazioneException.class, () ->
                prenotazioneService.aggiungiPrenotazione(
                        aula1, null, TipoAttivita.LEZIONE, "Corso",
                        domani, LocalTime.of(9, 0), LocalTime.of(11, 0), false, null)),
            () -> assertThrows(ValidazioneException.class, () ->
                prenotazioneService.aggiungiPrenotazione(
                        aula1, docente1, null, "Corso",
                        domani, LocalTime.of(9, 0), LocalTime.of(11, 0), false, null)),
            () -> assertThrows(ValidazioneException.class, () ->
                prenotazioneService.aggiungiPrenotazione(
                        aula1, docente1, TipoAttivita.LEZIONE, "   ",
                        domani, LocalTime.of(9, 0), LocalTime.of(11, 0), false, null)),
            () -> assertThrows(ValidazioneException.class, () ->
                prenotazioneService.aggiungiPrenotazione(
                        aula1, docente1, TipoAttivita.LEZIONE, "Corso",
                        ieri, LocalTime.of(9, 0), LocalTime.of(11, 0), false, null)),
            () -> {
                if (LocalTime.now().isAfter(LocalTime.of(0, 5))) {
                    assertThrows(ValidazioneException.class, () ->
                        prenotazioneService.aggiungiPrenotazione(
                                aula1, docente1, TipoAttivita.LEZIONE, "Corso",
                                oggi, unMinutoFa, unMinutoFa.plusHours(1), false, null));
                }
            },
            () -> assertThrows(ValidazioneException.class, () ->
                prenotazioneService.aggiungiPrenotazione(
                        aula1, docente1, TipoAttivita.LEZIONE, "Corso",
                        domani, LocalTime.of(11, 0), LocalTime.of(11, 0), false, null)),
            () -> assertThrows(ValidazioneException.class, () ->
                prenotazioneService.aggiungiPrenotazione(
                        aula1, docente1, TipoAttivita.LEZIONE, "Corso",
                        domani, LocalTime.of(12, 0), LocalTime.of(10, 0), false, null)),
            () -> assertThrows(ValidazioneException.class, () ->
                prenotazioneService.aggiungiPrenotazione(
                        aula1, docente1, TipoAttivita.LEZIONE, "Corso",
                        domani, LocalTime.of(9, 0), LocalTime.of(11, 0), true, ieri)),
            () -> assertThrows(ValidazioneException.class, () ->
                prenotazioneService.aggiungiPrenotazione(
                        aula1, docente1, TipoAttivita.LEZIONE, "Corso",
                        domani, LocalTime.of(9, 0), LocalTime.of(11, 0), true, null))
        );
    }

    @Test
    @DisplayName("Prenotazione ricorrente: creazione serie, atomicità su conflitto ed eliminazione serie")
    public void testPrenotazioneRicorrenteEEliminazioneSerie() throws Exception {
        LocalDate inizio = LocalDate.now().plusDays(2);
        LocalDate fine = inizio.plusWeeks(2);

        prenotazioneService.aggiungiPrenotazione(
                aula1, docente1, TipoAttivita.LEZIONE, "Programmazione",
                inizio, LocalTime.of(9, 0), LocalTime.of(11, 0), true, fine);

        assertEquals(3, prenotazioneService.getTuttePrenotazioni().size());

        assertThrows(ConflittoPrenotazioneException.class, () ->
            prenotazioneService.aggiungiPrenotazione(
                    aula1, docente2, TipoAttivita.LEZIONE, "Fisica",
                    inizio.plusWeeks(1), LocalTime.of(10, 0), LocalTime.of(12, 0), true, fine));

        assertEquals(3, prenotazioneService.getTuttePrenotazioni().size());

        String idRic = prenotazioneService.getTuttePrenotazioni().values().iterator().next().getIdPrenotazioneRicorrente();
        assertNotNull(idRic);
        assertTrue(idRic.startsWith("RIC-"));

        assertAll("Verifica eccezioni su eliminazione serie ricorrente non valida",
            () -> assertThrows(ValidazioneException.class, () -> prenotazioneService.eliminaPrenotazioniRicorrenti(null)),
            () -> assertThrows(ValidazioneException.class, () -> prenotazioneService.eliminaPrenotazioniRicorrenti("   ")),
            () -> assertThrows(ValidazioneException.class, () -> prenotazioneService.eliminaPrenotazioniRicorrenti("RIC-999999"))
        );

        prenotazioneService.eliminaPrenotazioniRicorrenti(idRic);
        assertTrue(prenotazioneService.getTuttePrenotazioni().isEmpty());
    }

    @Test
    @DisplayName("Modifica prenotazione: self-overlap consentito, conflitto con altre bloccato e validazioni")
    public void testModificaPrenotazioneEValidazioni() throws Exception {
        LocalDate domani = LocalDate.now().plusDays(1);
        prenotazioneService.aggiungiPrenotazione(
                aula1, docente1, TipoAttivita.LEZIONE, "Basi di Dati",
                domani, LocalTime.of(14, 0), LocalTime.of(16, 0), false, null);
        
        prenotazioneService.aggiungiPrenotazione(
            aula2, docente2, TipoAttivita.LEZIONE, "Algoritmi",
            domani, LocalTime.of(15, 0), LocalTime.of(17, 0), false, null);
        
        Prenotazione p1 = prenotazioneService.getTuttePrenotazioni().get("PREN-000001");
        
        Prenotazione inesistente = new Prenotazione(
            "PREN-999999", aula1, docente1, TipoAttivita.LEZIONE, "FAKE",
            domani, LocalTime.of(9, 0), LocalTime.of(10, 0), false, null, null);
        
        assertThrows(ConflittoPrenotazioneException.class, () ->
            prenotazioneService.modificaPrenotazione(
                aula2, docente1, TipoAttivita.SEMINARIO, "Seminario",
                domani, LocalTime.of(15, 0), LocalTime.of(17, 0), p1));
        
        prenotazioneService.modificaPrenotazione(
            aula1, docente1, TipoAttivita.SEMINARIO, "Seminario Basi di Dati",
            domani, LocalTime.of(15, 0), LocalTime.of(17, 0), p1);
        
        assertAll("Verifica modifica e controlli input non validi",
            () -> assertEquals(TipoAttivita.SEMINARIO, prenotazioneService.getTuttePrenotazioni().get("PREN-000001").getTipo()),
            () -> assertEquals("SEMINARIO BASI DI DATI", prenotazioneService.getTuttePrenotazioni().get("PREN-000001").getDenominazioneCorso()),
            () -> assertThrows(ValidazioneException.class, () ->
                prenotazioneService.modificaPrenotazione(
                    aula1, docente1, TipoAttivita.LEZIONE, "Test",
                    domani, LocalTime.of(9, 0), LocalTime.of(10, 0), null)),
            () -> assertThrows(ValidazioneException.class, () ->
                prenotazioneService.modificaPrenotazione(
                    aula1, docente1, TipoAttivita.LEZIONE, "Test",
                    domani, LocalTime.of(9, 0), LocalTime.of(10, 0), inesistente))
        );
    }
    
    @Test
    @DisplayName("Propagazione aggiornamenti aula/docente, ricerca, ordinamento e cancellazione a cascata")
    public void testAggiornamentoECancellazioneCascata() throws Exception {
        LocalDate domani = LocalDate.now().plusDays(1);
        LocalDate dopodomani = LocalDate.now().plusDays(2);

        prenotazioneService.aggiungiPrenotazione(
                aula1, docente1, TipoAttivita.LEZIONE, "Corso Pomeriggio",
                domani, LocalTime.of(14, 0), LocalTime.of(16, 0), false, null);
        prenotazioneService.aggiungiPrenotazione(
                aula1, docente1, TipoAttivita.LEZIONE, "Corso Mattina",
                domani, LocalTime.of(9, 0), LocalTime.of(11, 0), false, null);
        prenotazioneService.aggiungiPrenotazione(
                aula1, docente1, TipoAttivita.LEZIONE, "Corso Giorno Dopo",
                dopodomani, LocalTime.of(9, 0), LocalTime.of(11, 0), false, null);

        List<Prenotazione> tutteConFiltroVuoto = prenotazioneService.cercaPrenotazioni("   ");
        List<Prenotazione> ordinate = prenotazioneService.getPrenotazioniOrdinatePerDataEOra();

        assertAll("Verifica ricerca, ordinamento cronologico e validazioni aggiornamento",
                () -> assertEquals(3, prenotazioneService.cercaPrenotazioni(aula1.getNome()).size()),
                () -> assertEquals(3, prenotazioneService.cercaPrenotazioni(docente1.getCognome()).size()),
                () -> assertEquals(3, prenotazioneService.cercaPrenotazioni("lezione").size()),
                () -> assertEquals(3, tutteConFiltroVuoto.size()),
                () -> assertEquals(3, ordinate.size()),
                () -> assertEquals("CORSO MATTINA", ordinate.get(0).getDenominazioneCorso()),
                () -> assertEquals("CORSO POMERIGGIO", ordinate.get(1).getDenominazioneCorso()),
                () -> assertEquals("CORSO GIORNO DOPO", ordinate.get(2).getDenominazioneCorso()),
                () -> assertThrows(ValidazioneException.class, () -> prenotazioneService.aggiornaAulaNellePrenotazioni(null)),
                () -> assertThrows(ValidazioneException.class, () -> prenotazioneService.aggiornaDocenteNellePrenotazioni(null, docente1)),
                () -> assertThrows(ValidazioneException.class, () -> prenotazioneService.aggiornaDocenteNellePrenotazioni("   ", docente1)),
                () -> assertThrows(ValidazioneException.class, () -> prenotazioneService.aggiornaDocenteNellePrenotazioni("m.rossi1@docenti.unisa.it", null))
        );

        Aula aula1Aggiornata = new Aula("AULA-000001", "AULA P1 NEW", "EDIFICIO F", 1, 120);
        prenotazioneService.aggiornaAulaNellePrenotazioni(aula1Aggiornata);
        assertEquals(120, prenotazioneService.getTuttePrenotazioni().get("PREN-000001").getAula().getCapienza());

        Docente docente1Aggiornato = new Docente("m.rossi99@docenti.unisa.it", "MARIO", "ROSSI");
        prenotazioneService.aggiornaDocenteNellePrenotazioni("m.rossi1@docenti.unisa.it", docente1Aggiornato);
        assertEquals("m.rossi99@docenti.unisa.it", prenotazioneService.getTuttePrenotazioni().get("PREN-000001").getDocente().getEmail());

        assertAll("Verifica eccezioni su eliminazione per docente non valida",
                () -> assertThrows(ValidazioneException.class, () -> prenotazioneService.eliminaPrenotazioniPerDocente(null)),
                () -> assertThrows(ValidazioneException.class, () -> prenotazioneService.eliminaPrenotazioniPerDocente("   "))
        );

        prenotazioneService.eliminaPrenotazioniPerDocente("m.rossi99@docenti.unisa.it");
        assertTrue(prenotazioneService.getTuttePrenotazioni().isEmpty());
    }

    @Test
    @DisplayName("Eliminazione singola, validazioni lista ed eliminazione a cascata per aula")
    public void testEliminazioneSingolaEPerAula() throws Exception {
        LocalDate domani = LocalDate.now().plusDays(1);

        prenotazioneService.aggiungiPrenotazione(
                aula1, docente1, TipoAttivita.LEZIONE, "Corso 1",
                domani, LocalTime.of(9, 0), LocalTime.of(11, 0), false, null);
        prenotazioneService.aggiungiPrenotazione(
                aula2, docente2, TipoAttivita.ESAME, "Esame 1",
                domani, LocalTime.of(9, 0), LocalTime.of(11, 0), false, null);

        Prenotazione p1 = prenotazioneService.getTuttePrenotazioni().get("PREN-000001");
        Prenotazione inesistente = new Prenotazione(
                "PREN-999999", aula1, docente1, TipoAttivita.LEZIONE, "FAKE",
                domani, LocalTime.of(9, 0), LocalTime.of(10, 0), false, null, null);

        assertAll("Verifica eccezioni su eliminaPrenotazioni ed eliminaPrenotazioniPerAula",
            () -> assertThrows(ValidazioneException.class, () -> prenotazioneService.eliminaPrenotazioni(null)),
            () -> assertThrows(ValidazioneException.class, () -> prenotazioneService.eliminaPrenotazioni(Collections.emptyList())),
            () -> assertThrows(ValidazioneException.class, () -> prenotazioneService.eliminaPrenotazioni(Collections.singletonList(null))),
            () -> assertThrows(ValidazioneException.class, () -> prenotazioneService.eliminaPrenotazioni(Collections.singletonList(inesistente))),
            () -> assertThrows(ValidazioneException.class, () -> prenotazioneService.eliminaPrenotazioniPerAula(null)),
            () -> assertThrows(ValidazioneException.class, () -> prenotazioneService.eliminaPrenotazioniPerAula("   "))
        );

        prenotazioneService.eliminaPrenotazioni(Collections.singletonList(p1));
        assertEquals(1, prenotazioneService.getTuttePrenotazioni().size());

        prenotazioneService.eliminaPrenotazioniPerAula("AULA-000002");
        assertTrue(prenotazioneService.getTuttePrenotazioni().isEmpty());
    }
}