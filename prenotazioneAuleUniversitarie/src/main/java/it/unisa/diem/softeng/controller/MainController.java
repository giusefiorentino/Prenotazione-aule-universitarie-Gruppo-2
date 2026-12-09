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
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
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
     * @brief Ripristina la vista iniziale svuotando il contenitore centrale.
     */
    public void mostraHome() {
        contenitoreCentrale.getChildren().clear();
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

        contenitoreCentrale.getChildren().setAll(vista);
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

        contenitoreCentrale.getChildren().setAll(vista);
    }

    /**
     * @brief Carica la vista di gestione delle prenotazioni all'interno del pannello centrale.
     *
     * @throws IOException Se si verifica un errore durante il caricamento del file FXML.
     */
    @FXML
    private void handleMostraPrenotazioni() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/unisa/diem/softeng/view/PrenotazioneController.fxml"));
        Parent vista = loader.load();

        PrenotazioneController controller = loader.getController();
        controller.setServices(prenotazioneService, aulaService, docenteService);
        controller.setMainController(this);

        contenitoreCentrale.getChildren().setAll(vista);
    }
}