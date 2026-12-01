package it.unisa.diem.softeng.controller;

import it.unisa.diem.softeng.service.AulaService;
import it.unisa.diem.softeng.service.DocenteService;
import it.unisa.diem.softeng.service.PrenotazioneService;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;

public class MainController {

    @FXML
    private StackPane contenitoreCentrale;

    private AulaService aulaService;
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;

    /**
     * Inietta le istanze dei Service condivisi nell'applicazione.
     */
    public void setServices(AulaService aulaService, DocenteService docenteService, PrenotazioneService prenotazioneService) {
        this.aulaService = aulaService;
        this.docenteService = docenteService;
        this.prenotazioneService = prenotazioneService;
    }

    @FXML
    public void initialize() {
        // Inizializzazione della vista principale
    }

    /**
     * Carica la vista di gestione Aule nel pannello centrale.
     */
    @FXML
    private void handleMostraAule() {
        // Caricamento FXML AuleView
    }

    /**
     * Carica la vista di gestione Docenti nel pannello centrale.
     */
    @FXML
    private void handleMostraDocenti() {
        // Caricamento FXML DocentiView
    }

    /**
     * Carica la vista di gestione Prenotazioni nel pannello centrale.
     */
    @FXML
    private void handleMostraPrenotazioni() {
        // Caricamento FXML PrenotazioniView
    }

    /**
     * Mostra una finestra di pop-up di errore generico.
     */
    private void mostraAlertErrore(String titolo, String messaggio) {
        // Utility per la GUI
    }
}