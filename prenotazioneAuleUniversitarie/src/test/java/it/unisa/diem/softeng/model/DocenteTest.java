package it.unisa.diem.softeng.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DocenteTest {

    @Test
    public void testCostruttoreEGetter() {
        Docente docente = new Docente("m.rossi1@docenti.unisa.it", "MARIO", "ROSSI");

        assertEquals("m.rossi1@docenti.unisa.it", docente.getEmail());
        assertEquals("MARIO", docente.getNome());
        assertEquals("ROSSI", docente.getCognome());
    }

    @Test
    public void testSetter() {
        Docente docente = new Docente("m.rossi1@docenti.unisa.it", "MARIO", "ROSSI");

        docente.setEmail("l.verdi1@docenti.unisa.it");
        docente.setNome("LUCA");
        docente.setCognome("VERDI");

        assertEquals("l.verdi1@docenti.unisa.it", docente.getEmail());
        assertEquals("LUCA", docente.getNome());
        assertEquals("VERDI", docente.getCognome());
    }

    @Test
    public void testEqualsHashCodeEToString() {
        Docente d1 = new Docente("m.rossi1@docenti.unisa.it", "MARIO", "ROSSI");
        Docente d2 = new Docente("m.rossi1@docenti.unisa.it", "MARCO", "BIANCHI");
        Docente d3 = new Docente("m.rossi2@docenti.unisa.it", "MARIO", "ROSSI");

        assertEquals(d1, d1);
        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1, d3);
        assertNotEquals(d1, null);
        assertNotEquals(d1, "stringa");

        String str = d1.toString();
        assertTrue(str.contains("MARIO"));
        assertTrue(str.contains("ROSSI"));
        assertTrue(str.contains("m.rossi1@docenti.unisa.it"));
    }
}