/**
 * @file DocenteController.java
 * @brief Definizione della classe DocenteController.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.controller;

import it.unisa.diem.softeng.exception.DatoDuplicatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.service.DocenteService;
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
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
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
    @FXML private TextField emailField; /**< Campo di testo per la visualizzazione dell'indirizzo email istituzionale del docente. */
    @FXML private TextField nomeField; /**< Campo di testo per l'inserimento del nome del docente. */
    @FXML private TextField cognomeField; /**< Campo di testo per l'inserimento del cognome del docente. */
    @FXML private TextField cercaField; /**< Campo di testo per la ricerca e il filtraggio dei docenti. */
    @FXML private Button rimuoviButton; /**< Pulsante per eliminare il docente selezionato. */
    @FXML private Button modificaButton; /**< Pulsante per aprire il form di modifica del docente selezionato. */
    @FXML private Button aggiungiButton; /**< Pulsante per aprire il form di creazione di un nuovo docente. */
    @FXML private Button salvaButton; /**< Pulsante per confermare il salvataggio dei dati inseriti nel form. */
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
        docentiTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        emailCln.setCellValueFactory(new PropertyValueFactory<>("email"));
        nomeCln.setCellValueFactory(new PropertyValueFactory<>("nome"));
        cognomeCln.setCellValueFactory(new PropertyValueFactory<>("cognome"));

        if (emailField != null) {
            emailField.setEditable(false); // L'email istituzionale è generata e gestita dal service
        }

        // Il pulsante conferma nel form si abilita solo quando nome e cognome sono compilati
        BooleanBinding missingField = nomeField.textProperty().isEmpty()
                .or(cognomeField.textProperty().isEmpty());
        salvaButton.disableProperty().bind(missingField);

        // Stato iniziale dei bottoni laterali: aggiungi sempre attivo, modifica ed elimina disattivati
        aggiungiButton.setDisable(false);
        modificaButton.setDisable(true);
        rimuoviButton.setDisable(true);

        // Aggiorna stato e colori dei pulsanti modifica ed elimina in base alla selezione nella tabella
        docentiTable.getSelectionModel().selectedItemProperty().addListener((obs, vecchiaSelezione, nuovaSelezione) -> {
            boolean selezionato = (nuovaSelezione != null);
            modificaButton.setDisable(!selezionato);
            rimuoviButton.setDisable(!selezionato);

            if (selezionato) {
                if (!modificaButton.getStyleClass().contains("btn-modifica-attivo")) {
                    modificaButton.getStyleClass().add("btn-modifica-attivo");
                }
                if (!rimuoviButton.getStyleClass().contains("btn-elimina-attivo")) {
                    rimuoviButton.getStyleClass().add("btn-elimina-attivo");
                }
            } else {
                modificaButton.getStyleClass().remove("btn-modifica-attivo");
                rimuoviButton.getStyleClass().remove("btn-elimina-attivo");
            }
        });
    }

    /**
     * @brief Ripulisce i campi del form di inserimento/modifica.
     */
    public void clearFields() {
        if (emailField != null) {
            emailField.clear();
        }
        nomeField.clear();
        cognomeField.clear();
    }

    /**
     * @brief Aggiorna gli elementi visualizzati nella tabella con l'elenco dei docenti ordinati per cognome.
     */
    private void aggiornaTabella() {
        if (this.docenteService != null && docenti != null) {
            docenti.setAll(docenteService.getDocentiOrdinatiPerCognome());
        }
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
                docenteService.modificaDocente(nome, cognome, d);
            } else {
                docenteService.aggiungiDocente(nome, cognome);
            }

            aggiornaTabella();
            chiudiForm();

        } catch (ValidazioneException | DatoDuplicatoException ex) {
            mostraErrore("Errore:", ex.getMessage());
        }
    }

    /**
     * @brief Gestisce l'eliminazione del docente selezionato nella TableView e delle relative prenotazioni, previa conferma.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di rimozione.
     */
    @FXML
    private void handleEliminaDocente(ActionEvent event) {
        Docente d = docentiTable.getSelectionModel().getSelectedItem();

        if (d == null) {
            mostraErrore("Nessuna selezione", "Seleziona un docente dalla tabella da eliminare.");
            return;
        }

        if (!confermaEliminazione("Conferma eliminazione", "Vuoi davvero eliminare il docente " + d.getCognome() + " " + d.getNome()
                + " (" + d.getEmail() + ") e le relative prenotazioni?")) {
            return;
        }

        try {
            prenotazioneService.cancellaPrenotazioniPerDocente(d.getEmail());
            docenteService.eliminaDocente(d);

            aggiornaTabella();
            clearFields();

        } catch (ValidazioneException ex) {
            mostraErrore("Errore:", ex.getMessage());
        }
    }

    /**
     * @brief Filtra l'elenco dei docenti visualizzati in tabella in base al cognome o al nome inserito.
     *
     * @param[in] event Evento generato dall'interazione con il campo di ricerca.
     */
    @FXML
    private void handleCercaDocente(ActionEvent event) {
        String testo = (cercaField != null && cercaField.getText() != null)
                ? cercaField.getText().trim()
                : "";

        docenti.setAll(docenteService.cercaDocenti(testo));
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
        if (emailField != null) {
            emailField.setText(d.getEmail());
        }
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