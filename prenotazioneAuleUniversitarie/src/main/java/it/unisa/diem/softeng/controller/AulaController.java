/**
 * @file AulaController.java
 * @brief Definizione della classe AulaController.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.controller;

import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import it.unisa.diem.softeng.exception.DatoDuplicatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.service.AulaService;
import it.unisa.diem.softeng.service.PrenotazioneService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.util.StringConverter;

/**
 * @brief Controller della vista dedicata alla gestione delle aule.
 *
 * Gestisce le interazioni dell'utente con l'interfaccia grafica (tabella, form a comparsa di inserimento/modifica
 * e barra di ricerca), delegando la logica di business ai rispettivi Service.
 */
public class AulaController {

    @FXML private TableView<Aula> auleTable; /**< Tabella per la visualizzazione dell'elenco delle aule. */
    @FXML private TableColumn<Aula, String> idCln; /**< Colonna della tabella relativa all'id dell'aula. */
    @FXML private TableColumn<Aula, String> nomeCln; /**< Colonna della tabella relativa al nome dell'aula. */
    @FXML private TableColumn<Aula, String> edificioCln; /**< Colonna della tabella relativa all'edificio dell'aula. */
    @FXML private TableColumn<Aula, Integer> pianoCln; /**< Colonna della tabella relativa al piano dell'aula. */
    @FXML private TableColumn<Aula, Integer> capienzaCln; /**< Colonna della tabella relativa alla capienza dell'aula. */
    @FXML private TextField nomeField; /**< Campo di testo per l'inserimento del nome dell'aula. */
    @FXML private TextField edificioField; /**< Campo di testo per l'inserimento dell'edificio. */
    @FXML private TextField pianoField; /**< Campo di testo per l'inserimento del piano. */
    @FXML private TextField capienzaField; /**< Campo di testo per l'inserimento della capienza. */
    @FXML private TextField cercaField; /**< Campo di testo per la ricerca e il filtraggio delle aule. */
    @FXML private Button clearCercaButton; /**< Pulsante per svuotare rapidamente il campo di ricerca testuale. */
    @FXML private Button filtriButton; /**< Pulsante per aprire il pannello dei filtri delle aule. */
    @FXML private Button resetFiltriButton; /**< Pulsante per rimuovere i filtri attivi. */
    @FXML private Label statoFiltroLabel; /**< Etichetta informativa sopra la tabella. */
    @FXML private Button selezionaTuttiButton; /**< Pulsante per selezionare tutte le aule presenti nella tabella. */
    @FXML private Button rimuoviButton; /**< Pulsante per eliminare le aule selezionate. */
    @FXML private Button modificaButton; /**< Pulsante per aprire il form di modifica dell'aula selezionata. */
    @FXML private Button aggiungiButton; /**< Pulsante per aprire il form di creazione di una nuova aula. */
    @FXML private Button salvaButton; /**< Pulsante per confermare il salvataggio dei dati inseriti nel form. */
    @FXML private Button svuotaButton; /**< Pulsante per svuotare i campi del form. */
    @FXML private Button annullaButton; /**< Pulsante per annullare e chiudere il form. */
    @FXML private Button indietroButton; /**< Pulsante per tornare alla schermata precedente. */
    @FXML private StackPane formOverlay; /**< Pannello overlay a comparsa per il form di inserimento e modifica. */
    @FXML private Label formTitoloLabel; /**< Etichetta del titolo del form a comparsa. */

    @FXML private StackPane filtriOverlay; /**< Pannello overlay per il filtraggio delle aule. */
    @FXML private DatePicker dispDataPicker; /**< Selettore della data (dd/MM/yyyy) per verificare la disponibilità. */
    @FXML private TextField dispOraInizioField; /**< Campo di testo per l'orario di inizio (formato HH:mm). */
    @FXML private TextField dispOraFineField; /**< Campo di testo per l'orario di fine (formato HH:mm). */
    @FXML private TextField capienzaMinimaField; /**< Campo di testo per il filtro sulla capienza minima. */
    @FXML private Button confermaFiltriButton; /**< Pulsante di conferma applicazione filtri. */
    @FXML private Button annullaFiltriButton; /**< Pulsante di chiusura overlay filtri. */

