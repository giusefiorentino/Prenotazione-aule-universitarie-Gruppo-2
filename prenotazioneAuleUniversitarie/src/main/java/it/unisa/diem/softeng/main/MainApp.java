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
import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.dao.implementazione.AulaDAO;
import it.unisa.diem.softeng.dao.implementazione.DocenteDAO;
import it.unisa.diem.softeng.dao.implementazione.PrenotazioneDAO;
import it.unisa.diem.softeng.service.AulaService;
import it.unisa.diem.softeng.service.DocenteService;
import it.unisa.diem.softeng.service.PrenotazioneService;
import java.io.InputStream;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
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

        DatabaseManager dbManager = new DatabaseManager("C:/Users/raffa/Desktop/prenotazioni.db");
        dbManager.inizializzaArchiviazione();

        AulaService aulaService = new AulaService(new AulaDAO(dbManager));
        DocenteService docenteService = new DocenteService(new DocenteDAO("C:/Users/raffa/Desktop/prenotazioni.db"));
        PrenotazioneService prenotazioneService = new PrenotazioneService(new PrenotazioneDAO("C:/Users/raffa/Desktop/prenotazioni.db"));
        mainController.setServices(aulaService, docenteService, prenotazioneService);

        
        
        /*Scene scene = new Scene(root, 960, 600);
        
        // Collegamento del foglio di stile CSS
        scene.getStylesheets().add(getClass().getResource("/it/unisa/diem/softeng/view/style.css").toExternalForm());

        primaryStage.setTitle("Portale Prenotazioni");
        primaryStage.setScene(scene);

        // Caricamento icona finestra e barra delle applicazioni
        InputStream iconStream = getClass().getResourceAsStream("/it/unisa/diem/softeng/view/logo.png");
        if (iconStream != null) {
            primaryStage.getIcons().add(new Image(iconStream));
        }

        primaryStage.show();*/
        
        Scene scene = new Scene(root, 960, 540);

        URL cssUrl = getClass().getResource("/it/unisa/diem/softeng/view/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("Portale Prenotazioni");
        primaryStage.setScene(scene);

        InputStream iconStream = getClass().getResourceAsStream("/it/unisa/diem/softeng/view/logo.png");
        if (iconStream != null) {
            primaryStage.getIcons().add(new Image(iconStream));
        }

        
        primaryStage.show();
    }

    /**
     * @brief Metodo main di avvio dell'applicazione Java.
     * 
     * @param[in] args Argomenti passati da riga di comando.
     */
    public static void main(String[] args) {
        launch(args);
    }

}