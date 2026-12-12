package it.unisa.diem.softeng.model;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PrenotazioneTest {

    @Test
    public void testCostruttoreEGetterSingola() {
        Aula aula = new Aula("AULA-0001", "AULA P1", "EDIFICIO F", 1, 100);
        Docente docente = new Docente("m.rossi1@docenti.unisa.it", "MARIO", "ROSSI");
        LocalDate data = LocalDate.of(2026, 12, 20);
        LocalTime inizio = LocalTime.of(9, 0);
        LocalTime fine = LocalTime.of(11, 0);

        Prenotazione p = new Prenotazione("PREN-0001", aula, docente, TipoAttivita.LEZIONE,
                "INGEGNERIA DEL SOFTWARE", data, inizio, fine, false, null, null);

        assertEquals("PREN-0001", p.getId());
        assertEquals(aula, p.getAula());
        assertEquals(docente, p.getDocente());
        assertEquals(TipoAttivita.LEZIONE, p.getTipo());
        assertEquals("INGEGNERIA DEL SOFTWARE", p.getDenominazioneCorso());
        assertEquals(data, p.getData());
        assertEquals(inizio, p.getOraInizio());
        assertEquals(fine, p.getOraFine());
        assertFalse(p.isRicorrente());
        assertNull(p.getIdPrenotazioneRicorrente());
        assertNull(p.getDataTerminePrenotazioneRicorrente());
    }

    @Test
    public void testSetterERicorrenza() {
        Aula aula1 = new Aula("AULA-0001", "AULA P1", "EDIFICIO F", 1, 100);
        Aula aula2 = new Aula("AULA-0002", "AULA P2", "EDIFICIO F", 1, 80);
        Docente d1 = new Docente("m.rossi1@docenti.unisa.it", "MARIO", "ROSSI");
        Docente d2 = new Docente("l.verdi1@docenti.unisa.it", "LUCA", "VERDI");

        Prenotazione p = new Prenotazione("PREN-0001", aula1, d1, TipoAttivita.LEZIONE,
                "CORSO 1", LocalDate.of(2026, 12, 20), LocalTime.of(9, 0), LocalTime.of(11, 0),
                false, null, null);

        LocalDate nuovaData = LocalDate.of(2026, 12, 21);
        LocalDate fineRic = LocalDate.of(2027, 1, 21);

        p.setAula(aula2);
        p.setDocente(d2);
        p.setTipo(TipoAttivita.ESAME);
        p.setDenominazioneCorso("ESAME FINALE");
        p.setData(nuovaData);
        p.setOraInizio(LocalTime.of(14, 0));
        p.setOraFine(LocalTime.of(16, 30));
        p.setRicorrente(true);
        p.setIdPrenotazioneRicorrente("RIC-0001");
        p.setDataTerminePrenotazioneRicorrente(fineRic);

        assertEquals(aula2, p.getAula());
        assertEquals(d2, p.getDocente());
        assertEquals(TipoAttivita.ESAME, p.getTipo());
        assertEquals("ESAME FINALE", p.getDenominazioneCorso());
        assertEquals(nuovaData, p.getData());
        assertEquals(LocalTime.of(14, 0), p.getOraInizio());
        assertEquals(LocalTime.of(16, 30), p.getOraFine());
        assertTrue(p.isRicorrente());
        assertEquals("RIC-0001", p.getIdPrenotazioneRicorrente());
        assertEquals(fineRic, p.getDataTerminePrenotazioneRicorrente());
    }

    @Test
    public void testEqualsHashCodeEToString() {
        Aula aula = new Aula("AULA-0001", "AULA P1", "EDIFICIO F", 1, 100);
        Docente docente = new Docente("m.rossi1@docenti.unisa.it", "MARIO", "ROSSI");
        LocalDate data = LocalDate.of(2026, 12, 20);

        Prenotazione p1 = new Prenotazione("PREN-0001", aula, docente, TipoAttivita.SEMINARIO,
                "SEMINARIO AI", data, LocalTime.of(10, 0), LocalTime.of(12, 0), false, null, null);
        Prenotazione p2 = new Prenotazione("PREN-0001", aula, docente, TipoAttivita.LEZIONE,
                "ALTRO CORSO", data, LocalTime.of(15, 0), LocalTime.of(17, 0), false, null, null);
        Prenotazione p3 = new Prenotazione("PREN-0002", aula, docente, TipoAttivita.SEMINARIO,
                "SEMINARIO AI", data, LocalTime.of(10, 0), LocalTime.of(12, 0), false, null, null);

        assertEquals(p1, p1);
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
        assertNotEquals(p1, p3);
        assertNotEquals(p1, null);
        assertNotEquals(p1, "stringa");
        assertTrue(p1.toString().contains("PREN-0001"));
    }
}