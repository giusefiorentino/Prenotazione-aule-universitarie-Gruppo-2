package it.unisa.diem.softeng.controller;

import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.service.DocenteService;
import it.unisa.diem.softeng.service.PrenotazioneService;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class DocenteController {

    @FXML private TableView<Docente> docentiTable;
    @FXML private TextField emailField;
    @FXML private TextField nomeField;
    @FXML private TextField cognomeField;
    @FXML private TextField cercaField;

    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;

    public void setServices(DocenteService docenteService, PrenotazioneService prenotazioneService) {
        this.docenteService = docenteService;
        this.prenotazioneService = prenotazioneService;
    }

    @FXML
    public void initialize() {
        // Setup TableView
    }

    /**
     * Gestisce il salvataggio o la modifica di un docente.
     */
    @FXML
    private void handleSalvaDocente() {
        // Salva docente
    }

    /**
     * Gestisce l'eliminazione del docente selezionato e delle sue prenotazioni.
     */
    @FXML
    private void handleEliminaDocente() {
        // Elimina docente
    }

    /**
     * Filtra la lista dei docenti per cognome o nome.
     */
    @FXML
    private void handleCercaDocente() {
        // Cerca docente
    }

    /**
     * Pulisce i campi di testo.
     */
    @FXML
    private void handlePulisciForm() {
        // Reset form
    }
}