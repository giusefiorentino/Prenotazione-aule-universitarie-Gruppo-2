package it.unisa.diem.softeng.controller;

import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.service.AulaService;
import it.unisa.diem.softeng.service.PrenotazioneService;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class AulaController {

    @FXML private TableView<Aula> auleTable;
    @FXML private TextField codiceField;
    @FXML private TextField nomeField;
    @FXML private TextField edificioField;
    @FXML private TextField pianoField;
    @FXML private TextField capienzaField;
    @FXML private TextField cercaField;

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
    private void handleSalvaAula() {
        // Inserimento / Modifica
    }

    /**
     * Gestisce l'eliminazione dell'aula selezionata nella TableView.
     */
    @FXML
    private void handleEliminaAula() {
        // Cancellazione aula e relative prenotazioni collegate
    }

    /**
     * Filtra l'elenco delle aule in tabella in base al testo inserito.
     */
    @FXML
    private void handleCercaAula() {
        // Ricerca/Filtro
    }

    /**
     * Pulisce i campi di testo del modulo e deseleziona la tabella.
     */
    @FXML
    private void handlePulisciForm() {
        // Reset form
    }

    /**
     * Popola i campi di testo quando l'utente seleziona una riga della tabella.
     */
    private void popolaCampiDaTabella(Aula aulaSelezionata) {
        // Helper per la modifica
    }
}