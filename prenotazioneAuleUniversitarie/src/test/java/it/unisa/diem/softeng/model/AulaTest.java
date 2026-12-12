package it.unisa.diem.softeng.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AulaTest {

    @Test
    public void testCostruttoreEGetter() {
        Aula aula = new Aula("AULA-0001", "AULA P1", "EDIFICIO F", 1, 120);

        assertEquals("AULA-0001", aula.getId());
        assertEquals("AULA P1", aula.getNome());
        assertEquals("EDIFICIO F", aula.getEdificio());
        assertEquals(1, aula.getPiano());
        assertEquals(120, aula.getCapienza());
    }

    @Test
    public void testSetter() {
        Aula aula = new Aula("AULA-0001", "AULA P1", "EDIFICIO F", 1, 120);

        aula.setIdAula("AULA-0002");
        aula.setNome("AULA MAGNA");
        aula.setEdificio("EDIFICIO E");
        aula.setPiano(0);
        aula.setCapienza(250);

        assertEquals("AULA-0002", aula.getId());
        assertEquals("AULA MAGNA", aula.getNome());
        assertEquals("EDIFICIO E", aula.getEdificio());
        assertEquals(0, aula.getPiano());
        assertEquals(250, aula.getCapienza());
    }

    @Test
    public void testEqualsHashCodeEToString() {
        Aula a1 = new Aula("AULA-0001", "AULA P1", "EDIFICIO F", 1, 100);
        Aula a2 = new Aula("AULA-0001", "ALTRO NOME", "ALTRO EDIFICIO", 2, 50);
        Aula a3 = new Aula("AULA-0002", "AULA P1", "EDIFICIO F", 1, 100);

        assertEquals(a1, a1);
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());
        assertNotEquals(a1, a3);
        assertNotEquals(a1, null);
        assertNotEquals(a1, "stringa");

        String str = a1.toString();
        assertTrue(str.contains("AULA P1"));
        assertTrue(str.contains("EDIFICIO F"));
        assertTrue(str.contains("1"));
        assertTrue(str.contains("100"));
    }
}