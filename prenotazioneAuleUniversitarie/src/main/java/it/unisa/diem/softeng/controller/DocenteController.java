/**
 * @file DocenteController.java
 * @brief Definizione della classe DocenteController.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.controller;

import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.service.DocenteService;
import it.unisa.diem.softeng.service.PrenotazioneService;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.application.Platform;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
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
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;

/**
 * @brief Controller della vista dedicata alla gestione dei docenti.
 *
 * Gestisce le interazioni dell'utente con l'interfaccia grafica (tabella, form a comparsa di inserimento/modifica
 * e barra di ricerca), delegando la logica di business ai rispettivi Service.
 */
public class DocenteController {

    @FXML private TableView<Docente> docentiTable; /**< Tabella per la visualizzazione dell'elenco dei docenti. */
    @FXML private TableColumn<Docente, String> nomeCln; /**< Colonna della tabella relativa al nome del docente. */
    @FXML private TableColumn<Docente, String> cognomeCln; /**< Colonna della tabella relativa al cognome del docente. */
    @FXML private TableColumn<Docente, String> emailCln; /**< Colonna della tabella relativa all'indirizzo email istituzionale del docente. */
    @FXML private TextField nomeField; /**< Campo di testo per l'inserimento del nome del docente. */
    @FXML private TextField cognomeField; /**< Campo di testo per l'inserimento del cognome del docente. */
    @FXML private TextField cercaField; /**< Campo di testo per la ricerca e il filtraggio dei docenti. */
    @FXML private Button clearCercaButton; /**< Pulsante per svuotare rapidamente il campo di ricerca testuale. */
    @FXML private Label statoFiltroLabel; /**< Etichetta informativa sopra la tabella. */
    @FXML private Button selezionaTuttiButton; /**< Pulsante per selezionare tutti i docenti presenti nella tabella. */
    @FXML private Button rimuoviButton; /**< Pulsante per eliminare i docenti selezionati. */
    @FXML private Button modificaButton; /**< Pulsante per aprire il form di modifica del docente selezionato. */
    @FXML private Button aggiungiButton; /**< Pulsante per aprire il form di creazione di un nuovo docente. */
    @FXML private Button salvaButton; /**< Pulsante per confermare il salvataggio dei dati inseriti nel form. */
    @FXML private Button svuotaButton; /**< Pulsante per svuotare i campi del form. */
    @FXML private Button annullaButton; /**< Pulsante per annullare e chiudere il form. */
    @FXML private Button indietroButton; /**< Pulsante per tornare alla schermata precedente. */
    @FXML private StackPane formOverlay; /**< Pannello overlay a comparsa per il form di inserimento e modifica. */
    @FXML private Label formTitoloLabel; /**< Etichetta del titolo del form a comparsa. */

    private DocenteService docenteService; /**< Riferimento al service per la gestione dei docenti. */
    private PrenotazioneService prenotazioneService; /**< Riferimento al service per la gestione delle prenotazioni collegate. */
    private ObservableList<Docente> docenti; /**< Lista osservabile dei docenti mostrati nella tabella. */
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
     * @param[in] docenteService Service per la gestione delle operazioni sui docenti.
     * @param[in] prenotazioneService Service per la gestione delle prenotazioni associate ai docenti.
     */
    public void setServices(DocenteService docenteService, PrenotazioneService prenotazioneService) {
        this.docenteService = docenteService;
        this.prenotazioneService = prenotazioneService;
        aggiornaTabella();
    }

