/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.model.TipoAttivita;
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
public class PrenotazioneServiceTest {
    
    public PrenotazioneServiceTest() {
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
     * Test of aggiungiPrenotazione method, of class PrenotazioneService.
     */
    @Test
    public void testAggiungiPrenotazione() throws Exception {
        System.out.println("aggiungiPrenotazione");
        Aula aula = null;
        Docente docente = null;
        TipoAttivita tipo = null;
        String denominazioneCorso = "";
        LocalDate data = null;
        LocalTime oraInizio = null;
        LocalTime oraFine = null;
        boolean ricorrente = false;
        LocalDate dataTermineRicorrenza = null;
        PrenotazioneService instance = null;
        instance.aggiungiPrenotazione(aula, docente, tipo, denominazioneCorso, data, oraInizio, oraFine, ricorrente, dataTermineRicorrenza);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of modificaPrenotazione method, of class PrenotazioneService.
     */
    @Test
    public void testModificaPrenotazione() throws Exception {
        System.out.println("modificaPrenotazione");
        Aula aula = null;
        Docente docente = null;
        TipoAttivita tipo = null;
        String denominazioneCorso = "";
        LocalDate data = null;
        LocalTime oraInizio = null;
        LocalTime oraFine = null;
        Prenotazione prenotazione = null;
        PrenotazioneService instance = null;
        instance.modificaPrenotazione(aula, docente, tipo, denominazioneCorso, data, oraInizio, oraFine, prenotazione);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of eliminaPrenotazione method, of class PrenotazioneService.
     */
    @Test
    public void testEliminaPrenotazione() throws Exception {
        System.out.println("eliminaPrenotazione");
        Prenotazione prenotazione = null;
        PrenotazioneService instance = null;
        instance.eliminaPrenotazione(prenotazione);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of eliminaPrenotazioniRicorrenti method, of class PrenotazioneService.
     */
    @Test
    public void testEliminaPrenotazioniRicorrenti() throws Exception {
        System.out.println("eliminaPrenotazioniRicorrenti");
        String idPrenotazioneRicorrente = "";
        PrenotazioneService instance = null;
        instance.eliminaPrenotazioniRicorrenti(idPrenotazioneRicorrente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cancellaPrenotazioniPerAula method, of class PrenotazioneService.
     */
    @Test
    public void testCancellaPrenotazioniPerAula() throws Exception {
        System.out.println("cancellaPrenotazioniPerAula");
        String idAula = "";
        PrenotazioneService instance = null;
        instance.cancellaPrenotazioniPerAula(idAula);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cancellaPrenotazioniPerDocente method, of class PrenotazioneService.
     */
    @Test
    public void testCancellaPrenotazioniPerDocente() throws Exception {
        System.out.println("cancellaPrenotazioniPerDocente");
        String emailDocente = "";
        PrenotazioneService instance = null;
        instance.cancellaPrenotazioniPerDocente(emailDocente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cercaPrenotazioni method, of class PrenotazioneService.
     */
    @Test
    public void testCercaPrenotazioni() {
        System.out.println("cercaPrenotazioni");
        Aula aula = null;
        Docente docente = null;
        PrenotazioneService instance = null;
        List<Prenotazione> expResult = null;
        List<Prenotazione> result = instance.cercaPrenotazioni(aula, docente);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTuttePrenotazioni method, of class PrenotazioneService.
     */
    @Test
    public void testGetTuttePrenotazioni() {
        System.out.println("getTuttePrenotazioni");
        PrenotazioneService instance = null;
        Map<String, Prenotazione> expResult = null;
        Map<String, Prenotazione> result = instance.getTuttePrenotazioni();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
