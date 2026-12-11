/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.model.Docente;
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
public class DocenteServiceTest {
    
    public DocenteServiceTest() {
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
     * Test of aggiungiDocente method, of class DocenteService.
     */
    @Test
    public void testAggiungiDocente() throws Exception {
        System.out.println("aggiungiDocente");
        String nome = "";
        String cognome = "";
        DocenteService instance = null;
        instance.aggiungiDocente(nome, cognome);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of modificaDocente method, of class DocenteService.
     */
    @Test
    public void testModificaDocente() throws Exception {
        System.out.println("modificaDocente");
        String nome = "";
        String cognome = "";
        Docente docente = null;
        DocenteService instance = null;
        instance.modificaDocente(nome, cognome, docente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of eliminaDocente method, of class DocenteService.
     */
    @Test
    public void testEliminaDocente() throws Exception {
        System.out.println("eliminaDocente");
        Docente docente = null;
        DocenteService instance = null;
        instance.eliminaDocente(docente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cercaDocenti method, of class DocenteService.
     */
    @Test
    public void testCercaDocenti() {
        System.out.println("cercaDocenti");
        String filtroTesto = "";
        DocenteService instance = null;
        List<Docente> expResult = null;
        List<Docente> result = instance.cercaDocenti(filtroTesto);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDocentiOrdinatiPerCognome method, of class DocenteService.
     */
    @Test
    public void testGetDocentiOrdinatiPerCognome() {
        System.out.println("getDocentiOrdinatiPerCognome");
        DocenteService instance = null;
        List<Docente> expResult = null;
        List<Docente> result = instance.getDocentiOrdinatiPerCognome();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTuttiDocenti method, of class DocenteService.
     */
    @Test
    public void testGetTuttiDocenti() {
        System.out.println("getTuttiDocenti");
        DocenteService instance = null;
        Map<String, Docente> expResult = null;
        Map<String, Docente> result = instance.getTuttiDocenti();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
