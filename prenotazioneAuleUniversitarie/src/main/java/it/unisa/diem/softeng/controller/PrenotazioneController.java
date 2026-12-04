/**
 * @file PrenotazioneController.java
 * @brief   Definizione della classe PrenotazioneController.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 */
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

/**
 * @brief Controller della vista dedicata alla gestione delle prenotazioni delle aule.
 * 
 * Gestisce le interazioni dell'utente con l'interfaccia grafica (tabella delle prenotazioni,
 * selezione di aula, docente, fascia oraria ed eventuale ricorrenza), delegando la logica
 * di business e il controllo dei conflitti ai rispettivi Service.
 */
public class PrenotazioneController {

    @FXML private TableView<Prenotazione> prenotazioniTable; /**< Tabella per la visualizzazione dell'elenco delle prenotazioni. */
    @FXML private TableColumn<Prenotazione,String> idCln; /**< Colonna della tabella relativa al codice identificativo della prenotazione. */
    @FXML private TableColumn<Prenotazione,String> aulaCln; /**< Colonna della tabella relativa all'aula prenotata. */
    @FXML private TableColumn<Prenotazione,String> docenteCln; /**< Colonna della tabella relativa al docente associato alla prenotazione. */
    @FXML private TableColumn<Prenotazione,String> tipoCln; /**< Colonna della tabella relativa alla tipologia di attività. */
    @FXML private TableColumn<Prenotazione,String> denominazioneCorsoCln; /**< Colonna della tabella relativa alla denominazione del corso o attività. */
    @FXML private TableColumn<Prenotazione,LocalDate> dataCln; /**< Colonna della tabella relativa alla data della prenotazione. */
    @FXML private TableColumn<Prenotazione,LocalTime> oraInizioCln; /**< Colonna della tabella relativa all'orario di inizio. */
    @FXML private TableColumn<Prenotazione,LocalTime> oraFineCln; /**< Colonna della tabella relativa all'orario di fine. */
    @FXML private ComboBox<Aula> aulaBox; /**< Menu a tendina per la selezione dell'aula. */
    @FXML private ComboBox<Docente> docenteBox; /**< Menu a tendina per la selezione del docente. */
    @FXML private ComboBox<TipoAttivita> tipoBox; /**< Menu a tendina per la selezione della tipologia di attività. */
    @FXML private TextField denominazioneField; /**< Campo di testo per l'inserimento della denominazione del corso o attività. */
    @FXML private DatePicker dataPicker; /**< Selettore della data per la prenotazione. */
    @FXML private TextField oraInizioField; /**< Campo di testo per l'inserimento dell'orario di inizio. */
    @FXML private TextField oraFineField; /**< Campo di testo per l'inserimento dell'orario di fine. */
    @FXML private CheckBox ricorrenteCheckBox; /**< Casella di spunta per indicare se la prenotazione è ricorrente. */
    @FXML private DatePicker dataFineRicorrenzaPicker; /**< Selettore della data di fine per una serie di prenotazioni ricorrenti. */
    @FXML private Button aggiungiButton; /**< Pulsante per inserire una nuova prenotazione. */
    @FXML private Button modificaButton; /**< Pulsante per abilitare la modifica della prenotazione selezionata. */
    @FXML private Button rimuoviButton; /**< Pulsante per eliminare la prenotazione selezionata. */
    @FXML private Button indietroButton; /**< Pulsante per tornare alla schermata precedente. */
    @FXML private Button salvaButton; /**< Pulsante per salvare le modifiche apportate a una prenotazione. */
    
    private PrenotazioneService prenotazioneService; /**< Riferimento al service per la gestione delle prenotazioni. */
    private AulaService aulaService; /**< Riferimento al service per la gestione delle aule. */
    private DocenteService docenteService; /**< Riferimento al service per la gestione dei docenti. */

    /**
     * @brief Inietta i service necessari al controller per operare sui dati.
     * 
     * @param[in] pService Service per la gestione delle operazioni sulle prenotazioni.
     * @param[in] aService Service per la gestione delle operazioni sulle aule.
     * @param[in] dService Service per la gestione delle operazioni sui docenti.
     */
    public void setServices(PrenotazioneService pService, AulaService aService, DocenteService dService) {
        this.prenotazioneService = pService;
        this.aulaService = aService;
        this.docenteService = dService;
    }

    /**
     * @brief Inizializza i componenti dell'interfaccia grafica al caricamento della vista FXML.
     */
    @FXML
    public void initialize() {
        // Popola i ComboBox (Aule, Docenti, TipoAttività)
    }

    /**
     * @brief Legge i dati dal form e invoca PrenotazioneService per creare una nuova prenotazione.
     * 
     * @param[in] event Evento generato dalla pressione del pulsante di aggiunta.
     */
    @FXML
    private void handleInserisciPrenotazione(ActionEvent event) {
        // Inserimento e controllo conflitti
    }

    /**
     * @brief Cancella la singola prenotazione selezionata nella tabella.
     * 
     * @param[in] event Evento generato dalla pressione del pulsante di rimozione singola.
     */
    @FXML
    private void handleEliminaSingola(ActionEvent event) {
        // Elimina riga selezionata
    }

    /**
     * @brief Cancella l'intera serie ricorrente associata alla prenotazione selezionata.
     * 
     * @param[in] event Evento generato dalla pressione del pulsante di rimozione dell'intera serie.
     */
    @FXML
    private void handleEliminaSerie(ActionEvent event) {
        // Elimina tutte le prenotazioni con lo stesso codiceSerie
    }

    /**
     * @brief Filtra l'elenco delle aule nel ComboBox mostrando solo quelle libere nello slot orario selezionato.
     * 
     * @param[in] event Evento generato dall'interazione con il controllo di filtro delle aule disponibili.
     */
    @FXML
    private void handleFiltraAuleDisponibili(ActionEvent event) {
        // Cerca aule libere per data/ora
    }

    /**
     * @brief Attiva o disattiva il selettore della data di fine ricorrenza in base allo stato del CheckBox.
     * 
     * @param[in] event Evento generato dalla selezione o deselezione del CheckBox di ricorrenza.
     */
    @FXML
    private void handleToggleRicorrenza(ActionEvent event) {
        // Abilita / disabilita dataFineRicorrenzaPicker
    }
    
    /**
     * @brief Prepara il form caricando i dati della prenotazione selezionata per consentirne la modifica.
     * 
     * @param[in] event Evento generato dalla pressione del pulsante di modifica.
     */
    @FXML
    private void handleModificaPrenotazione(ActionEvent event){
        
    }
    
    /**
     * @brief Conferma e salva le modifiche apportate ai dati della prenotazione selezionata.
     * 
     * @param[in] event Evento generato dalla pressione del pulsante di salvataggio.
     */
    @FXML
    private void handleSalvaPrenotazione(ActionEvent event){
        
    }
}