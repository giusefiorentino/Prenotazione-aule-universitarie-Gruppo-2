/**
 * @file MainController.java
 * @brief Definizione della classe MainController.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.controller;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.dao.implementazione.AulaDAO;
import it.unisa.diem.softeng.dao.implementazione.DocenteDAO;
import it.unisa.diem.softeng.dao.implementazione.PrenotazioneDAO;
import it.unisa.diem.softeng.service.AulaService;
import it.unisa.diem.softeng.service.DocenteService;
import it.unisa.diem.softeng.service.PrenotazioneService;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.prefs.Preferences;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

/**
 * @brief Controller principale dell'applicazione.
 *
 * Gestisce la selezione persistente del percorso del database, il layout principale
 * e la navigazione tra le diverse viste (Aule, Docenti, Prenotazioni).
 */
public class MainController {

    private static final String PREF_DB_PATH = "db_file_path"; /**< Chiave delle preferenze utente per ricordare il percorso del database. */

    @FXML private VBox homeBox; /**< Contenitore della schermata iniziale (titolo, sottotitolo e pulsanti). */
    @FXML private StackPane contenitoreCentrale; /**< Pannello contenitore centrale in cui vengono caricate dinamicamente le diverse viste. */
    @FXML private Button auleBtn; /**< Pulsante di accesso alla gestione aule. */
    @FXML private Button docentiBtn; /**< Pulsante di accesso alla gestione docenti. */
    @FXML private Button prenotazioniBtn; /**< Pulsante di accesso alla gestione prenotazioni. */
    @FXML private Button scegliPercorsoBtn; /**< Pulsante per scegliere o cambiare la cartella di salvataggio del database. */

    private Stage primaryStage; /**< Finestra principale dell'applicazione, usata dal DirectoryChooser. */
    private AulaService aulaService; /**< Riferimento al service condiviso per la gestione delle aule. */
    private DocenteService docenteService; /**< Riferimento al service condiviso per la gestione dei docenti. */
    private PrenotazioneService prenotazioneService; /**< Riferimento al service condiviso per la gestione delle prenotazioni. */
    private String percorsoDbCorrente; /**< Percorso completo del file database attualmente in uso. */

    /**
     * @brief Imposta lo Stage principale per aprire finestre di dialogo di sistema.
     *
     * @param[in] primaryStage Finestra principale dell'applicazione.
     */
    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    /**
     * @brief Inietta le istanze dei Service condivisi nell'applicazione.
     *
     * @param[in] aulaService Service per la gestione delle operazioni sulle aule.
     * @param[in] docenteService Service per la gestione delle operazioni sui docenti.
     * @param[in] prenotazioneService Service per la gestione delle operazioni sulle prenotazioni.
     */
    public void setServices(AulaService aulaService, DocenteService docenteService, PrenotazioneService prenotazioneService) {
        this.aulaService = aulaService;
        this.docenteService = docenteService;
        this.prenotazioneService = prenotazioneService;
    }

    /**
     * @brief Ripristina la vista iniziale svuotando il contenitore centrale e mostrando la home.
     */
    public void mostraHome() {
        contenitoreCentrale.getChildren().clear();
        contenitoreCentrale.setVisible(false);
        contenitoreCentrale.setManaged(false);
        setHomeVisible(true);
    }

