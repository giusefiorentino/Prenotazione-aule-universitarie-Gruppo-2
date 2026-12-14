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
import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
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
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javafx.application.Platform;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.util.StringConverter;

/**
 * @brief Controller della vista dedicata alla gestione delle prenotazioni.
 *
 * Gestisce le interazioni dell'utente con l'interfaccia grafica (tabella, form a comparsa di inserimento/modifica
 * e barra di ricerca), delegando la logica di business ai rispettivi Service.
 */
public class PrenotazioneController {

    @FXML private TableView<Prenotazione> prenotazioniTable; /**< Tabella per la visualizzazione dell'elenco delle prenotazioni. */
    @FXML private TableColumn<Prenotazione, String> idCln; /**< Colonna della tabella relativa all'id della prenotazione. */
    @FXML private TableColumn<Prenotazione, String> aulaCln; /**< Colonna della tabella relativa all'aula prenotata. */
    @FXML private TableColumn<Prenotazione, String> docenteCln; /**< Colonna della tabella relativa al docente associato. */
    @FXML private TableColumn<Prenotazione, TipoAttivita> tipoCln; /**< Colonna della tabella relativa alla tipologia di attività. */
    @FXML private TableColumn<Prenotazione, String> denominazioneCorsoCln; /**< Colonna della tabella relativa alla denominazione del corso o attività. */
    @FXML private TableColumn<Prenotazione, LocalDate> dataCln; /**< Colonna della tabella relativa alla data della prenotazione. */
    @FXML private TableColumn<Prenotazione, LocalTime> oraInizioCln; /**< Colonna della tabella relativa all'orario di inizio. */
    @FXML private TableColumn<Prenotazione, LocalTime> oraFineCln; /**< Colonna della tabella relativa all'orario di fine. */

    @FXML private DatePicker dataPicker; /**< Selettore della data della prenotazione. */
    @FXML private TextField oraInizioField; /**< Campo di testo per l'inserimento dell'orario di inizio (formato HH:mm). */
    @FXML private TextField oraFineField; /**< Campo di testo per l'inserimento dell'orario di fine (formato HH:mm). */
    @FXML private CheckBox ricorrenteCheckBox; /**< Casella per attivare la ripetizione settimanale della prenotazione. */
    @FXML private DatePicker dataFineRicorrenzaPicker; /**< Selettore della data di termine per le prenotazioni ricorrenti. */
    @FXML private ComboBox<String> edificioBox; /**< Menu a tendina per la selezione dell'edificio. */
    @FXML private ComboBox<Aula> aulaBox; /**< Menu a tendina per la selezione dell'aula. */
    @FXML private ComboBox<Docente> docenteBox; /**< Menu a tendina per la selezione del docente. */
    @FXML private ComboBox<TipoAttivita> tipoBox; /**< Menu a tendina per la selezione del tipo di attività. */
    @FXML private TextField denominazioneField; /**< Campo di testo per l'inserimento della denominazione del corso o attività. */
    @FXML private TextField cercaField; /**< Campo di testo per la ricerca e il filtraggio delle prenotazioni. */
    @FXML private Button clearCercaButton; /**< Pulsante per svuotare rapidamente il campo di ricerca testuale. */
    @FXML private Label statoFiltroLabel; /**< Etichetta informativa sopra la tabella. */

    @FXML private Button selezionaTuttiButton; /**< Pulsante per selezionare tutte le prenotazioni presenti nella tabella. */
    @FXML private Button rimuoviButton; /**< Pulsante per eliminare la prenotazione selezionata (singola o serie). */
    @FXML private Button modificaButton; /**< Pulsante per aprire il form di modifica della prenotazione selezionata. */
    @FXML private Button aggiungiButton; /**< Pulsante per aprire il form di creazione di una nuova prenotazione. */
    @FXML private Button salvaButton; /**< Pulsante per confermare il salvataggio dei dati inseriti nel form. */
    @FXML private Button svuotaButton; /**< Pulsante per svuotare i campi del form. */
    @FXML private Button annullaButton; /**< Pulsante per annullare e chiudere il form. */
    @FXML private Button indietroButton; /**< Pulsante per tornare alla schermata precedente. */
    @FXML private StackPane formOverlay; /**< Pannello overlay a comparsa per il form di inserimento e modifica. */
    @FXML private Label formTitoloLabel; /**< Etichetta del titolo del form a comparsa. */

