/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.model.Aula;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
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
public class AulaServiceTest {
    
    public AulaServiceTest() {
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
     * Test of aggiungiAula method, of class AulaService.
     */
    @Test
    public void testAggiungiAula() throws Exception {
        System.out.println("aggiungiAula");
        String nome = "";
        String edificio = "";
        int piano = 0;
        int capienza = 0;
        AulaService instance = null;
        instance.aggiungiAula(nome, edificio, piano, capienza);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of modificaAula method, of class AulaService.
     */
    @Test
    public void testModificaAula() throws Exception {
        System.out.println("modificaAula");
        String nome = "";
        String edificio = "";
        int piano = 0;
        int capienza = 0;
        Aula aula = null;
        AulaService instance = null;
        instance.modificaAula(nome, edificio, piano, capienza, aula);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of eliminaAula method, of class AulaService.
     */
    @Test
    public void testEliminaAula() throws Exception {
        System.out.println("eliminaAula");
        Aula aula = null;
        AulaService instance = null;
        instance.eliminaAula(aula);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cercaAule method, of class AulaService.
     */
    @Test
    public void testCercaAule() {
        System.out.println("cercaAule");
        String filtroTesto = "";
        int capienzaMinima = 0;
        AulaService instance = null;
        List<Aula> expResult = null;
        List<Aula> result = instance.cercaAule(filtroTesto, capienzaMinima);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cercaAuleDisponibili method, of class AulaService.
     */
    @Test
    public void testCercaAuleDisponibili() {
        System.out.println("cercaAuleDisponibili");
        LocalDate data = null;
        LocalTime oraInizio = null;
        LocalTime oraFine = null;
        List<String> idAuleOccupate = null;
        AulaService instance = null;
        List<Aula> expResult = null;
        List<Aula> result = instance.cercaAuleDisponibili(data, oraInizio, oraFine, idAuleOccupate);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTutteAule method, of class AulaService.
     */
    @Test
    public void testGetTutteAule() {
        System.out.println("getTutteAule");
        AulaService instance = null;
        Map<String, Aula> expResult = null;
        Map<String, Aula> result = instance.getTutteAule();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
