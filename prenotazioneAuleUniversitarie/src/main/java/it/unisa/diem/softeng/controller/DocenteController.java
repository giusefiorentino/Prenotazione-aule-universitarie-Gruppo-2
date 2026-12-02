package it.unisa.diem.softeng.controller;

import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.service.DocenteService;
import it.unisa.diem.softeng.service.PrenotazioneService;
import java.awt.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class DocenteController {

    @FXML private TableView<Docente> docentiTable;
    @FXML private TableColumn<Docente,String> nameCln;
    @FXML private TableColumn<Docente,String> cognomeCln;
    @FXML private TableColumn<Docente,String> emailCln;
    @FXML private TextField emailField;
    @FXML private TextField nomeField;
    @FXML private TextField cognomeField;
    @FXML private TextField cercaField;
    @FXML private Button rimuoviButton;
    @FXML private Button modificaButton;
    @FXML private Button aggiungiButton;
    @FXML private Button salvaButton;
    @FXML private Button indietroButton;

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
    private void handleSalvaDocente(ActionEvent event) {
        // Salva docente
    }

    /**
     * Gestisce l'eliminazione del docente selezionato e delle sue prenotazioni.
     */
    @FXML
    private void handleEliminaDocente(ActionEvent event) {
        // Elimina docente
    }

    /**
     * Filtra la lista dei docenti per cognome o nome.
     */
    @FXML
    private void handleCercaDocente(ActionEvent event) {
        // Cerca docente
    }

    /**
     * Pulisce i campi di testo.
     */
    @FXML
    private void handlePulisciForm(ActionEvent event) {
        // Reset form
    }
    
    @FXML
    private void handleAggiungiDocente(ActionEvent event){
        
    }
    
    @FXML
    private void handleModificaDocente(ActionEvent event){
        
    }
}