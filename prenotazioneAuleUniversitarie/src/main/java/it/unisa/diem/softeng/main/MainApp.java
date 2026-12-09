/**
 * @file MainApp.java
 * @brief   Definizione della classe MainApp.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 */
package it.unisa.diem.softeng.main;

import it.unisa.diem.softeng.controller.MainController;
import it.unisa.diem.softeng.service.AulaService;
import it.unisa.diem.softeng.service.DocenteService;
import it.unisa.diem.softeng.service.PrenotazioneService;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * @brief Classe principale di avvio dell'applicazione JavaFX.
 * 
 * Inizializza i componenti principali del sistema (DAO, Service, viste FXML)
 * e avvia l'interfaccia grafica nello stage principale.
 */
public class MainApp extends Application {

    /**
     * @brief Punto di ingresso principale del ciclo di vita JavaFX.
     * 
     * @param[in] primaryStage Finestra principale (Stage) dell'applicazione.
     * @throws Exception Se si verifica un errore durante il caricamento delle risorse o l'avvio della GUI.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        URL fxmlUrl = getClass().getResource("/it/unisa/diem/softeng/view/MainView.fxml");
        if (fxmlUrl == null) {
            throw new IllegalStateException("File FXML non trovato in /it/unisa/diem/softeng/view/MainView.fxml");
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        MainController mainController = loader.getController();

        // Per testare solo l'interfaccia puoi lasciare null o istanziare i tuoi service
        AulaService aulaService = null;
        DocenteService docenteService = null;
        PrenotazioneService prenotazioneService = null;
        mainController.setServices(aulaService, docenteService, prenotazioneService);

        Scene scene = new Scene(root, 960, 600);
        primaryStage.setTitle("Gestione Risorse");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * @brief Metodo main di avvio dell'applicazione Java.
     * 
     * @param[in] args Argomenti passati da riga di comando.
     */
    public static void main(String[] args) {
        try {
            launch(args);
        } catch (Throwable t) {
            System.err.println("Errore durante l'avvio dell'applicazione:");
            t.printStackTrace();
            System.exit(1);
        }
    }
}