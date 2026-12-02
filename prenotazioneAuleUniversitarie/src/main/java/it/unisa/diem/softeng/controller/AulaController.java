package it.unisa.diem.softeng.controller;

import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.service.AulaService;
import it.unisa.diem.softeng.service.PrenotazioneService;
import java.awt.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class AulaController {

    @FXML private TableView<Aula> auleTable;
    @FXML private TableColumn<Aula,String> nomeCln;
    @FXML private TableColumn<Aula,String> idCln;
    @FXML private TableColumn<Aula,String> edificioCln;
    @FXML private TableColumn<Aula,String> pianoCln;
    @FXML private TableColumn<Aula,String> capienzaCln;
    @FXML private TextField codiceField;
    @FXML private TextField nomeField;
    @FXML private TextField edificioField;
    @FXML private TextField pianoField;
    @FXML private TextField capienzaField;
    @FXML private TextField cercaField;
    @FXML private Button rimuoviButton;
    @FXML private Button modificaButton;
    @FXML private Button aggiungiButton;
    @FXML private Button salvaButton;
    @FXML private Button indietroButton;
    

    private AulaService aulaService;
    private PrenotazioneService prenotazioneService;

    public void setServices(AulaService aulaService, PrenotazioneService prenotazioneService) {
        this.aulaService = aulaService;
        this.prenotazioneService = prenotazioneService;
    }

    @FXML
    public void initialize() {
        // Associazione colonne TableView ai campi di Aula
    }

    /**
     * Gestisce l'aggiunta o la modifica di un'aula leggendo dai campi form.
     */
    @FXML
    private void handleAggiungiAula(ActionEvent event) {
        // Inserimento / Modifica
    }

    /**
     * Gestisce l'eliminazione dell'aula selezionata nella TableView.
     */
    @FXML
    private void handleEliminaAula(ActionEvent event) {
        // Cancellazione aula e relative prenotazioni collegate
    }

    /**
     * Filtra l'elenco delle aule in tabella in base al testo inserito.
     */
    @FXML
    private void handleCercaAula(ActionEvent event) {
        // Ricerca/Filtro
    }

    /**
     * Popola i campi di testo quando l'utente seleziona una riga della tabella.
     */
    @FXML
    private void popolaCampiDaTabella(ActionEvent event) {
        // Helper per la modifica
    }
    
    @FXML
    private void handleModificaAula(ActionEvent event){
        
    }
    
    @FXML
    private void handleSalvaAula(ActionEvent event){
        
    }
}