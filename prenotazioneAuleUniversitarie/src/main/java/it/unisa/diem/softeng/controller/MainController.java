/**
 * @file MainController.java
 * @brief   Definizione della classe MainController.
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

/**
 * @brief Controller principale dell'applicazione.
 * 
 * Gestisce il layout principale e la navigazione tra le diverse viste (Aule, Docenti, Prenotazioni),
 * caricandole dinamicamente all'interno del contenitore centrale e fornendo metodi di utilità per la GUI.
 */
public class MainController {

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
     * @brief Inizializza i componenti della vista principale al caricamento del file FXML.
     */
    @FXML
    public void initialize() {
        // Inizializzazione della vista principale
    }

    /**
     * @brief Carica la vista di gestione delle aule all'interno del pannello centrale.
     */
    @FXML
    private void handleMostraAule() throws IOException {
        // Caricamento FXML AuleView
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/unisa/diem/softeng/view/AulaView.fxml"));
        Parent vista = loader.load();

        AulaController controller = loader.getController();
        controller.setServices(aulaService, prenotazioneService);

        contenitoreCentrale.getChildren().setAll(vista);
    }

    /**
     * @brief Carica la vista di gestione dei docenti all'interno del pannello centrale.
     */
    @FXML
    private void handleMostraDocenti() throws IOException {
        // Caricamento FXML DocentiView
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/unisa/diem/softeng/view/DocenteView.fxml"));
        Parent vista = loader.load();

        DocenteController controller = loader.getController();
        controller.setServices(docenteService, prenotazioneService);

        contenitoreCentrale.getChildren().setAll(vista);
    }

    /**
     * @brief Carica la vista di gestione delle prenotazioni all'interno del pannello centrale.
     */
    @FXML
    private void handleMostraPrenotazioni() throws IOException {
        // Caricamento FXML PrenotazioniView
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/unisa/diem/softeng/view/PrenotazioneController.fxml"));
        Parent vista = loader.load();

        PrenotazioneController controller = loader.getController();
        controller.setServices(prenotazioneService, aulaService, docenteService);

        contenitoreCentrale.getChildren().setAll(vista);
    }

    /**
     * @brief Mostra una finestra di dialogo (alert) per notificare all'utente un errore.
     * 
     * @param[in] titolo Titolo della finestra di dialogo di errore.
     * @param[in] messaggio Testo descrittivo dell'errore da visualizzare.
     */
    private void mostraAlertErrore(String titolo, String messaggio) {
        // Utility per la GUI
    }
}