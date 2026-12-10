/**
 * @file MainController.java
 * @brief Definizione della classe MainController.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.controller;

import it.unisa.diem.softeng.service.AulaService;
import it.unisa.diem.softeng.service.DocenteService;
import it.unisa.diem.softeng.service.PrenotazioneService;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * @brief Controller principale dell'applicazione.
 *
 * Gestisce il layout principale e la navigazione tra le diverse viste (Aule, Docenti, Prenotazioni),
 * caricandole dinamicamente all'interno del contenitore centrale e fornendo metodi di utilità per la GUI.
 */
public class MainController {

    @FXML
    private VBox homeBox; /**< Contenitore della schermata iniziale (titolo, sottotitolo e pulsanti). */

    @FXML
    private StackPane contenitoreCentrale; /**< Pannello contenitore centrale in cui vengono caricate dinamicamente le diverse viste. */

    private AulaService aulaService; /**< Riferimento al service condiviso per la gestione delle aule. */
    private DocenteService docenteService; /**< Riferimento al service condiviso per la gestione dei docenti. */
    private PrenotazioneService prenotazioneService; /**< Riferimento al service condiviso per la gestione delle prenotazioni. */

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
     * @brief Inizializza la vista principale configurando il ridimensionamento proporzionale della schermata home.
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