    private PrenotazioneService prenotazioneService; /**< Riferimento al service per la gestione delle prenotazioni. */
    private AulaService aulaService; /**< Riferimento al service per la gestione delle aule. */
    private DocenteService docenteService; /**< Riferimento al service per la gestione dei docenti. */
    private ObservableList<Prenotazione> prenotazioni; /**< Lista osservabile delle prenotazioni mostrate nella tabella. */
    private MainController mainController; /**< Riferimento al controller principale per la navigazione tra viste. */
    private boolean modalitaModifica; /**< Indica se il form aperto è in modalità modifica (true) o nuova creazione (false). */
    private List<Aula> auleDisponibiliCorrenti = new ArrayList<>(); /**< Elenco delle aule libere nell'intervallo corrente. */
    private boolean intervalloValido = false; /**< Indica se data e fascia oraria inserite sono valide per il calcolo disponibilità. */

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
     * @param[in] prenotazioneService Service per la gestione delle prenotazioni.
     * @param[in] aulaService Service per la gestione delle aule.
     * @param[in] docenteService Service per la gestione dei docenti.
     */
    public void setServices(PrenotazioneService prenotazioneService, AulaService aulaService, DocenteService docenteService) {
        this.prenotazioneService = prenotazioneService;
        this.aulaService = aulaService;
        this.docenteService = docenteService;
        popolaComboBox();
        aggiornaTabella();
    }

