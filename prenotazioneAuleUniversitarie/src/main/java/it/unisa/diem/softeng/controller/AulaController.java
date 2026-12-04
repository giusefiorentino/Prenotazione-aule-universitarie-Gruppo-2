/**
 * @file AulaController.java
 * @brief   Definizione della classe AulaController.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 */
package it.unisa.diem.softeng.controller;

import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.service.AulaService;
import it.unisa.diem.softeng.service.PrenotazioneService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * @brief Controller della vista dedicata alla gestione delle aule.
 * 
 * Gestisce le interazioni dell'utente con l'interfaccia grafica (tabella, form di inserimento/modifica
 * e barra di ricerca), delegando la logica di business ai rispettivi Service.
 */
public class AulaController {

    @FXML private TableView<Aula> auleTable; /**< Tabella per la visualizzazione dell'elenco delle aule. */
    @FXML private TableColumn<Aula,String> nomeCln; /**< Colonna della tabella relativa al nome dell'aula. */
    @FXML private TableColumn<Aula,String> idCln; /**< Colonna della tabella relativa al codice identificativo dell'aula. */
    @FXML private TableColumn<Aula,String> edificioCln; /**< Colonna della tabella relativa all'edificio dell'aula. */
    @FXML private TableColumn<Aula,Integer> pianoCln; /**< Colonna della tabella relativa al piano dell'aula. */
    @FXML private TableColumn<Aula,Integer> capienzaCln; /**< Colonna della tabella relativa alla capienza dell'aula. */
    @FXML private TextField codiceField; /**< Campo di testo per l'inserimento del codice identificativo dell'aula. */
    @FXML private TextField nomeField; /**< Campo di testo per l'inserimento del nome dell'aula. */
    @FXML private TextField edificioField; /**< Campo di testo per l'inserimento dell'edificio. */
    @FXML private TextField pianoField; /**< Campo di testo per l'inserimento del piano. */
    @FXML private TextField capienzaField; /**< Campo di testo per l'inserimento della capienza. */
    @FXML private TextField cercaField; /**< Campo di testo per la ricerca e il filtraggio delle aule. */
    @FXML private Button rimuoviButton; /**< Pulsante per eliminare l'aula selezionata. */
    @FXML private Button modificaButton; /**< Pulsante per abilitare la modifica dell'aula selezionata. */
    @FXML private Button aggiungiButton; /**< Pulsante per aggiungere una nuova aula. */
    @FXML private Button salvaButton; /**< Pulsante per salvare le modifiche apportate a un'aula. */
    @FXML private Button indietroButton; /**< Pulsante per tornare alla schermata precedente. */
    
    private AulaService aulaService; /**< Riferimento al service per la gestione delle aule. */
    private PrenotazioneService prenotazioneService; /**< Riferimento al service per la gestione delle prenotazioni collegate. */

    /**
     * @brief Inietta i service necessari al controller per operare sui dati.
     * 
     * @param[in] aulaService Service per la gestione delle operazioni sulle aule.
     * @param[in] prenotazioneService Service per la gestione delle prenotazioni associate alle aule.
     */
    public void setServices(AulaService aulaService, PrenotazioneService prenotazioneService) {
        this.aulaService = aulaService;
        this.prenotazioneService = prenotazioneService;
    }

    /**
     * @brief Inizializza i componenti dell'interfaccia grafica al caricamento della vista FXML.
     */
    @FXML
    public void initialize() {
        // Associazione colonne TableView ai campi di Aula
    }

    /**
     * @brief Gestisce l'aggiunta di una nuova aula leggendo i dati dai campi del form.
     * 
     * @param[in] event Evento generato dalla pressione del pulsante di aggiunta.
     */
    @FXML
    private void handleAggiungiAula(ActionEvent event) {
        // Inserimento / Modifica
    }

    /**
     * @brief Gestisce l'eliminazione dell'aula selezionata nella TableView e delle relative prenotazioni.
     * 
     * @param[in] event Evento generato dalla pressione del pulsante di rimozione.
     */
    @FXML
    private void handleEliminaAula(ActionEvent event) {
        // Cancellazione aula e relative prenotazioni collegate
    }

    /**
     * @brief Filtra l'elenco delle aule visualizzate in tabella in base al testo inserito.
     * 
     * @param[in] event Evento generato dall'interazione con il campo o pulsante di ricerca.
     */
    @FXML
    private void handleCercaAula(ActionEvent event) {
        // Ricerca/Filtro
    }

    /**
     * @brief Prepara il form caricando i dati dell'aula selezionata per consentirne la modifica.
     * 
     * @param[in] event Evento generato dalla pressione del pulsante di modifica.
     */
    @FXML
    private void handleModificaAula(ActionEvent event){
        
    }
    
    /**
     * @brief Conferma e salva le modifiche apportate ai dati dell'aula selezionata.
     * 
     * @param[in] event Evento generato dalla pressione del pulsante di salvataggio.
     */
    @FXML
    private void handleSalvaAula(ActionEvent event){
        
    }
}