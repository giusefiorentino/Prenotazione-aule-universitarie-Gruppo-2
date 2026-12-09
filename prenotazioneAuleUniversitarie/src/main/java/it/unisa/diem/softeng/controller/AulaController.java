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
import javafx.scene.control.Alert;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * @brief Controller della vista dedicata alla gestione delle aule.
 *
 * Gestisce le interazioni dell'utente con l'interfaccia grafica (tabella, form di inserimento/modifica
 * e barra di ricerca), delegando la logica di business ai rispettivi Service.
 */
public class AulaController {

    @FXML private TableView<Aula> auleTable; /**< Tabella per la visualizzazione dell'elenco delle aule. */
    @FXML private TableColumn<Aula, String> nomeCln; /**< Colonna della tabella relativa al nome dell'aula. */
    @FXML private TableColumn<Aula, String> idCln; /**< Colonna della tabella relativa al codice identificativo dell'aula. */
    @FXML private TableColumn<Aula, String> edificioCln; /**< Colonna della tabella relativa all'edificio dell'aula. */
    @FXML private TableColumn<Aula, Integer> pianoCln; /**< Colonna della tabella relativa al piano dell'aula. */
    @FXML private TableColumn<Aula, Integer> capienzaCln; /**< Colonna della tabella relativa alla capienza dell'aula. */
    @FXML private TextField codiceField; /**< Campo di testo per la visualizzazione del codice identificativo dell'aula. */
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
    private ObservableList<Aula> aule; /**< Lista osservabile delle aule mostrate nella tabella. */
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

        nomeCln.setCellValueFactory(new PropertyValueFactory<>("nome"));
        idCln.setCellValueFactory(new PropertyValueFactory<>("id"));
        edificioCln.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        pianoCln.setCellValueFactory(new PropertyValueFactory<>("piano"));
        capienzaCln.setCellValueFactory(new PropertyValueFactory<>("capienza"));

        if (codiceField != null) {
            codiceField.setEditable(false); // L'ID è generato automaticamente da AulaService
        }

        // Bindings per abilitare/disabilitare i pulsanti in base allo stato del form e della tabella
        BooleanBinding missingField = nomeField.textProperty().isEmpty().or(edificioField.textProperty().isEmpty())
                .or(pianoField.textProperty().isEmpty()).or(capienzaField.textProperty().isEmpty());

        BooleanBinding nessunaSelezione = auleTable.getSelectionModel().selectedItemProperty().isNull();
        aggiungiButton.disableProperty().bind(missingField);
        modificaButton.disableProperty().bind(nessunaSelezione);
        rimuoviButton.disableProperty().bind(nessunaSelezione);
        salvaButton.setDisable(true);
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
     * @brief Ripulisce i campi del form e disabilita il pulsante di salvataggio.
     */
    public void clearFields() {
        nomeField.clear();
        codiceField.clear();
        edificioField.clear();
        capienzaField.clear();
        pianoField.clear();
        salvaButton.setDisable(true);
    }

    /**
     * @brief Gestisce l'aggiunta di una nuova aula leggendo i dati dai campi del form.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di aggiunta.
     */
    @FXML
    private void handleAggiungiAula(ActionEvent event) {
        try {
            String nome = nomeField.getText().trim();
            String edificio = edificioField.getText().trim();
            int piano = Integer.parseInt(pianoField.getText().trim());
            int capienza = Integer.parseInt(capienzaField.getText().trim());

            // Delega al service validazione, generazione ID e salvataggio
            aulaService.aggiungiAula(nome, edificio, piano, capienza);

            aggiornaTabella();
            clearFields();

        } catch (NumberFormatException | ValidazioneException | DatoDuplicatoException ex) {
            mostraErrore("Errore:", ex.getMessage());
        }
    }

    /**
     * @brief Gestisce l'eliminazione dell'aula selezionata nella TableView e delle relative prenotazioni, previa conferma.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di rimozione.
     */
    @FXML
    private void handleEliminaAula(ActionEvent event) {
        Aula a = auleTable.getSelectionModel().getSelectedItem();

        if (a == null) {
            mostraErrore("Nessuna selezione", "Seleziona un'aula della tabella da eliminare.");
            return;
        }

        if (!confermaEliminazione("Conferma eliminazione", "Vuoi davvero eliminare l'aula " + a.getNome()
                + " (" + a.getId() + ") e le relative prenotazioni?")) {
            return;
        }

        try {
            prenotazioneService.cancellaPrenotazioniPerAula(a.getId());
            aulaService.eliminaAula(a);

            aggiornaTabella();
            clearFields();

        } catch (ValidazioneException ex) {
            mostraErrore("Errore:", ex.getMessage());
        }
    }

    /**
     * @brief Filtra l'elenco delle aule visualizzate in tabella in base al testo inserito.
     *
     * @param[in] event Evento generato dall'interazione con il campo o pulsante di ricerca.
     */
    @FXML
    private void handleCercaAula(ActionEvent event) {
        String testo = (cercaField != null && cercaField.getText() != null)
                ? cercaField.getText().trim()
                : "";

        aule.setAll(aulaService.cercaAule(testo, 0));
    }

    /**
     * @brief Prepara il form caricando i dati dell'aula selezionata per consentirne la modifica.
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

        if (codiceField != null) {
            codiceField.setText(a.getId());
        }
        nomeField.setText(a.getNome());
        edificioField.setText(a.getEdificio());
        pianoField.setText(String.valueOf(a.getPiano()));
        capienzaField.setText(String.valueOf(a.getCapienza()));
        salvaButton.setDisable(false);
    }

    /**
     * @brief Conferma e salva le modifiche apportate ai dati dell'aula selezionata.
     *
     * @param[in] event Evento generato dalla pressione del pulsante di salvataggio.
     */
    @FXML
    private void handleSalvaAula(ActionEvent event) {
        Aula a = auleTable.getSelectionModel().getSelectedItem();

        if (a == null) {
            mostraErrore("Nessuna selezione", "Seleziona un'aula dalla tabella prima di salvare le modifiche.");
            return;
        }

        try {
            String nome = nomeField.getText().trim();
            String edificio = edificioField.getText().trim();
            int piano = Integer.parseInt(pianoField.getText().trim());
            int capienza = Integer.parseInt(capienzaField.getText().trim());

            aulaService.modificaAula(nome, edificio, piano, capienza, a);
            aggiornaTabella();
            clearFields();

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