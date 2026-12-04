/**
 * @file DocenteController.java
 * @brief   Definizione della classe DocenteController.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 */
package it.unisa.diem.softeng.controller;

import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.service.DocenteService;
import it.unisa.diem.softeng.service.PrenotazioneService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * @brief Controller della vista dedicata alla gestione dei docenti.
 * 
 * Gestisce le interazioni dell'utente con l'interfaccia grafica (tabella, form di inserimento/modifica
 * e barra di ricerca), delegando la logica di business ai rispettivi Service.
 */
public class DocenteController {

    @FXML private TableView<Docente> docentiTable; /**< Tabella per la visualizzazione dell'elenco dei docenti. */
    @FXML private TableColumn<Docente,String> nameCln; /**< Colonna della tabella relativa al nome del docente. */
    @FXML private TableColumn<Docente,String> cognomeCln; /**< Colonna della tabella relativa al cognome del docente. */
    @FXML private TableColumn<Docente,String> emailCln; /**< Colonna della tabella relativa all'indirizzo email istituzionale del docente. */
    @FXML private TextField emailField; /**< Campo di testo per l'inserimento dell'indirizzo email del docente. */
    @FXML private TextField nomeField; /**< Campo di testo per l'inserimento del nome del docente. */
    @FXML private TextField cognomeField; /**< Campo di testo per l'inserimento del cognome del docente. */
    @FXML private TextField cercaField; /**< Campo di testo per la ricerca e il filtraggio dei docenti. */
    @FXML private Button rimuoviButton; /**< Pulsante per eliminare il docente selezionato. */
    @FXML private Button modificaButton; /**< Pulsante per abilitare la modifica del docente selezionato. */
    @FXML private Button aggiungiButton; /**< Pulsante per aggiungere un nuovo docente. */
    @FXML private Button salvaButton; /**< Pulsante per salvare le modifiche apportate a un docente. */
    @FXML private Button indietroButton; /**< Pulsante per tornare alla schermata precedente. */

    private DocenteService docenteService; /**< Riferimento al service per la gestione dei docenti. */
    private PrenotazioneService prenotazioneService; /**< Riferimento al service per la gestione delle prenotazioni collegate. */

    /**
     * @brief Inietta i service necessari al controller per operare sui dati.
     * 
     * @param[in] docenteService Service per la gestione delle operazioni sui docenti.
     * @param[in] prenotazioneService Service per la gestione delle prenotazioni associate ai docenti.
     */
    public void setServices(DocenteService docenteService, PrenotazioneService prenotazioneService) {
        this.docenteService = docenteService;
        this.prenotazioneService = prenotazioneService;
    }

    /**
     * @brief Inizializza i componenti dell'interfaccia grafica al caricamento della vista FXML.
     */
    @FXML
    public void initialize() {
        // Setup TableView
    }

    /**
     * @brief Conferma e salva le modifiche apportate ai dati del docente selezionato.
     * 
     * @param[in] event Evento generato dalla pressione del pulsante di salvataggio.
     */
    @FXML
    private void handleSalvaDocente(ActionEvent event) {
        // Salva docente
    }

    /**
     * @brief Gestisce l'eliminazione del docente selezionato nella TableView e delle relative prenotazioni.
     * 
     * @param[in] event Evento generato dalla pressione del pulsante di rimozione.
     */
    @FXML
    private void handleEliminaDocente(ActionEvent event) {
        // Elimina docente
    }

    /**
     * @brief Filtra l'elenco dei docenti visualizzati in tabella in base al cognome o al nome inserito.
     * 
     * @param[in] event Evento generato dall'interazione con il campo o pulsante di ricerca.
     */
    @FXML
    private void handleCercaDocente(ActionEvent event) {
        // Cerca docente
    }

    /**
     * @brief Gestisce l'aggiunta di un nuovo docente leggendo i dati dai campi del form.
     * 
     * @param[in] event Evento generato dalla pressione del pulsante di aggiunta.
     */
    @FXML
    private void handleAggiungiDocente(ActionEvent event){
        
    }
    
    /**
     * @brief Prepara il form caricando i dati del docente selezionato per consentirne la modifica.
     * 
     * @param[in] event Evento generato dalla pressione del pulsante di modifica.
     */
    @FXML
    private void handleModificaDocente(ActionEvent event){
        
    }
}