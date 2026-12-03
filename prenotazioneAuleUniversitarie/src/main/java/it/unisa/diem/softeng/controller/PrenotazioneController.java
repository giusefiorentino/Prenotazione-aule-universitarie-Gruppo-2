package it.unisa.diem.softeng.controller;

import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.model.TipoAttivita;
import it.unisa.diem.softeng.service.AulaService;
import it.unisa.diem.softeng.service.DocenteService;
import it.unisa.diem.softeng.service.PrenotazioneService;
import java.time.LocalDate;
import java.time.LocalTime;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;


public class PrenotazioneController {

    @FXML private TableView<Prenotazione> prenotazioniTable;
    @FXML private TableColumn<Prenotazione,String> idCln;
    @FXML private TableColumn<Prenotazione,String> aulaCln;
    @FXML private TableColumn<Prenotazione,String> docenteCln;
    @FXML private TableColumn<Prenotazione,String> tipoCln;
    @FXML private TableColumn<Prenotazione,String> denominazioneCorsoCln;
    @FXML private TableColumn<Prenotazione,LocalDate> dataCln;
    @FXML private TableColumn<Prenotazione,LocalTime> oraInizioCln;
    @FXML private TableColumn<Prenotazione,LocalTime> oraFineCln;
    @FXML private ComboBox<Aula> aulaBox;
    @FXML private ComboBox<Docente> docenteBox;
    @FXML private ComboBox<TipoAttivita> tipoBox;
    @FXML private TextField denominazioneField;
    @FXML private DatePicker dataPicker;
    @FXML private TextField oraInizioField;
    @FXML private TextField oraFineField;
    @FXML private CheckBox ricorrenteCheckBox;
    @FXML private DatePicker dataFineRicorrenzaPicker;
    @FXML private Button aggiungiButton;
    @FXML private Button modificaButton;
    @FXML private Button rimuoviButton;
    @FXML private Button indietroButton;
    @FXML private Button salvaButton;
    
    private PrenotazioneService prenotazioneService;
    private AulaService aulaService;
    private DocenteService docenteService;

    public void setServices(PrenotazioneService pService, AulaService aService, DocenteService dService) {
        this.prenotazioneService = pService;
        this.aulaService = aService;
        this.docenteService = dService;
    }

    @FXML
    public void initialize() {
        // Popola i ComboBox (Aule, Docenti, TipoAttività)
    }

    /**
     * Legge la form e invoca PrenotazioneService per creare una nuova prenotazione.
     */
    @FXML
    private void handleInserisciPrenotazione(ActionEvent event) {
        // Inserimento e controllo conflitti
    }

    /**
     * Cancella la sola prenotazione selezionata nella tabella.
     */
    @FXML
    private void handleEliminaSingola(ActionEvent event) {
        // Elimina riga selezionata
    }

    /**
     * Cancella l'intera serie ricorrente associata alla prenotazione selezionata.
     */
    @FXML
    private void handleEliminaSerie(ActionEvent event) {
        // Elimina tutte le prenotazioni con lo stesso codiceSerie
    }

    /**
     * Filtra la lista delle aule nel ComboBox mostrandone solo alcune libere nello slot orario.
     */
    @FXML
    private void handleFiltraAuleDisponibili(ActionEvent event) {
        // Cerca aule libere per data/ora
    }

    /**
     * Attiva/Disattiva il campo dataFineRicorrenza in base al CheckBox "ricorrente".
     */
    @FXML
    private void handleToggleRicorrenza(ActionEvent event) {
        // Abilita / disabilita dataFineRicorrenzaPicker
    }
    
    @FXML
    private void handleModificaPrenotazione(ActionEvent event){
        
    }
    
    @FXML
    private void handleSalvaPrenotazione(ActionEvent event){
        
    }
}