/**
 * @file PrenotazioneController.java
 * @brief Definizione della classe PrenotazioneController.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.controller;

import it.unisa.diem.softeng.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.model.TipoAttivita;
import it.unisa.diem.softeng.service.AulaService;
import it.unisa.diem.softeng.service.DocenteService;
import it.unisa.diem.softeng.service.PrenotazioneService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * @brief Controller della vista dedicata alla gestione delle prenotazioni delle aule.
 *
 * Gestisce le interazioni dell'utente con l'interfaccia grafica (tabella delle prenotazioni,
 * selezione di aula, docente, fascia oraria ed eventuale ricorrenza), delegando la logica
 * di business e il controllo dei conflitti ai rispettivi Service.
 */
public class PrenotazioneController {

    @FXML private TableView<Prenotazione> prenotazioniTable; /**< Tabella per la visualizzazione dell'elenco delle prenotazioni. */
    @FXML private TableColumn<Prenotazione, String> idCln; /**< Colonna della tabella relativa al codice identificativo della prenotazione. */
    @FXML private TableColumn<Prenotazione, String> aulaCln; /**< Colonna della tabella relativa all'aula prenotata. */
    @FXML private TableColumn<Prenotazione, String> docenteCln; /**< Colonna della tabella relativa al docente associato alla prenotazione. */
    @FXML private TableColumn<Prenotazione, String> tipoCln; /**< Colonna della tabella relativa alla tipologia di attività. */
    @FXML private TableColumn<Prenotazione, String> denominazioneCorsoCln; /**< Colonna della tabella relativa alla denominazione del corso o attività. */
    @FXML private TableColumn<Prenotazione, LocalDate> dataCln; /**< Colonna della tabella relativa alla data della prenotazione. */
    @FXML private TableColumn<Prenotazione, LocalTime> oraInizioCln; /**< Colonna della tabella relativa all'orario di inizio. */
    @FXML private TableColumn<Prenotazione, LocalTime> oraFineCln; /**< Colonna della tabella relativa all'orario di fine. */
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
    private ObservableList<Prenotazione> prenotazioni; /**< Lista osservabile delle prenotazioni mostrate nella tabella. */
    private MainController mainController; /**< Riferimento al controller principale per la navigazione tra viste. */