    /**
     * @brief Inizializza i componenti dell'interfaccia grafica al caricamento della vista FXML.
     */
    public void initialize() {
        docenti = FXCollections.observableArrayList();
        docentiTable.setItems(docenti);
        docentiTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        indietroButton.setCancelButton(true);
        
        clearCercaButton.visibleProperty().bind(cercaField.textProperty().isNotEmpty());
        clearCercaButton.managedProperty().bind(cercaField.textProperty().isNotEmpty());

        emailCln.setCellValueFactory(new PropertyValueFactory<>("email"));
        nomeCln.setCellValueFactory(new PropertyValueFactory<>("nome"));
        cognomeCln.setCellValueFactory(new PropertyValueFactory<>("cognome"));

        forzaMaiuscolo(nomeField);
        forzaMaiuscolo(cognomeField);
        forzaMaiuscolo(cercaField);

        cercaField.textProperty().addListener((obs, oldVal, newVal) -> aggiornaTabella());

        docentiTable.setRowFactory(tv -> {
            TableRow<Docente> row = new TableRow<>();
            row.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
                if (row.isEmpty()) {
                    return;
                }
                if (event.getClickCount() == 2) {
                    docentiTable.getSelectionModel().clearAndSelect(row.getIndex());
                    handleModificaDocente(null);
                    event.consume();
                } else if (event.getClickCount() == 1 && row.isSelected()
                        && !event.isControlDown() && !event.isShiftDown()
                        && docentiTable.getSelectionModel().getSelectedItems().size() == 1) {
                    docentiTable.getSelectionModel().clearSelection();
                    event.consume();
                }
            });
            return row;
        });

        BooleanBinding missingField = nomeField.textProperty().isEmpty()
                .or(cognomeField.textProperty().isEmpty());
        salvaButton.disableProperty().bind(missingField);

        aggiungiButton.setDisable(false);
        modificaButton.setDisable(true);
        rimuoviButton.setDisable(true);

        docentiTable.getSelectionModel().getSelectedItems().addListener((ListChangeListener<Docente>) change -> {
            int count = docentiTable.getSelectionModel().getSelectedItems().size();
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

        docentiTable.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.DELETE && !docentiTable.getSelectionModel().getSelectedItems().isEmpty()) {
                handleEliminaDocente(null);
                e.consume();
            }
        });

        formOverlay.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                handleAnnullaForm(null);
                e.consume();
            } else if (e.getCode() == KeyCode.ENTER && !salvaButton.isDisabled()) {
                handleSalvaDocente(null);
                e.consume();
            }
        });
    }

    /**
     * @brief Ripulisce i campi del form di inserimento/modifica.
     */
    public void clearFields() {
        nomeField.clear();
        cognomeField.clear();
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
     * @brief Aggiorna gli elementi visualizzati nella tabella con l'elenco dei docenti ordinati per cognome.
     */
    private void aggiornaTabella() {
        if (this.docenteService == null || docenti == null) {
            return;
        }

        String testo = (cercaField != null && cercaField.getText() != null)
                ? cercaField.getText().trim()
                : "";

        List<Docente> filtrati = docenteService.cercaDocenti(testo);
        docenti.setAll(filtrati);

        if (statoFiltroLabel != null) {
            int totale = filtrati.size();
            String contatore = (totale == 1) ? "1 docente visualizzato" : totale + " docenti visualizzati";
            boolean hasTesto = !testo.isEmpty();

            if (hasTesto) {
                statoFiltroLabel.setText("Risultati ricerca: " + contatore);
            } else {
                statoFiltroLabel.setText(contatore + " — \"Seleziona un docente dall'elenco per modificarlo o eliminarlo\"");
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
        Platform.runLater(() -> nomeField.requestFocus());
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
     * @brief Conferma e salva i dati inseriti nel form, creando un nuovo docente o aggiornando quello selezionato.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di conferma del form.
     */
    @FXML
    private void handleSalvaDocente(ActionEvent event) {
        try {
            String nome = nomeField.getText().trim();
            String cognome = cognomeField.getText().trim();

            if (modalitaModifica) {
                Docente d = docentiTable.getSelectionModel().getSelectedItem();
                if (d == null) {
                    mostraErrore("Nessuna selezione", "Seleziona un docente dalla tabella prima di salvare le modifiche.");
                    return;
                }
                String vecchiaEmail = d.getEmail();
                Docente docenteAggiornato = docenteService.modificaDocente(nome, cognome, d);
                if (prenotazioneService != null) {
                    prenotazioneService.aggiornaDocenteNellePrenotazioni(vecchiaEmail, docenteAggiornato);
                }
            } else {
                docenteService.aggiungiDocente(nome, cognome);
            }

            aggiornaTabella();
            chiudiForm();

        } catch (ValidazioneException ex) {
            mostraErrore("Errore:", ex.getMessage());
        } catch (DatabaseNonTrovatoException ex) {
            if (mainController != null) {
                mainController.gestisciDatabaseMancante();
            }
        }
    }

    /**
     * @brief Gestisce l'eliminazione del docente selezionato nella TableView e delle relative prenotazioni, previa conferma.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di rimozione.
     */
    @FXML
    private void handleEliminaDocente(ActionEvent event) {
        List<Docente> selezionati = new ArrayList<>(docentiTable.getSelectionModel().getSelectedItems());

        if (selezionati.isEmpty()) {
            mostraErrore("Nessuna selezione", "Seleziona almeno un docente dalla tabella da eliminare.");
            return;
        }

        String messaggio = (selezionati.size() == 1)
                ? "Vuoi davvero eliminare il docente " + selezionati.get(0).getCognome() + " " + selezionati.get(0).getNome()
                  + " (" + selezionati.get(0).getEmail() + ") e le relative prenotazioni?"
                : "Vuoi davvero eliminare i " + selezionati.size() + " docenti selezionati e tutte le relative prenotazioni?";

        if (!confermaEliminazione("Conferma eliminazione", messaggio)) {
            return;
        }

        docentiTable.getSelectionModel().clearSelection();
        try {
            for (Docente d : selezionati) {
                prenotazioneService.eliminaPrenotazioniPerDocente(d.getEmail());
            }
            docenteService.eliminaDocenti(selezionati);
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
     * @brief Filtra l'elenco dei docenti visualizzati in tabella in base al cognome o al nome inserito.
     *
     * @param[in] event Evento generato dall'interazione con il campo di ricerca.
     */
    @FXML
    private void handleCercaDocente(ActionEvent event) {
        aggiornaTabella();
    }

    /**
     * @brief Seleziona tutti gli elementi presenti nella tabella.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di selezione di tutti gli elementi.
     */
    @FXML
    private void handleSelezionaTutti(ActionEvent event) {
        if (docenti.isEmpty()) {
            return;
        }
        if (docentiTable.getSelectionModel().getSelectedItems().size() == docenti.size()) {
            docentiTable.getSelectionModel().clearSelection();
        } else {
            docentiTable.getSelectionModel().selectAll();
        }
    }

    /**
     * @brief Apre il form vuoto per l'inserimento di un nuovo docente.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di aggiunta.
     */
    @FXML
    private void handleAggiungiDocente(ActionEvent event) {
        docentiTable.getSelectionModel().clearSelection();
        modalitaModifica = false;
        clearFields();
        apriForm("Nuovo Docente");
    }

    /**
     * @brief Prepara e apre il form caricando i dati del docente selezionato per consentirne la modifica.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di modifica.
     */
    @FXML
    private void handleModificaDocente(ActionEvent event) {
        Docente d = docentiTable.getSelectionModel().getSelectedItem();

        if (d == null) {
            mostraErrore("Nessuna selezione", "Seleziona un docente dalla tabella per modificarlo.");
            return;
        }

        modalitaModifica = true;
        nomeField.setText(d.getNome());
        cognomeField.setText(d.getCognome());
        apriForm("Modifica Docente");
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