    /**
     * @brief Inizializza la vista principale configurando il ridimensionamento della home
     *        e caricando automaticamente l'eventuale percorso database già salvato.
     */
    @FXML
    public void initialize() {
        javafx.beans.value.ChangeListener<Number> homeScaleListener = (obs, oldVal, newVal) -> {
            if (homeBox.getScene() != null) {
                double scaleX = homeBox.getScene().getWidth() / 960.0;
                double scaleY = homeBox.getScene().getHeight() / 540.0;
                double scale = Math.min(scaleX, scaleY);
                homeBox.setScaleX(scale);
                homeBox.setScaleY(scale);
            }
        };

        homeBox.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.widthProperty().addListener(homeScaleListener);
                newScene.heightProperty().addListener(homeScaleListener);
            }
        });

        Preferences prefs = Preferences.userNodeForPackage(MainController.class);
        String percorsoSalvato = prefs.get(PREF_DB_PATH, null);
        if (percorsoSalvato != null && !percorsoSalvato.trim().isEmpty()) {
            File fileDb = new File(percorsoSalvato);
            if (fileDb.getParentFile() != null && fileDb.getParentFile().exists()) {
                inizializzaDatabase(percorsoSalvato);
            }
        }
    }

    /**
     * @brief Apre un selettore di cartelle partendo dalla cartella corrente (o da quella standard)
     *        per scegliere dove salvare/caricare il file prenotazioni.db.
     */
    /**
     * @brief Apre un selettore di cartelle per scegliere dove salvare/caricare prenotazioni.db.
     *        Se è già presente un database attivo, permette di spostarlo nella nuova cartella
     *        oppure di crearne/aprirne uno nuovo lasciando intatto il precedente.
     */
    @FXML
    private void handleScegliPercorsoDatabase() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Seleziona la cartella per il database delle prenotazioni");

        File cartellaIniziale = null;
        if (percorsoDbCorrente != null) {
            File parent = new File(percorsoDbCorrente).getParentFile();
            if (parent != null && parent.exists() && parent.isDirectory()) {
                cartellaIniziale = parent;
            }
        }
        if (cartellaIniziale == null) {
            cartellaIniziale = new File(System.getProperty("user.dir"));
        }
        if (cartellaIniziale.exists() && cartellaIniziale.isDirectory()) {
            chooser.setInitialDirectory(cartellaIniziale);
        }

        File cartellaScelta = chooser.showDialog(primaryStage);
        if (cartellaScelta == null) {
            return;
        }

        File nuovoFileDb = new File(cartellaScelta, "prenotazioni.db");
        String nuovoDbPath = nuovoFileDb.getAbsolutePath();

        if (percorsoDbCorrente != null && nuovoDbPath.equalsIgnoreCase(percorsoDbCorrente)) {
            return;
        }

        if (percorsoDbCorrente != null && new File(percorsoDbCorrente).exists()) {
            Alert sceltaAlert = new Alert(Alert.AlertType.CONFIRMATION);
            sceltaAlert.setTitle("Cambio cartella database");
            sceltaAlert.setHeaderText("Come vuoi gestire il database nella nuova cartella?");
            sceltaAlert.setContentText("Puoi spostare l'archivio attuale nella nuova posizione oppure creare/aprire un nuovo database lasciando il precedente dov'è.");

            ButtonType btnSposta = new ButtonType("Sposta database qui");
            ButtonType btnNuovo = new ButtonType("Nuovo database");
            ButtonType btnAnnulla = ButtonType.CANCEL;
            sceltaAlert.getButtonTypes().setAll(btnSposta, btnNuovo, btnAnnulla);

            Optional<ButtonType> risultato = sceltaAlert.showAndWait();
            if (!risultato.isPresent() || risultato.get() == btnAnnulla) {
                return;
            }

            if (risultato.get() == btnSposta) {
                try {
                    Files.move(new File(percorsoDbCorrente).toPath(), nuovoFileDb.toPath(), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException ex) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Errore spostamento database");
                    alert.setHeaderText(null);
                    alert.setContentText("Impossibile spostare il database:\n" + ex.getMessage());
                    alert.showAndWait();
                    return;}
            }
        }

        inizializzaDatabase(nuovoDbPath);
    }

    /**
     * @brief Inizializza il database al percorso specificato, salva la scelta nelle preferenze utente
     *        e abilita i pulsanti del menu principale.
     *
     * @param[in] dbPath Percorso completo del file SQLite prenotazioni.db.
     */
    private void inizializzaDatabase(String dbPath) {
        try {
            DatabaseManager dbManager = new DatabaseManager(dbPath);
            dbManager.inizializzaArchiviazione();

            AulaService nuovoAulaService = new AulaService(new AulaDAO(dbManager));
            DocenteService nuovoDocenteService = new DocenteService(new DocenteDAO(dbManager));
            PrenotazioneService nuovoPrenotazioneService = new PrenotazioneService(new PrenotazioneDAO(dbManager));

            setServices(nuovoAulaService, nuovoDocenteService, nuovoPrenotazioneService);
            this.percorsoDbCorrente = dbPath;

            Preferences.userNodeForPackage(MainController.class).put(PREF_DB_PATH, dbPath);

            auleBtn.setDisable(false);
            docentiBtn.setDisable(false);
            prenotazioniBtn.setDisable(false);

            File fileDb = new File(dbPath);
            String nomeCartella = (fileDb.getParentFile() != null) ? fileDb.getParentFile().getName() : ".";
            scegliPercorsoBtn.setText("DB: " + nomeCartella + File.separator + fileDb.getName());
            scegliPercorsoBtn.setTooltip(new Tooltip("Percorso attivo: " + dbPath + "\nClicca per cambiare cartella"));
            if (!scegliPercorsoBtn.getStyleClass().contains("btn-db-attivo")) {
                scegliPercorsoBtn.getStyleClass().add("btn-db-attivo");
            }
        } catch (Exception ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Errore inizializzazione database");
            alert.setHeaderText(null);
            alert.setContentText("Impossibile aprire o creare il database in:\n" + dbPath + "\n\nDettagli: " + ex.getMessage());
            alert.showAndWait();
        }
    }

    /**
     * @brief Carica la vista di gestione delle aule all'interno del pannello centrale.
     *
     * @throws IOException Se si verifica un errore durante il caricamento del file FXML.
     */
    @FXML
    private void handleMostraAule() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/unisa/diem/softeng/view/AulaView.fxml"));
        Parent vista = loader.load();

        AulaController controller = loader.getController();
        controller.setServices(aulaService, prenotazioneService);
        controller.setMainController(this);

        mostraVista(vista);
    }

    /**
     * @brief Carica la vista di gestione dei docenti all'interno del pannello centrale.
     *
     * @throws IOException Se si verifica un errore durante il caricamento del file FXML.
     */
    @FXML
    private void handleMostraDocenti() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/unisa/diem/softeng/view/DocenteView.fxml"));
        Parent vista = loader.load();

        DocenteController controller = loader.getController();
        controller.setServices(docenteService, prenotazioneService);
        controller.setMainController(this);

        mostraVista(vista);
    }

    /**
     * @brief Carica la vista di gestione delle prenotazioni all'interno del pannello centrale.
     *
     * @throws IOException Se si verifica un errore durante il caricamento del file FXML.
     */
    @FXML
    private void handleMostraPrenotazioni() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/unisa/diem/softeng/view/PrenotazioneView.fxml"));
        Parent vista = loader.load();

        PrenotazioneController controller = loader.getController();
        controller.setServices(prenotazioneService, aulaService, docenteService);
        controller.setMainController(this);

        mostraVista(vista);
    }

    /**
     * @brief Inserisce la vista selezionata in contenitoreCentrale e nasconde la home.
     *
     * @param[in] vista Nodo radice della vista da visualizzare.
     */
    private void mostraVista(Parent vista) {
        contenitoreCentrale.getChildren().setAll(vista);
        contenitoreCentrale.setVisible(true);
        contenitoreCentrale.setManaged(true);
        setHomeVisible(false);
    }

    /**
     * @brief Imposta visibilità del contenitore della home.
     *
     * @param[in] visibile {@code true} per mostrare la home, {@code false} per nasconderla.
     */
    private void setHomeVisible(boolean visibile) {
        if (homeBox != null) {
            homeBox.setVisible(visibile);
            homeBox.setManaged(visibile);
        }
    }
}