    /**
     * @brief Inizializza i componenti dell'interfaccia grafica al caricamento della vista FXML.
     */
    public void initialize() {
        prenotazioni = FXCollections.observableArrayList();
        prenotazioniTable.setItems(prenotazioni);
        prenotazioniTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        indietroButton.setCancelButton(true);
        
        clearCercaButton.visibleProperty().bind(cercaField.textProperty().isNotEmpty());
        clearCercaButton.managedProperty().bind(cercaField.textProperty().isNotEmpty());

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        configuraFormatoData(dataPicker, dateFormatter, LocalDate::now);
        configuraFormatoData(dataFineRicorrenzaPicker, dateFormatter,
                () -> (dataPicker.getValue() != null) ? dataPicker.getValue() : LocalDate.now());

        idCln.setCellValueFactory(new PropertyValueFactory<>("id"));        
        aulaCln.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAula() != null ? cellData.getValue().getAula().toString().toUpperCase() : ""));
        docenteCln.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDocente() != null ? cellData.getValue().getDocente().getCognome() + " " + cellData.getValue().getDocente().getNome() : ""));
        tipoCln.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        denominazioneCorsoCln.setCellValueFactory(new PropertyValueFactory<>("denominazioneCorso"));
        dataCln.setCellValueFactory(new PropertyValueFactory<>("data"));
        dataCln.setCellFactory(column -> new TableCell<Prenotazione, LocalDate>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : dateFormatter.format(item));
            }
        });
        oraInizioCln.setCellValueFactory(new PropertyValueFactory<>("oraInizio"));
        oraFineCln.setCellValueFactory(new PropertyValueFactory<>("oraFine"));
        tipoBox.setItems(FXCollections.observableArrayList(TipoAttivita.values()));
        dataFineRicorrenzaPicker.setDisable(true);

        forzaMaiuscolo(denominazioneField);
        forzaMaiuscolo(cercaField);
        
        cercaField.textProperty().addListener((obs, oldVal, newVal) -> aggiornaTabella());

        configuraCampoOrario(oraInizioField);
        configuraCampoOrario(oraFineField);
        
        configuraSelettoreEdificio();

        edificioBox.valueProperty().addListener((obs, oldEdificio, newEdificio) -> aggiornaAulePerEdificio(newEdificio));

        dataPicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && dataFineRicorrenzaPicker.getValue() != null
                    && dataFineRicorrenzaPicker.getValue().isBefore(newVal)) {
                dataFineRicorrenzaPicker.setValue(null);
            }
            aggiornaDisponibilita();
        });
        oraInizioField.textProperty().addListener((obs, oldVal, newVal) -> aggiornaDisponibilita());
        oraFineField.textProperty().addListener((obs, oldVal, newVal) -> aggiornaDisponibilita());

        prenotazioniTable.setRowFactory(tv -> {
            TableRow<Prenotazione> row = new TableRow<>();
            row.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
                if (row.isEmpty()) {
                    return;
                }
                if (event.getClickCount() == 2) {
                    prenotazioniTable.getSelectionModel().clearAndSelect(row.getIndex());
                    handleModificaPrenotazione(null);
                    event.consume();
                } else if (event.getClickCount() == 1 && row.isSelected()
                        && !event.isControlDown() && !event.isShiftDown()
                        && prenotazioniTable.getSelectionModel().getSelectedItems().size() == 1) {
                    prenotazioniTable.getSelectionModel().clearSelection();
                    event.consume();
                }
            });
            return row;
        });

        BooleanBinding missingField = dataPicker.valueProperty().isNull()
                .or(oraInizioField.textProperty().isEmpty())
                .or(oraFineField.textProperty().isEmpty())
                .or(edificioBox.valueProperty().isNull())
                .or(aulaBox.valueProperty().isNull())
                .or(docenteBox.valueProperty().isNull())
                .or(tipoBox.valueProperty().isNull())
                .or(denominazioneField.textProperty().isEmpty())
                .or(ricorrenteCheckBox.selectedProperty().and(dataFineRicorrenzaPicker.valueProperty().isNull()));
        salvaButton.disableProperty().bind(missingField);

        aggiungiButton.setDisable(false);
        modificaButton.setDisable(true);
        rimuoviButton.setDisable(true);

        prenotazioniTable.getSelectionModel().getSelectedItems().addListener((ListChangeListener<Prenotazione>) change -> {
            int count = prenotazioniTable.getSelectionModel().getSelectedItems().size();
            modificaButton.setDisable(count != 1);
            rimuoviButton.setDisable(count == 0);

            if (count == 1) {
                if (!modificaButton.getStyleClass().contains("btn-modifica-attivo")) {
                    modificaButton.getStyleClass().add("btn-modifica-attivo");
                }
            } else {
                modificaButton.getStyleClass().remove("btn-modifica-attivo");
            }

            if (count >= 1) {
                if (!rimuoviButton.getStyleClass().contains("btn-elimina-attivo")) {
                    rimuoviButton.getStyleClass().add("btn-elimina-attivo");
                }
            } else {
                rimuoviButton.getStyleClass().remove("btn-elimina-attivo");
            }
        });

        prenotazioniTable.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.DELETE && !prenotazioniTable.getSelectionModel().getSelectedItems().isEmpty()) {
                handleEliminaPrenotazione(null);
                e.consume();
            }
        });

        formOverlay.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                handleAnnullaForm(null);
                e.consume();
            } else if (e.getCode() == KeyCode.ENTER && !salvaButton.isDisabled()) {
                handleSalvaPrenotazione(null);
                e.consume();
            }
        });
    }
    
    /**
     * @brief Configura la visualizzazione delle celle di edificioBox mostrando anche il conteggio delle aule libere.
     */
    private void configuraSelettoreEdificio() {
        javafx.util.Callback<javafx.scene.control.ListView<String>, ListCell<String>> cellFactory = lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String edificio, boolean empty) {
                super.updateItem(edificio, empty);
                if (empty || edificio == null) {
                    setText(null);
                } else if (!intervalloValido) {
                    setText(edificio);
                } else {
                    long libere = auleDisponibiliCorrenti.stream()
                            .filter(a -> edificio.equalsIgnoreCase(a.getEdificio()))
                            .count();
                    setText(libere > 0
                            ? edificio + " (" + libere + (libere == 1 ? " libera)" : " libere)")
                            : edificio + " (nessuna libera)");
                }
            }
        };

        edificioBox.setCellFactory(cellFactory);
        edificioBox.showingProperty().addListener((obs, wasShowing, isShowing) -> {
            if (isShowing) {
                edificioBox.setCellFactory(null);
                edificioBox.setCellFactory(cellFactory);
            }
        });

        edificioBox.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String edificio, boolean empty) {
                super.updateItem(edificio, empty);
                setText((empty || edificio == null) ? null : edificio);
            }
        });
    }

    /**
     * @brief Configura il formato (dd/MM/yyyy) e la data minima selezionabile per un DatePicker.
     *
     * @param[in] picker Il componente DatePicker da configurare.
     * @param[in] formatter Il formattatore DateTimeFormatter da applicare.
     * @param[in] minDateSupplier Fornitore della data minima selezionabile.
     */
    private void configuraFormatoData(DatePicker picker, DateTimeFormatter formatter, Supplier<LocalDate> minDateSupplier) {
        picker.setPromptText("gg/mm/aaaa");

        picker.setDayCellFactory(dp -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                LocalDate minDate = minDateSupplier.get();
                if (item != null && item.isBefore(minDate)) {
                    setDisable(true);
                    setStyle("-fx-background-color: #eeeeee; -fx-text-fill: #999999;");
                }
            }
        });

        picker.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate date) {
                return (date != null) ? formatter.format(date) : "";
            }

            @Override
            public LocalDate fromString(String string) {
                if (string != null && !string.trim().isEmpty()) {
                    try {
                        LocalDate parsed = LocalDate.parse(string.trim(), formatter);
                        if (parsed.isBefore(minDateSupplier.get())) {
                            return null;
                        }
                        return parsed;
                    } catch (DateTimeParseException e) {
                        return null;
                    }
                }
                return null;
            }
        });
    }

    /**
     * @brief Restituisce l'elenco ordinato degli edifici distinti presenti nel sistema.
     *
     * @return Lista ordinata dei nomi degli edifici.
     */
    private List<String> getEdificiDistinti() {
        Set<String> edifici = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        if (aulaService != null) {
            for (Aula a : aulaService.getTutteAule().values()) {
                if (a.getEdificio() != null && !a.getEdificio().trim().isEmpty()) {
                    edifici.add(a.getEdificio().trim().toUpperCase());
                }
            }
        }
        return new ArrayList<>(edifici);
    }

    /**
     * @brief Aggiorna il menu a tendina delle aule filtrando in base all'edificio selezionato.
     *
     * @param[in] edificioSelezionato Nome dell'edificio scelto dall'utente.
     */
    private void aggiornaAulePerEdificio(String edificioSelezionato) {
        Aula aulaCorrente = aulaBox.getValue();
        aulaBox.getItems().clear();

        if (edificioSelezionato == null || edificioSelezionato.trim().isEmpty()) {
            aulaBox.setDisable(true);
            aulaBox.setPromptText("Seleziona prima l'edificio");
            aulaBox.setValue(null);
            return;
        }

        List<Aula> auleEdificio = auleDisponibiliCorrenti.stream()
                .filter(a -> edificioSelezionato.equalsIgnoreCase(a.getEdificio()))
                .collect(Collectors.toList());

        aulaBox.setItems(FXCollections.observableArrayList(auleEdificio));
        if (auleEdificio.isEmpty()) {
            aulaBox.setDisable(true);
            aulaBox.setPromptText("Nessuna aula disponibile in " + edificioSelezionato);
            aulaBox.setValue(null);
        } else {
            aulaBox.setDisable(false);
            aulaBox.setPromptText("Seleziona aula");
            if (aulaCorrente != null && auleEdificio.stream().anyMatch(a -> a.getId().equals(aulaCorrente.getId()))) {
                aulaBox.setValue(aulaCorrente);
            } else {
                aulaBox.setValue(null);
            }
        }
    }

    /**
     * @brief Carica edifici, aule e docenti nei rispettivi menu a tendina.
     */
    private void popolaComboBox() {
        intervalloValido = false;
        if (aulaService != null) {
            auleDisponibiliCorrenti = new ArrayList<>(aulaService.getTutteAule().values());
            String edificioCorrente = edificioBox.getValue();
            edificioBox.setItems(FXCollections.observableArrayList(getEdificiDistinti()));
            if (edificioCorrente != null && edificioBox.getItems().contains(edificioCorrente)) {
                edificioBox.setValue(edificioCorrente);
            }
            aggiornaAulePerEdificio(edificioBox.getValue());
        }
        if (docenteService != null) {
            docenteBox.setItems(FXCollections.observableArrayList(docenteService.getDocentiOrdinatiPerCognome()));
        }
    }

    /**
     * @brief Filtra automaticamente edifici, aule e docenti mostrando solo quelli liberi nella data e fascia oraria selezionate.
     */
    private void aggiornaDisponibilita() {
        if (aulaService == null || docenteService == null || prenotazioneService == null) {
            return;
        }

        LocalDate data = dataPicker.getValue();
        String inizioText = oraInizioField.getText() != null ? oraInizioField.getText().trim() : "";
        String fineText = oraFineField.getText() != null ? oraFineField.getText().trim() : "";

        if (data == null || inizioText.isEmpty() || fineText.isEmpty()) {
            String edificioSelezionato = edificioBox.getValue();
            Aula aulaSelezionata = aulaBox.getValue();
            Docente docenteSelezionato = docenteBox.getValue();
            popolaComboBox();
            if (edificioSelezionato != null && edificioBox.getItems().contains(edificioSelezionato)) {
                edificioBox.setValue(edificioSelezionato);
                aggiornaAulePerEdificio(edificioSelezionato);
                if (aulaSelezionata != null && aulaBox.getItems().stream().anyMatch(a -> a.getId().equals(aulaSelezionata.getId()))) {
                    aulaBox.setValue(aulaSelezionata);
                }
            }
            docenteBox.setValue(docenteSelezionato);
            return;
        }

        try {
            LocalTime oraInizio = LocalTime.parse(inizioText);
            LocalTime oraFine = LocalTime.parse(fineText);

            if (!oraFine.isAfter(oraInizio)) {
                return;
            }

            Prenotazione inModifica = modalitaModifica ? prenotazioniTable.getSelectionModel().getSelectedItem() : null;
            List<String> idAuleOccupate = new ArrayList<>();
            Set<String> emailDocentiOccupati = new HashSet<>();

            for (Prenotazione p : prenotazioneService.getTuttePrenotazioni().values()) {
                if (inModifica != null && inModifica.getId().equals(p.getId())) {
                    continue;
                }
                if (p.getData().equals(data) && oraInizio.isBefore(p.getOraFine()) && oraFine.isAfter(p.getOraInizio())) {
                    if (p.getAula() != null) {
                        idAuleOccupate.add(p.getAula().getId());
                    }
                    if (p.getDocente() != null) {
                        emailDocentiOccupati.add(p.getDocente().getEmail());
                    }
                }
            }

            auleDisponibiliCorrenti = aulaService.cercaAuleDisponibili(data, oraInizio, oraFine, idAuleOccupate);
            intervalloValido = true;

            List<Docente> docentiLiberi = new ArrayList<>();
            for (Docente d : docenteService.getDocentiOrdinatiPerCognome()) {
                if (!emailDocentiOccupati.contains(d.getEmail())) {
                    docentiLiberi.add(d);
                }
            }

            String edificioCorrente = edificioBox.getValue();
            Docente docenteCorrente = docenteBox.getValue();

            edificioBox.setItems(FXCollections.observableArrayList(getEdificiDistinti()));
            if (edificioCorrente != null && edificioBox.getItems().contains(edificioCorrente)) {
                edificioBox.setValue(edificioCorrente);
            } else {
                edificioBox.setValue(null);
            }
            aggiornaAulePerEdificio(edificioBox.getValue());

            docenteBox.setItems(FXCollections.observableArrayList(docentiLiberi));
            if (docenteCorrente != null && docentiLiberi.stream().anyMatch(d -> d.getEmail().equals(docenteCorrente.getEmail()))) {
                docenteBox.setValue(docenteCorrente);
            } else {
                docenteBox.setValue(null);
            }
        } catch (DateTimeParseException ex) {
        }
    }

    /**
     * @brief Svuota rapidamente il campo di ricerca testuale.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di pulizia ricerca.
     */
    @FXML
    private void handleClearCerca(ActionEvent event) {
        cercaField.clear();
        cercaField.requestFocus();
    }

    /**
     * @brief Aggiorna gli elementi visualizzati nella tabella con l'elenco completo delle prenotazioni.
     */
    private void aggiornaTabella() {
        if (this.prenotazioneService == null || prenotazioni == null) {
            return;
        }

        String testo = (cercaField != null && cercaField.getText() != null)
                ? cercaField.getText().trim()
                : "";

        List<Prenotazione> filtrate = prenotazioneService.cercaPrenotazioni(testo);
        prenotazioni.setAll(filtrate);

        if (statoFiltroLabel != null) {
            int totale = filtrate.size();
            String contatore = (totale == 1) ? "1 prenotazione visualizzata" : totale + " prenotazioni visualizzate";
            boolean hasTesto = !testo.isEmpty();

            if (hasTesto) {
                statoFiltroLabel.setText("Risultati ricerca: " + contatore);
            } else {
                statoFiltroLabel.setText(contatore + " — \"Seleziona una prenotazione dall'elenco per modificarla o eliminarla\"");
            }
        }
    }

    /**
     * @brief Configura un campo di testo affinché ogni carattere digitato venga convertito automaticamente in maiuscolo.
     *
     * @param[in] field Campo di testo da formattare in maiuscolo.
     */
    private void forzaMaiuscolo(TextField field) {
        field.setTextFormatter(new TextFormatter<>(change -> {
            change.setText(change.getText().toUpperCase());
            return change;
        }));
    }

    /**
     * @brief Ripulisce i campi del form di inserimento/modifica.
     */
    public void clearFields() {
        dataPicker.setValue(null);
        oraInizioField.clear();
        oraFineField.clear();
        if (!modalitaModifica) {
            ricorrenteCheckBox.setSelected(false);
            ricorrenteCheckBox.setDisable(false);
            dataFineRicorrenzaPicker.setValue(null);
            dataFineRicorrenzaPicker.setDisable(true);
        }
        edificioBox.setValue(null);
        aulaBox.setValue(null);
        docenteBox.setValue(null);
        tipoBox.setValue(null);
        denominazioneField.clear();
        popolaComboBox();
    }

    /**
     * @brief Mostra il pannello overlay del form con il titolo specificato.
     *
     * @param[in] titolo Titolo da visualizzare in cima al pannello del form.
     */
    private void apriForm(String titolo) {
        if (formTitoloLabel != null) {
            formTitoloLabel.setText(titolo);
        }
        formOverlay.setVisible(true);
        formOverlay.setManaged(true);
        Platform.runLater(() -> oraInizioField.requestFocus());
    }

    /**
     * @brief Nasconde il pannello overlay del form e ripulisce i campi.
     */
    private void chiudiForm() {
        formOverlay.setVisible(false);
        formOverlay.setManaged(false);
        modalitaModifica = false;
        clearFields();
    }

    /**
     * @brief Svuota tutti i campi attualmente compilati nel form.
     *
     * @param[in] event Evento generato dalla pressione del pulsante svuota.
     */
    @FXML
    private void handleSvuotaForm(ActionEvent event) {
        clearFields();
    }

    /**
     * @brief Chiude il form a comparsa annullando l'operazione in corso.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di annullamento.
     */
    @FXML
    private void handleAnnullaForm(ActionEvent event) {
        chiudiForm();
    }

    /**
     * @brief Abilita o disabilita il selettore della data di fine serie in base alla spunta ricorrente.
     *
     * @param[in] event Evento generato dal click sulla CheckBox della ricorrenza.
     */
    @FXML
    private void handleToggleRicorrenza(ActionEvent event) {
        boolean attiva = ricorrenteCheckBox.isSelected();
        dataFineRicorrenzaPicker.setDisable(!attiva);
        if (!attiva) {
            dataFineRicorrenzaPicker.setValue(null);
        }
    }

    /**
     * @brief Apre il form vuoto per l'inserimento di una nuova prenotazione.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di aggiunta.
     */
    @FXML
    private void handleInserisciPrenotazione(ActionEvent event) {
        prenotazioniTable.getSelectionModel().clearSelection();
        modalitaModifica = false;
        clearFields();
        apriForm("Nuova Prenotazione");
    }

    /**
     * @brief Prepara e apre il form caricando i dati della prenotazione selezionata per consentirne la modifica.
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

        modalitaModifica = true;
        popolaComboBox();
        dataPicker.setValue(p.getData());
        oraInizioField.setText(p.getOraInizio().toString());
        oraFineField.setText(p.getOraFine().toString());
        ricorrenteCheckBox.setSelected(p.isRicorrente());
        ricorrenteCheckBox.setDisable(true);
        dataFineRicorrenzaPicker.setValue(p.getDataTerminePrenotazioneRicorrente());
        dataFineRicorrenzaPicker.setDisable(true);
        aggiornaDisponibilita();
        if (p.getAula() != null && p.getAula().getEdificio() != null) {
            edificioBox.setValue(p.getAula().getEdificio().trim().toUpperCase());
            aggiornaAulePerEdificio(edificioBox.getValue());
        }
        aulaBox.setValue(p.getAula());
        docenteBox.setValue(p.getDocente());
        tipoBox.setValue(p.getTipo());
        denominazioneField.setText(p.getDenominazioneCorso());
        apriForm("Modifica Prenotazione");
    }

    /**
     * @brief Conferma e salva i dati inseriti nel form, creando una nuova prenotazione o aggiornando quella selezionata.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di conferma del form.
     */
    @FXML
    private void handleSalvaPrenotazione(ActionEvent event) {
        try {
            LocalDate data = dataPicker.getValue();
            LocalTime oraInizio = LocalTime.parse(oraInizioField.getText().trim());
            LocalTime oraFine = LocalTime.parse(oraFineField.getText().trim());
            Aula aula = aulaBox.getValue();
            Docente docente = docenteBox.getValue();
            TipoAttivita tipo = tipoBox.getValue();
            String denominazione = denominazioneField.getText().trim();

            if (modalitaModifica) {
                Prenotazione p = prenotazioniTable.getSelectionModel().getSelectedItem();
                if (p == null) {
                    mostraErrore("Nessuna selezione", "Seleziona una prenotazione dalla tabella prima di salvare le modifiche.");
                    return;
                }
                prenotazioneService.modificaPrenotazione(aula, docente, tipo, denominazione, data, oraInizio, oraFine, p);
            } else {
                boolean ricorrente = ricorrenteCheckBox.isSelected();
                LocalDate dataFine = dataFineRicorrenzaPicker.getValue();
                prenotazioneService.aggiungiPrenotazione(aula, docente, tipo, denominazione, data, oraInizio, oraFine, ricorrente, dataFine);
            }

            aggiornaTabella();
            chiudiForm();

        } catch (DateTimeParseException ex) {
            mostraErrore("Errore formato orario:", "Inserisci gli orari nel formato HH:mm (es. 09:30).");
        } catch (ValidazioneException | ConflittoPrenotazioneException ex) {
            mostraErrore("Errore:", ex.getMessage());
        } catch (DatabaseNonTrovatoException ex) {
            if (mainController != null) {
                mainController.gestisciDatabaseMancante();
            }
        }
    }

    /**
     * @brief Gestisce l'eliminazione delle prenotazioni selezionate. In caso di selezione di singola prenotazione chiede se rimuovere la singola occorrenza o l'intera serie se ricorrente.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di rimozione.
     */
    @FXML
    private void handleEliminaPrenotazione(ActionEvent event) {
        List<Prenotazione> selezionate = new ArrayList<>(prenotazioniTable.getSelectionModel().getSelectedItems());

        if (selezionate.isEmpty()) {
            mostraErrore("Nessuna selezione", "Seleziona almeno una prenotazione dalla tabella da eliminare.");
            return;
        }

        try {
            if (selezionate.size() == 1) {
                Prenotazione p = selezionate.get(0);
                if (p.isRicorrente() && p.getIdPrenotazioneRicorrente() != null) {
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("Conferma eliminazione prenotazione ricorrente");
                    alert.setHeaderText(null);
                    alert.setContentText("La prenotazione fa parte di una serie ricorrente. Vuoi eliminare solo questa occorrenza o l'intera serie?");

                    ButtonType btnSingola = new ButtonType("Solo questa");
                    ButtonType btnSerie = new ButtonType("Intera serie");
                    ButtonType btnAnnulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
                    alert.getButtonTypes().setAll(btnSingola, btnSerie, btnAnnulla);

                    Optional<ButtonType> scelta = alert.showAndWait();
                    if (!scelta.isPresent() || scelta.get() == btnAnnulla) {
                        return;
                    }

                    prenotazioniTable.getSelectionModel().clearSelection();
                    if (scelta.get() == btnSerie) {
                        prenotazioneService.eliminaPrenotazioniRicorrenti(p.getIdPrenotazioneRicorrente());
                    } else {
                        List<Prenotazione> daEliminare = new ArrayList<>();
                        daEliminare.add(p);  
                        prenotazioneService.eliminaPrenotazioni(daEliminare);
                    }
                } else {
                    if (!confermaEliminazione("Conferma eliminazione", "Vuoi davvero eliminare la prenotazione "
                            + p.getDenominazioneCorso() + "?")) {
                        return;
                    }
                    prenotazioniTable.getSelectionModel().clearSelection();
                    List<Prenotazione> daEliminare = new ArrayList<>();
                    daEliminare.add(p);  
                    prenotazioneService.eliminaPrenotazioni(daEliminare);
                }
            } else {
                if (!confermaEliminazione("Conferma eliminazione multipla",
                        "Vuoi davvero eliminare le " + selezionate.size() + " prenotazioni selezionate?")) {
                    return;
                }

                prenotazioniTable.getSelectionModel().clearSelection();
                prenotazioneService.eliminaPrenotazioni(selezionate);
            }

            aggiornaTabella();
            clearFields();

        } catch (ValidazioneException ex) {
            mostraErrore("Errore:", ex.getMessage());
        } catch (DatabaseNonTrovatoException ex) {
            if (mainController != null) {
                mainController.gestisciDatabaseMancante();
            }
        }
    }

    /**
     * @brief Filtra l'elenco delle prenotazioni visualizzate in tabella in base al testo inserito.
     *
     * @param[in] event Evento generato dall'interazione con il campo di ricerca.
     */
    @FXML
    private void handleCercaPrenotazione(ActionEvent event) {
        aggiornaTabella();
    }

    /**
     * @brief Seleziona tutti gli elementi presenti nella tabella.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di selezione di tutti gli elementi.
     */
    @FXML
    private void handleSelezionaTutti(ActionEvent event) {
        if (prenotazioni.isEmpty()) {
            return;
        }
        if (prenotazioniTable.getSelectionModel().getSelectedItems().size() == prenotazioni.size()) {
            prenotazioniTable.getSelectionModel().clearSelection();
        } else {
            prenotazioniTable.getSelectionModel().selectAll();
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
     * @brief Configura un campo di testo affinché formatti automaticamente l'orario in HH:mm inserendo i due punti dopo le prime 2 cifre.
     *
     * @param[in] field Campo di testo dell'orario da formattare.
     */
    private void configuraCampoOrario(TextField field) {
        field.setTextFormatter(new TextFormatter<>(change -> {
            if (!change.isContentChange()) {
                return change;
            }

            String oldText = change.getControlText();
            String newText = change.getControlNewText();

            if (oldText.length() == 3 && oldText.endsWith(":") && newText.length() == 2 && !newText.contains(":")) {
                newText = newText.substring(0, 1);
            }

            String digits = newText.replaceAll("[^0-9]", "");
            if (digits.length() > 4) {
                digits = digits.substring(0, 4);
            }

            String formatted;
            if (digits.length() >= 2) {
                formatted = digits.substring(0, 2) + ":" + digits.substring(2);
            } else {
                formatted = digits;
            }

            change.setRange(0, oldText.length());
            change.setText(formatted);
            change.setCaretPosition(formatted.length());
            change.setAnchor(formatted.length());
            return change;
        }));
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