    private AulaService aulaService; /**< Riferimento al service per la gestione delle aule. */
    private PrenotazioneService prenotazioneService; /**< Riferimento al service per la gestione delle prenotazioni collegate. */
    private ObservableList<Aula> aule; /**< Lista osservabile delle aule mostrate nella tabella. */
    private MainController mainController; /**< Riferimento al controller principale per la navigazione tra viste. */
    private boolean modalitaModifica; /**< Indica se il form aperto è in modalità modifica (true) o nuova creazione (false). */

    private LocalDate filtroDataAttivo; /**< Data attualmente impostata nel filtro disponibilità (null se inattivo). */
    private LocalTime filtroOraInizioAttiva; /**< Ora inizio impostata nel filtro disponibilità. */
    private LocalTime filtroOraFineAttiva; /**< Ora fine impostata nel filtro disponibilità. */
    private int filtroCapienzaMinimaAttiva; /**< Capienza minima attualmente impostata nel filtro (0 se inattiva). */

    private static final DateTimeFormatter FORMATO_DATA_IT = DateTimeFormatter.ofPattern("dd/MM/yyyy"); /**< Formattatore per le date nel formato italiano dd/MM/yyyy. */
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm"); /**< Formattatore per gli orari nel formato HH:mm. */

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
     * @param[in] aulaService Service per la gestione delle operazioni sulle aule.
     * @param[in] prenotazioneService Service per la gestione delle prenotazioni associate alle aule.
     */
    public void setServices(AulaService aulaService, PrenotazioneService prenotazioneService) {
        this.aulaService = aulaService;
        this.prenotazioneService = prenotazioneService;
        aggiornaTabella();
    }

