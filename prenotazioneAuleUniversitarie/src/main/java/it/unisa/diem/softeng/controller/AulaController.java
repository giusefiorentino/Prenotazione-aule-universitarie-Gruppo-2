/**
 * @file AulaController.java
 * @brief Definizione della classe AulaController.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.controller;

import it.unisa.diem.softeng.exception.DatoDuplicatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.service.AulaService;
import it.unisa.diem.softeng.service.PrenotazioneService;
import java.util.Optional;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.collections.ListChangeListener;

/**
 * @brief Controller della vista dedicata alla gestione delle aule.
 *
 * Gestisce le interazioni dell'utente con l'interfaccia grafica (tabella, form a comparsa di inserimento/modifica
 * e barra di ricerca), delegando la logica di business ai rispettivi Service.
 */
public class AulaController {

    @FXML private TableView<Aula> auleTable; /**< Tabella per la visualizzazione dell'elenco delle aule. */
    @FXML private TableColumn<Aula, String> nomeCln; /**< Colonna della tabella relativa al nome dell'aula. */
    @FXML private TableColumn<Aula, String> edificioCln; /**< Colonna della tabella relativa all'edificio dell'aula. */
    @FXML private TableColumn<Aula, Integer> pianoCln; /**< Colonna della tabella relativa al piano dell'aula. */
    @FXML private TableColumn<Aula, Integer> capienzaCln; /**< Colonna della tabella relativa alla capienza dell'aula. */
    @FXML private TextField nomeField; /**< Campo di testo per l'inserimento del nome dell'aula. */
    @FXML private TextField edificioField; /**< Campo di testo per l'inserimento dell'edificio. */
    @FXML private TextField pianoField; /**< Campo di testo per l'inserimento del piano. */
    @FXML private TextField capienzaField; /**< Campo di testo per l'inserimento della capienza. */
    @FXML private TextField cercaField; /**< Campo di testo per la ricerca e il filtraggio delle aule. */
    @FXML private Button selezionaTuttiButton; /**< Pulsante per selezionare tutte le aule presenti nella tabella*/
    @FXML private Button rimuoviButton; /**< Pulsante per eliminare le aula selezionate. */
    @FXML private Button modificaButton; /**< Pulsante per aprire il form di modifica dell'aula selezionata. */
    @FXML private Button aggiungiButton; /**< Pulsante per aprire il form di creazione di una nuova aula. */
    @FXML private Button salvaButton; /**< Pulsante per confermare il salvataggio dei dati inseriti nel form. */
    @FXML private Button svuotaButton; /**< Pulsante per svuotare i campi del form. */
    @FXML private Button annullaButton; /**< Pulsante per annullare e chiudere il form. */
    @FXML private Button indietroButton; /**< Pulsante per tornare alla schermata precedente. */
    @FXML private StackPane formOverlay; /**< Pannello overlay a comparsa per il form di inserimento e modifica. */
    @FXML private Label formTitoloLabel; /**< Etichetta del titolo del form a comparsa. */

    private AulaService aulaService; /**< Riferimento al service per la gestione delle aule. */
    private PrenotazioneService prenotazioneService; /**< Riferimento al service per la gestione delle prenotazioni collegate. */
    private ObservableList<Aula> aule; /**< Lista osservabile delle aule mostrate nella tabella. */
    private MainController mainController; /**< Riferimento al controller principale per la navigazione tra viste. */
    private boolean modalitaModifica; /**< Indica se il form aperto è in modalità modifica (true) o nuova creazione (false). */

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

        nomeCln.setCellValueFactory(new PropertyValueFactory<>("nome"));
        edificioCln.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        pianoCln.setCellValueFactory(new PropertyValueFactory<>("piano"));
        capienzaCln.setCellValueFactory(new PropertyValueFactory<>("capienza"));
        
        forzaMaiuscolo(nomeField);
        forzaMaiuscolo(edificioField);
        forzaMaiuscolo(cercaField);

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

        auleTable.getSelectionModel().getSelectedItems().addListener((javafx.collections.ListChangeListener<Aula>) change -> {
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
    }

    /**
     * @brief Aggiorna gli elementi visualizzati nella tabella con l'elenco completo delle aule.
     */
    private void aggiornaTabella() {
        if (this.aulaService != null && aule != null) {
            aule.setAll(aulaService.getTutteAule().values());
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
        java.util.List<Aula> selezionate = new java.util.ArrayList<>(auleTable.getSelectionModel().getSelectedItems());

        if (selezionate.isEmpty()) {
            mostraErrore("Nessuna selezione", "Seleziona almeno un'aula dalla tabella da eliminare.");
            return;
        }

        String messaggio = (selezionate.size() == 1)
                ? "Vuoi davvero eliminare l'aula " + selezionate.get(0).getNome() + " e le relative prenotazioni?"
                : "Vuoi davvero eliminare le " + selezionate.size() + " aule selezionate e tutte le relative prenotazioni?";

        if (!confermaEliminazione("Conferma eliminazione", messaggio)) {
            return;
        }

        try {
            for (Aula a : selezionate) {
                prenotazioneService.cancellaPrenotazioniPerAula(a.getId());
                aulaService.eliminaAula(a);
            }

            aggiornaTabella();
            clearFields();

        } catch (ValidazioneException ex) {
            mostraErrore("Errore:", ex.getMessage());
        }
    }

    /**
     * @brief Filtra l'elenco delle aule visualizzate in tabella in base al testo inserito.
     *
     * @param[in] event Evento generato dall'interazione con il campo di ricerca.
     */
    @FXML
    private void handleCercaAula(ActionEvent event) {
        String testo = (cercaField != null && cercaField.getText() != null)
                ? cercaField.getText().trim()
                : "";

        aule.setAll(aulaService.cercaAule(testo, 0));
    }
    
    /**
     * @brief Seleziona tutti gli elementi presenti nella tabella
     * 
     * @param[in] event Evento generato dalla pressione del pulsante di selezione di tutti gli elementi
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