    /**
     * @brief Imposta il controller principale per la gestione della navigazione.
     *
     * @param[in] mainController Controller principale dell'applicazione.
     */
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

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
        popolaComboBox();
        aggiornaTabella();
    }

    /**
     * @brief Inizializza i componenti dell'interfaccia grafica al caricamento della vista FXML.
     */
    public void initialize() {
        prenotazioni = FXCollections.observableArrayList();
        prenotazioniTable.setItems(prenotazioni);

        idCln.setCellValueFactory(new PropertyValueFactory<>("id"));
        aulaCln.setCellValueFactory(new PropertyValueFactory<>("aula"));
        docenteCln.setCellValueFactory(new PropertyValueFactory<>("docente"));
        tipoCln.setCellValueFactory(new PropertyValueFactory<>("tipoAttivita"));
        denominazioneCorsoCln.setCellValueFactory(new PropertyValueFactory<>("denominazionecorso"));
        dataCln.setCellValueFactory(new PropertyValueFactory<>("data"));
        oraInizioCln.setCellValueFactory(new PropertyValueFactory<>("oraInizio"));
        oraFineCln.setCellValueFactory(new PropertyValueFactory<>("oraFine"));

        if (tipoBox != null) {
            tipoBox.setItems(FXCollections.observableArrayList(TipoAttivita.values()));
        }

        if (dataFineRicorrenzaPicker != null) {
            boolean ricorrente = ricorrenteCheckBox != null && ricorrenteCheckBox.isSelected();
            dataFineRicorrenzaPicker.setDisable(!ricorrente);
        }

        // Bindings per abilitare/disabilitare i pulsanti in base allo stato del form e della tabella
        BooleanBinding missingField = aulaBox.valueProperty().isNull()
                .or(docenteBox.valueProperty().isNull())
                .or(tipoBox.valueProperty().isNull())
                .or(denominazioneField.textProperty().isEmpty())
                .or(dataPicker.valueProperty().isNull())
                .or(oraInizioField.textProperty().isEmpty())
                .or(oraFineField.textProperty().isEmpty());

        BooleanBinding nessunaSelezione = prenotazioniTable.getSelectionModel().selectedItemProperty().isNull();
        aggiungiButton.disableProperty().bind(missingField);
        modificaButton.disableProperty().bind(nessunaSelezione);
        rimuoviButton.disableProperty().bind(nessunaSelezione);
        salvaButton.setDisable(true);
    }

    /**
     * @brief Popola i ComboBox di aule e docenti dai rispettivi service.
     */
    private void popolaComboBox() {
        if (aulaService != null && aulaBox != null) {
            aulaBox.setItems(FXCollections.observableArrayList(aulaService.getTutteAule().values()));
        }
        if (docenteService != null && docenteBox != null) {
            docenteBox.setItems(FXCollections.observableArrayList(docenteService.getDocentiOrdinatiPerCognome()));
        }
    }

    /**
     * @brief Aggiorna gli elementi visualizzati nella tabella delle prenotazioni.
     */
    private void aggiornaTabella() {
        if (this.prenotazioneService != null && prenotazioni != null) {
            prenotazioni.setAll(prenotazioneService.getTuttePrenotazioni().values());
        }
    }

    /**
     * @brief Ripulisce i campi del form e disabilita il pulsante di salvataggio.
     */
    public void clearFields() {
        if (aulaBox != null) {
            aulaBox.setValue(null);
        }
        if (docenteBox != null) {
            docenteBox.setValue(null);
        }
        if (tipoBox != null) {
            tipoBox.setValue(null);
        }
        if (denominazioneField != null) {
            denominazioneField.clear();
        }
        if (dataPicker != null) {
            dataPicker.setValue(null);
        }
        if (oraInizioField != null) {
            oraInizioField.clear();
        }
        if (oraFineField != null) {
            oraFineField.clear();
        }
        if (ricorrenteCheckBox != null) {
            ricorrenteCheckBox.setSelected(false);
        }
        if (dataFineRicorrenzaPicker != null) {
            dataFineRicorrenzaPicker.setValue(null);
            dataFineRicorrenzaPicker.setDisable(true);
        }
        salvaButton.setDisable(true);
    }

    /**
     * @brief Legge i dati dal form e invoca PrenotazioneService per creare una nuova prenotazione.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di aggiunta.
     */
    /*@FXML
    private void handleInserisciPrenotazione(ActionEvent event) {
        try {
            Aula aula = aulaBox.getValue();
            Docente docente = docenteBox.getValue();
            TipoAttivita tipo = tipoBox.getValue();
            String denominazione = denominazioneField.getText().trim();
            LocalDate data = dataPicker.getValue();
            LocalTime oraInizio = LocalTime.parse(oraInizioField.getText().trim());
            LocalTime oraFine = LocalTime.parse(oraFineField.getText().trim());
            boolean ricorrente = ricorrenteCheckBox != null && ricorrenteCheckBox.isSelected();
            LocalDate dataFineRicorrenza = ricorrente && dataFineRicorrenzaPicker != null
                    ? dataFineRicorrenzaPicker.getValue()
                    : null;

            prenotazioneService.inserisciPrenotazione(
                    aula, docente, tipo, denominazione, data, oraInizio, oraFine, ricorrente, dataFineRicorrenza
            );

            aggiornaTabella();
            clearFields();

        } catch (DateTimeParseException | ValidazioneException | ConflittoPrenotazioneException ex) {
            mostraErrore("Errore:", ex.getMessage());
        }
    }

    /**
     * @brief Cancella la singola prenotazione selezionata nella tabella, previa conferma.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di rimozione singola.
     */
    /*@FXML
    private void handleEliminaSingola(ActionEvent event) {
        Prenotazione p = prenotazioniTable.getSelectionModel().getSelectedItem();

        if (p == null) {
            mostraErrore("Nessuna selezione", "Seleziona una prenotazione dalla tabella da eliminare.");
            return;
        }

        if (!confermaEliminazione(
                "Conferma eliminazione",
                "Vuoi davvero eliminare la prenotazione selezionata?")) {
            return;
        }

        try {
            prenotazioneService.cancellaPrenotazioneSingola(p.getId());
            aggiornaTabella();
            clearFields();

        } catch (ValidazioneException ex) {
            mostraErrore("Errore:", ex.getMessage());
        }
    }

    /**
     * @brief Cancella l'intera serie ricorrente associata alla prenotazione selezionata, previa conferma.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di rimozione dell'intera serie.
     */
    /*@FXML
    private void handleEliminaSerie(ActionEvent event) {
        Prenotazione p = prenotazioniTable.getSelectionModel().getSelectedItem();

        if (p == null) {
            mostraErrore("Nessuna selezione", "Seleziona una prenotazione della serie da eliminare.");
            return;
        }

        if (!confermaEliminazione(
                "Conferma eliminazione serie",
                "Vuoi davvero eliminare l'intera serie di prenotazioni associata a questo elemento?")) {
            return;
        }

        try {
            prenotazioneService.cancellaPrenotazioniRicorrenti(p.getIdPrenotazioneRicorrente());
            aggiornaTabella();
            clearFields();

        } catch (ValidazioneException ex) {
            mostraErrore("Errore:", ex.getMessage());
        }
    }

    /**
     * @brief Filtra l'elenco delle aule nel ComboBox mostrando solo quelle libere nello slot orario selezionato.
     *
     * @param[in] event Evento generato dall'interazione con il controllo di filtro delle aule disponibili.
     */
    /*@FXML
    private void handleFiltraAuleDisponibili(ActionEvent event) {
        try {
            LocalDate data = dataPicker != null ? dataPicker.getValue() : null;
            LocalTime oraInizio = (oraInizioField != null && !oraInizioField.getText().trim().isEmpty())
                    ? LocalTime.parse(oraInizioField.getText().trim())
                    : null;
            LocalTime oraFine = (oraFineField != null && !oraFineField.getText().trim().isEmpty())
                    ? LocalTime.parse(oraFineField.getText().trim())
                    : null;

            if (aulaService != null && aulaBox != null) {
                aulaBox.setItems(FXCollections.observableArrayList(
                        aulaService.cercaAuleDisponibili(data, oraInizio, oraFine)
                ));
            }
        } catch (DateTimeParseException | ValidazioneException ex) {
            mostraErrore("Errore:", ex.getMessage());
        }
    }

    /**
     * @brief Attiva o disattiva il selettore della data di fine ricorrenza in base allo stato del CheckBox.
     *
     * @param[in] event Evento generato dalla selezione o deselezione del CheckBox di ricorrenza.
     */
    @FXML
    private void handleToggleRicorrenza(ActionEvent event) {
        boolean selezionato = ricorrenteCheckBox != null && ricorrenteCheckBox.isSelected();
        if (dataFineRicorrenzaPicker != null) {
            dataFineRicorrenzaPicker.setDisable(!selezionato);
            if (!selezionato) {
                dataFineRicorrenzaPicker.setValue(null);
            }
        }
    }

    /**
     * @brief Prepara il form caricando i dati della prenotazione selezionata per consentirne la modifica.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di modifica.
     */
    @FXML
    private void handleModificaPrenotazione(ActionEvent event) {
        Prenotazione p = prenotazioniTable.getSelectionModel().getSelectedItem();

        if (p == null) {
            mostraErrore("Nessuna selezione", "Seleziona una prenotazione dalla tabella per modificarla.");
            return;
        }

        if (aulaBox != null) {
            aulaBox.setValue(p.getAula());
        }
        if (docenteBox != null) {
            docenteBox.setValue(p.getDocente());
        }
        if (tipoBox != null) {
            tipoBox.setValue(p.getTipo());
        }
        if (denominazioneField != null) {
            denominazioneField.setText(p.getDenominazioneCorso());
        }
        if (dataPicker != null) {
            dataPicker.setValue(p.getData());
        }
        if (oraInizioField != null && p.getOraInizio() != null) {
            oraInizioField.setText(p.getOraInizio().toString());
        }
        if (oraFineField != null && p.getOraFine() != null) {
            oraFineField.setText(p.getOraFine().toString());
        }
        salvaButton.setDisable(false);
    }

    /**
     * @brief Conferma e salva le modifiche apportate ai dati della prenotazione selezionata.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di salvataggio.
     */
    /*@FXML
    private void handleSalvaPrenotazione(ActionEvent event) {
        Prenotazione p = prenotazioniTable.getSelectionModel().getSelectedItem();

        if (p == null) {
            mostraErrore("Nessuna selezione", "Seleziona una prenotazione dalla tabella prima di salvare le modifiche.");
            return;
        }

        try {
            Aula aula = aulaBox.getValue();
            Docente docente = docenteBox.getValue();
            TipoAttivita tipo = tipoBox.getValue();
            String denominazione = denominazioneField.getText().trim();
            LocalDate data = dataPicker.getValue();
            LocalTime oraInizio = LocalTime.parse(oraInizioField.getText().trim());
            LocalTime oraFine = LocalTime.parse(oraFineField.getText().trim());

            prenotazioneService.modificaPrenotazione(
                    p, aula, docente, tipo, denominazione, data, oraInizio, oraFine
            );

            aggiornaTabella();
            clearFields();

        } catch (DateTimeParseException | ValidazioneException | ConflittoPrenotazioneException ex) {
            mostraErrore("Errore:", ex.getMessage());
        }
    }

    /**
     * @brief Riporta l'utente alla schermata principale tramite il controller principale.
     *
     * @param[in] event Evento generato dalla pressione del pulsante indietro.
     */
    @FXML
    private void handleIndietro(ActionEvent event) {
        if (mainController != null) {
            mainController.mostraHome();
        }
    }

    /**
     * @brief Mostra una finestra di dialogo di conferma prima di procedere con un'eliminazione.
     *
     * @param[in] titolo Titolo della finestra di dialogo.
     * @param[in] messaggio Testo descrittivo della richiesta di conferma.
     * @return {@code true} se l'utente conferma l'operazione, {@code false} altrimenti.
     */
    private boolean confermaEliminazione(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /**
     * @brief Mostra una finestra di dialogo di errore con il messaggio specificato.
     *
     * @param[in] titolo Titolo della finestra di errore.
     * @param[in] messaggio Messaggio di errore da mostrare all'utente.
     */
    private void mostraErrore(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}