    /**
     * @brief Inizializza i componenti dell'interfaccia grafica al caricamento della vista FXML.
     */
    public void initialize() {
        aule = FXCollections.observableArrayList();
        auleTable.setItems(aule);
        auleTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        indietroButton.setCancelButton(true);
        
        clearCercaButton.visibleProperty().bind(cercaField.textProperty().isNotEmpty());
        clearCercaButton.managedProperty().bind(cercaField.textProperty().isNotEmpty());
        
        idCln.setCellValueFactory(new PropertyValueFactory<>("id"));
        nomeCln.setCellValueFactory(new PropertyValueFactory<>("nome"));
        edificioCln.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        pianoCln.setCellValueFactory(new PropertyValueFactory<>("piano"));
        capienzaCln.setCellValueFactory(new PropertyValueFactory<>("capienza"));

        forzaMaiuscolo(nomeField);
        forzaMaiuscolo(edificioField);
        forzaMaiuscolo(cercaField);

        cercaField.textProperty().addListener((obs, oldVal, newVal) -> aggiornaTabella());

        auleTable.setRowFactory(tv -> {
            TableRow<Aula> row = new TableRow<>();
            row.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
                if (row.isEmpty()) {
                    return;
                }
                if (event.getClickCount() == 2) {
                    auleTable.getSelectionModel().clearAndSelect(row.getIndex());
                    handleModificaAula(null);
                    event.consume();
                } else if (event.getClickCount() == 1 && row.isSelected()
                        && !event.isControlDown() && !event.isShiftDown()
                        && auleTable.getSelectionModel().getSelectedItems().size() == 1) {
                    auleTable.getSelectionModel().clearSelection();
                    event.consume();
                }
            });
            return row;
        });

        BooleanBinding missingField = nomeField.textProperty().isEmpty()
                .or(edificioField.textProperty().isEmpty())
                .or(pianoField.textProperty().isEmpty())
                .or(capienzaField.textProperty().isEmpty());
        salvaButton.disableProperty().bind(missingField);

        aggiungiButton.setDisable(false);
        modificaButton.setDisable(true);
        rimuoviButton.setDisable(true);

        auleTable.getSelectionModel().getSelectedItems().addListener((ListChangeListener<Aula>) change -> {
            int count = auleTable.getSelectionModel().getSelectedItems().size();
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

        configuraCampoOrario(dispOraInizioField);
        configuraCampoOrario(dispOraFineField);
        configuraControlliFiltri();
        // 1. Tasto CANC sulla tabella -> elimina le aule selezionate
        auleTable.setOnKeyPressed(e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.DELETE && !auleTable.getSelectionModel().getSelectedItems().isEmpty()) {
                handleEliminaAula(null);
                e.consume();
            }
        });

        // 2. Tasti ESC e INVIO sul form Aggiungi/Modifica
        formOverlay.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                handleAnnullaForm(null);
                e.consume();
            } else if (e.getCode() == javafx.scene.input.KeyCode.ENTER && !salvaButton.isDisabled()) {
                handleSalvaAula(null);
                e.consume();
            }
        });

        // 3. Tasti ESC e INVIO sul form Filtri
        filtriOverlay.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                handleChiudiFiltroFiltri(null);
                e.consume();
            } else if (e.getCode() == javafx.scene.input.KeyCode.ENTER && !confermaFiltriButton.isDisabled()) {
                handleConfermaFiltri(null);
                e.consume();
            }
        });
    }

    /**
     * @brief Configura DatePicker (formato dd/MM/yyyy e blocco date passate) e il binding del pulsante di conferma.
     */
    private void configuraControlliFiltri() {
        dispDataPicker.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate date) {
                return (date != null) ? FORMATO_DATA_IT.format(date) : "";
            }

            @Override
            public LocalDate fromString(String string) {
                return (string != null && !string.trim().isEmpty())
                        ? LocalDate.parse(string.trim(), FORMATO_DATA_IT)
                        : null;
            }
        });

        dispDataPicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #eeeeee; -fx-text-fill: #999999;");
                }
            }
        });

        BooleanBinding nessunFiltroInserito = dispDataPicker.valueProperty().isNull()
                .and(dispOraInizioField.textProperty().isEmpty())
                .and(dispOraFineField.textProperty().isEmpty())
                .and(capienzaMinimaField.textProperty().isEmpty());
        confermaFiltriButton.disableProperty().bind(nessunFiltroInserito);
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
     * @brief Apre l'overlay per selezionare i filtri (fascia oraria e/o capienza minima).
     *
     * @param[in] event Evento generato dalla pressione del pulsante Filtri.
     */
    @FXML
    private void handleApriFiltri(ActionEvent event) {
        LocalDate dataIniziale = (filtroDataAttivo != null && !filtroDataAttivo.isBefore(LocalDate.now()))
                ? filtroDataAttivo
                : null;
        dispDataPicker.setValue(dataIniziale);

        dispOraInizioField.setText(filtroOraInizioAttiva != null ? FORMATO_ORA.format(filtroOraInizioAttiva) : "");
        dispOraFineField.setText(filtroOraFineAttiva != null ? FORMATO_ORA.format(filtroOraFineAttiva) : "");
        capienzaMinimaField.setText(filtroCapienzaMinimaAttiva > 0 ? String.valueOf(filtroCapienzaMinimaAttiva) : "");
        
        filtriOverlay.setVisible(true);
        filtriOverlay.setManaged(true);
        javafx.application.Platform.runLater(() -> capienzaMinimaField.requestFocus());
    }

    /**
     * @brief Chiude l'overlay dei filtri senza applicare modifiche.
     *
     * @param[in] event Evento generato dalla pressione del pulsante annulla.
     */
    @FXML
    private void handleChiudiFiltroFiltri(ActionEvent event) {
        filtriOverlay.setVisible(false);
        filtriOverlay.setManaged(false);
    }

    /**
     * @brief Verifica la validità dei filtri inseriti dall'utente (fascia oraria, capienza minima o entrambi) e li applica.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di conferma.
     */
    @FXML
    private void handleConfermaFiltri(ActionEvent event) {
        LocalDate data = dispDataPicker.getValue();
        String oraInizioStr = dispOraInizioField.getText() != null ? dispOraInizioField.getText().trim() : "";
        String oraFineStr = dispOraFineField.getText() != null ? dispOraFineField.getText().trim() : "";
        String capienzaStr = capienzaMinimaField.getText() != null ? capienzaMinimaField.getText().trim() : "";

        boolean hasOrario = (data != null || !oraInizioStr.isEmpty() || !oraFineStr.isEmpty());
        boolean hasCapienza = !capienzaStr.isEmpty();

        if (!hasOrario && !hasCapienza) {
            mostraErrore("Filtri mancanti", "Inserisci una fascia oraria completa, una capienza minima o entrambi.");
            return;
        }

        int capienzaMin = 0;
        if (hasCapienza) {
            try {
                capienzaMin = Integer.parseInt(capienzaStr);
                if (capienzaMin < 1) {
                    mostraErrore("Capienza non valida", "La capienza minima deve essere almeno 1.");
                    return;
                }
            } catch (NumberFormatException ex) {
                mostraErrore("Capienza non valida", "Inserisci un numero intero valido per la capienza minima.");
                return;
            }
        }

        LocalTime oraInizio = null;
        LocalTime oraFine = null;

        if (hasOrario) {
            if (data == null || oraInizioStr.isEmpty() || oraFineStr.isEmpty()) {
                mostraErrore("Fascia oraria incompleta", "Per filtrare per disponibilità compila data, ora di inizio e ora di fine.");
                return;
            }

            if (data.isBefore(LocalDate.now())) {
                mostraErrore("Data non valida", "Non puoi selezionare una data precedente ad oggi.");
                return;
            }

            try {
                oraInizio = LocalTime.parse(oraInizioStr, FORMATO_ORA);
                oraFine = LocalTime.parse(oraFineStr, FORMATO_ORA);

                if (data.isEqual(LocalDate.now()) && !oraInizio.isAfter(LocalTime.now())) {
                    mostraErrore("Orario non valido", "Per la data odierna l'ora di inizio deve essere successiva all'orario attuale ("
                            + FORMATO_ORA.format(LocalTime.now()) + ").");
                    return;
                }

                if (!oraFine.isAfter(oraInizio)) {
                    mostraErrore("Intervallo non valido", "L'ora di fine deve essere strettamente successiva all'ora di inizio.");
                    return;
                }
            } catch (DateTimeParseException ex) {
                mostraErrore("Formato orario non valido", "Inserisci gli orari nel formato HH:mm (es. 09:30, 14:15).");
                return;
            }
        }

        filtroDataAttivo = hasOrario ? data : null;
        filtroOraInizioAttiva = hasOrario ? oraInizio : null;
        filtroOraFineAttiva = hasOrario ? oraFine : null;
        filtroCapienzaMinimaAttiva = capienzaMin;

        StringBuilder testoBottone = new StringBuilder();
        StringBuilder testoStato = new StringBuilder("Aule filtratе: ");

        if (hasOrario) {
            String riepilogoOrario = FORMATO_DATA_IT.format(data) + " " + FORMATO_ORA.format(oraInizio) + "-" + FORMATO_ORA.format(oraFine);
            testoBottone.append(riepilogoOrario);
            testoStato.append("disponibili il ").append(FORMATO_DATA_IT.format(data))
                      .append(" dalle ").append(FORMATO_ORA.format(oraInizio))
                      .append(" alle ").append(FORMATO_ORA.format(oraFine));
        }

        if (hasCapienza) {
            if (hasOrario) {
                testoBottone.append(" | ");
                testoStato.append(" e ");
            }
            testoBottone.append("≥ ").append(capienzaMin).append(" posti");
            testoStato.append("con capienza minima di ").append(capienzaMin).append(" posti");
        }

        filtriButton.setText(testoBottone.toString());
        if (!filtriButton.getStyleClass().contains("btn-filtro-pillola-attivo")) {
            filtriButton.getStyleClass().add("btn-filtro-pillola-attivo");
        }
        resetFiltriButton.setVisible(true);
        resetFiltriButton.setManaged(true);

        filtriOverlay.setVisible(false);
        filtriOverlay.setManaged(false);
        aggiornaTabella();
    }

    /**
     * @brief Rimuove i filtri attivi e ripristina l'elenco completo delle aule.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di reset filtro.
     */
    @FXML
    private void handleResetFiltri(ActionEvent event) {
        filtroDataAttivo = null;
        filtroOraInizioAttiva = null;
        filtroOraFineAttiva = null;
        filtroCapienzaMinimaAttiva = 0;

        dispDataPicker.setValue(null);
        dispOraInizioField.clear();
        dispOraFineField.clear();
        capienzaMinimaField.clear();

        filtriButton.setText("Filtri");
        filtriButton.getStyleClass().remove("btn-filtro-pillola-attivo");
        resetFiltriButton.setVisible(false);
        resetFiltriButton.setManaged(false);

        aggiornaTabella();
    }

    /**
     * @brief Aggiorna gli elementi visualizzati nella tabella con l'elenco delle aule filtrate.
     */
    private void aggiornaTabella() {
        if (this.aulaService == null || aule == null) {
            return;
        }

        String testo = (cercaField != null && cercaField.getText() != null)
                ? cercaField.getText().trim()
                : "";

        List<String> idAuleOccupate = null;
        if (filtroDataAttivo != null && filtroOraInizioAttiva != null && filtroOraFineAttiva != null && prenotazioneService != null) {
            idAuleOccupate = new ArrayList<>();
            for (Prenotazione p : prenotazioneService.getTuttePrenotazioni().values()) {
                if (p.getData().equals(filtroDataAttivo)
                        && filtroOraInizioAttiva.isBefore(p.getOraFine())
                        && filtroOraFineAttiva.isAfter(p.getOraInizio())
                        && p.getAula() != null) {
                    idAuleOccupate.add(p.getAula().getId());
                }
            }
        }

        List<Aula> filtrate = aulaService.filtraAule(testo, filtroCapienzaMinimaAttiva, idAuleOccupate);
        aule.setAll(filtrate);
        if (statoFiltroLabel != null) {
            int totale = filtrate.size();
            String contatore = (totale == 1) ? "1 aula visualizzata" : totale + " aule visualizzate";

            boolean hasOrario = (filtroDataAttivo != null && filtroOraInizioAttiva != null && filtroOraFineAttiva != null);
            boolean hasCapienza = (filtroCapienzaMinimaAttiva > 0);
            boolean hasTesto = !testo.isEmpty();

            if (hasOrario || hasCapienza) {
                StringBuilder sb = new StringBuilder("Aule filtrate: ");
                if (hasOrario) {
                    sb.append("disponibili il ").append(FORMATO_DATA_IT.format(filtroDataAttivo))
                      .append(" dalle ").append(FORMATO_ORA.format(filtroOraInizioAttiva))
                      .append(" alle ").append(FORMATO_ORA.format(filtroOraFineAttiva));
                }
                if (hasCapienza) {
                    if (hasOrario) {
                        sb.append(" e ");
                    }
                    sb.append("con capienza minima di ").append(filtroCapienzaMinimaAttiva).append(" posti");
                }
                sb.append(" (").append(contatore).append(")");
                statoFiltroLabel.setText(sb.toString());
            } else if (hasTesto) {
                statoFiltroLabel.setText("Risultati ricerca: " + contatore);
            } else {
                statoFiltroLabel.setText(contatore + " — \"Seleziona un'aula dall'elenco per modificarla o eliminarla\"");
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
        nomeField.clear();
        edificioField.clear();
        capienzaField.clear();
        pianoField.clear();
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
        javafx.application.Platform.runLater(() -> nomeField.requestFocus());
    }

    /**
     * @brief Nasconde il pannello overlay del form e ripulisce i campi.
     */
    private void chiudiForm() {
        formOverlay.setVisible(false);
        formOverlay.setManaged(false);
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
     * @brief Apre il form vuoto per l'inserimento di una nuova aula.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di aggiunta.
     */
    @FXML
    private void handleAggiungiAula(ActionEvent event) {
        auleTable.getSelectionModel().clearSelection();
        modalitaModifica = false;
        clearFields();
        apriForm("Nuova Aula");
    }

    /**
     * @brief Gestisce l'eliminazione delle aule selezionate nella TableView e delle relative prenotazioni, previa conferma.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di rimozione.
     */
    @FXML
    private void handleEliminaAula(ActionEvent event) {
        List<Aula> selezionati = new ArrayList<>(auleTable.getSelectionModel().getSelectedItems());

        if (selezionati.isEmpty()) {
            mostraErrore("Nessuna selezione", "Seleziona almeno un'aula dalla tabella da eliminare.");
            return;
        }

        String messaggio = (selezionati.size() == 1)
                ? "Vuoi davvero eliminare l'aula " + selezionati.get(0).toString() + " e le relative prenotazioni?"
                : "Vuoi davvero eliminare le " + selezionati.size() + " aule selezionate e tutte le relative prenotazioni?";

        if (!confermaEliminazione("Conferma eliminazione", messaggio)) {
            return;
        }

        auleTable.getSelectionModel().clearSelection();

        try {
            for (Aula a : selezionati) {
                prenotazioneService.eliminaPrenotazioniPerAula(a.getId());
            }
            aulaService.eliminaAule(selezionati);
        } catch (ValidazioneException ex) {
            this.mostraErrore("ELIMINAZIONE FALLITA", ex.getMessage());
        } catch (DatabaseNonTrovatoException ex) {
            if (mainController != null) {
                mainController.gestisciDatabaseMancante();
            }
        }

        aggiornaTabella();
        clearFields();
    }

    /**
     * @brief Filtra l'elenco delle aule visualizzate in tabella in base al testo inserito.
     *
     * @param[in] event Evento generato dall'interazione con il campo di ricerca.
     */
    @FXML
    private void handleCercaAula(ActionEvent event) {
        aggiornaTabella();
    }

    /**
     * @brief Seleziona tutti gli elementi presenti nella tabella.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di selezione di tutti gli elementi.
     */
    @FXML
    private void handleSelezionaTutti(ActionEvent event) {
        if (aule.isEmpty()) {
            return;
        }
        if (auleTable.getSelectionModel().getSelectedItems().size() == aule.size()) {
            auleTable.getSelectionModel().clearSelection();
        } else {
            auleTable.getSelectionModel().selectAll();
        }
    }

    /**
     * @brief Prepara e apre il form caricando i dati dell'aula selezionata per consentirne la modifica.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di modifica.
     */
    @FXML
    private void handleModificaAula(ActionEvent event) {
        Aula a = auleTable.getSelectionModel().getSelectedItem();

        if (a == null) {
            mostraErrore("Nessuna selezione", "Seleziona un'aula della tabella per modificarla.");
            return;
        }

        modalitaModifica = true;
        nomeField.setText(a.getNome());
        edificioField.setText(a.getEdificio());
        pianoField.setText(String.valueOf(a.getPiano()));
        capienzaField.setText(String.valueOf(a.getCapienza()));
        apriForm("Modifica Aula");
    }

    /**
     * @brief Conferma e salva i dati inseriti nel form, creando una nuova aula o aggiornando quella selezionata.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di conferma del form.
     */
    @FXML
    private void handleSalvaAula(ActionEvent event) {
        try {
            String nome = nomeField.getText().trim();
            String edificio = edificioField.getText().trim();
            int piano = Integer.parseInt(pianoField.getText().trim());
            int capienza = Integer.parseInt(capienzaField.getText().trim());

            if (modalitaModifica) {
                Aula a = auleTable.getSelectionModel().getSelectedItem();
                if (a == null) {
                    mostraErrore("Nessuna selezione", "Seleziona un'aula dalla tabella prima di salvare le modifiche.");
                    return;
                }
                Aula aulaAggiornata = aulaService.modificaAula(nome, edificio, piano, capienza, a);
                if (prenotazioneService != null) {
                    prenotazioneService.aggiornaAulaNellePrenotazioni(aulaAggiornata);
                }
            } else {
                aulaService.aggiungiAula(nome, edificio, piano, capienza);
            }

            aggiornaTabella();
            chiudiForm();

        } catch (NumberFormatException | ValidazioneException | DatoDuplicatoException ex) {
            mostraErrore("Errore:", ex.getMessage());
        } catch (DatabaseNonTrovatoException ex) {
            if (mainController != null) {
                mainController.gestisciDatabaseMancante();
            }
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