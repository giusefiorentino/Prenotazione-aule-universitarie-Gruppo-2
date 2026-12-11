/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.model;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author adri
 */
public class PrenotazioneTest {
    
    public PrenotazioneTest() {
    }
    
    @BeforeAll
    public static void setUpClass() {
    }
    
    @AfterAll
    public static void tearDownClass() {
    }
    
    @BeforeEach
    public void setUp() {
    }
    
    @AfterEach
    public void tearDown() {
    }

    /**
     * Test of getId method, of class Prenotazione.
     */
    @Test
    public void testGetId() {
        System.out.println("getId");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.getId();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getAula method, of class Prenotazione.
     */
    @Test
    public void testGetAula() {
        System.out.println("getAula");
        Prenotazione instance = null;
        Aula expResult = null;
        Aula result = instance.getAula();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDocente method, of class Prenotazione.
     */
    @Test
    public void testGetDocente() {
        System.out.println("getDocente");
        Prenotazione instance = null;
        Docente expResult = null;
        Docente result = instance.getDocente();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTipo method, of class Prenotazione.
     */
    @Test
    public void testGetTipo() {
        System.out.println("getTipo");
        Prenotazione instance = null;
        TipoAttivita expResult = null;
        TipoAttivita result = instance.getTipo();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDenominazioneCorso method, of class Prenotazione.
     */
    @Test
    public void testGetDenominazioneCorso() {
        System.out.println("getDenominazioneCorso");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.getDenominazioneCorso();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getData method, of class Prenotazione.
     */
    @Test
    public void testGetData() {
        System.out.println("getData");
        Prenotazione instance = null;
        LocalDate expResult = null;
        LocalDate result = instance.getData();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOraInizio method, of class Prenotazione.
     */
    @Test
    public void testGetOraInizio() {
        System.out.println("getOraInizio");
        Prenotazione instance = null;
        LocalTime expResult = null;
        LocalTime result = instance.getOraInizio();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOraFine method, of class Prenotazione.
     */
    @Test
    public void testGetOraFine() {
        System.out.println("getOraFine");
        Prenotazione instance = null;
        LocalTime expResult = null;
        LocalTime result = instance.getOraFine();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isRicorrente method, of class Prenotazione.
     */
    @Test
    public void testIsRicorrente() {
        System.out.println("isRicorrente");
        Prenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.isRicorrente();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getIdPrenotazioneRicorrente method, of class Prenotazione.
     */
    @Test
    public void testGetIdPrenotazioneRicorrente() {
        System.out.println("getIdPrenotazioneRicorrente");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.getIdPrenotazioneRicorrente();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDataTerminePrenotazioneRicorrente method, of class Prenotazione.
     */
    @Test
    public void testGetDataTerminePrenotazioneRicorrente() {
        System.out.println("getDataTerminePrenotazioneRicorrente");
        Prenotazione instance = null;
        LocalDate expResult = null;
        LocalDate result = instance.getDataTerminePrenotazioneRicorrente();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setAula method, of class Prenotazione.
     */
    @Test
    public void testSetAula() {
        System.out.println("setAula");
        Aula aula = null;
        Prenotazione instance = null;
        instance.setAula(aula);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setDocente method, of class Prenotazione.
     */
    @Test
    public void testSetDocente() {
        System.out.println("setDocente");
        Docente docente = null;
        Prenotazione instance = null;
        instance.setDocente(docente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setTipo method, of class Prenotazione.
     */
    @Test
    public void testSetTipo() {
        System.out.println("setTipo");
        TipoAttivita tipo = null;
        Prenotazione instance = null;
        instance.setTipo(tipo);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setDenominazioneCorso method, of class Prenotazione.
     */
    @Test
    public void testSetDenominazioneCorso() {
        System.out.println("setDenominazioneCorso");
        String denominazioneCorso = "";
        Prenotazione instance = null;
        instance.setDenominazioneCorso(denominazioneCorso);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setData method, of class Prenotazione.
     */
    @Test
    public void testSetData() {
        System.out.println("setData");
        LocalDate data = null;
        Prenotazione instance = null;
        instance.setData(data);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setOraInizio method, of class Prenotazione.
     */
    @Test
    public void testSetOraInizio() {
        System.out.println("setOraInizio");
        LocalTime oraInizio = null;
        Prenotazione instance = null;
        instance.setOraInizio(oraInizio);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setOraFine method, of class Prenotazione.
     */
    @Test
    public void testSetOraFine() {
        System.out.println("setOraFine");
        LocalTime oraFine = null;
        Prenotazione instance = null;
        instance.setOraFine(oraFine);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setRicorrente method, of class Prenotazione.
     */
    @Test
    public void testSetRicorrente() {
        System.out.println("setRicorrente");
        boolean ricorrente = false;
        Prenotazione instance = null;
        instance.setRicorrente(ricorrente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setIdPrenotazioneRicorrente method, of class Prenotazione.
     */
    @Test
    public void testSetIdPrenotazioneRicorrente() {
        System.out.println("setIdPrenotazioneRicorrente");
        String idPrenotazioneRicorrente = "";
        Prenotazione instance = null;
        instance.setIdPrenotazioneRicorrente(idPrenotazioneRicorrente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setDataTerminePrenotazioneRicorrente method, of class Prenotazione.
     */
    @Test
    public void testSetDataTerminePrenotazioneRicorrente() {
        System.out.println("setDataTerminePrenotazioneRicorrente");
        LocalDate dataTerminePrenotazioneRicorrente = null;
        Prenotazione instance = null;
        instance.setDataTerminePrenotazioneRicorrente(dataTerminePrenotazioneRicorrente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of hashCode method, of class Prenotazione.
     */
    @Test
    public void testHashCode() {
        System.out.println("hashCode");
        Prenotazione instance = null;
        int expResult = 0;
        int result = instance.hashCode();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of equals method, of class Prenotazione.
     */
    @Test
    public void testEquals() {
        System.out.println("equals");
        Object obj = null;
        Prenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.equals(obj);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of toString method, of class Prenotazione.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.toString();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
