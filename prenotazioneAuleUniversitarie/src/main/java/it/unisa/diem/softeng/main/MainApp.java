/**
 * @file MainApp.java
 * @brief Definizione della classe MainApp.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.main;

import it.unisa.diem.softeng.controller.MainController;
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
 * Carica la vista principale e avvia l'interfaccia grafica nello stage principale.
 */
public class MainApp extends Application {

    /**
     * @brief Inizializza e mostra la finestra principale dell'applicazione JavaFX.
     *
     * @pre primaryStage != null
     * @post La vista principale MainView.fxml è caricata nello stage e visualizzata all'utente.
     *
     * @param[in] primaryStage Finestra principale dell'applicazione fornita dal runtime JavaFX.
     * @throws IllegalStateException Se il file MainView.fxml non viene trovato nel classpath.
     * @throws Exception Se si verifica un errore durante il caricamento della vista o delle risorse grafiche.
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
        mainController.setPrimaryStage(primaryStage);

        Scene scene = new Scene(root, 960, 540);

        URL cssUrl = getClass().getResource("/it/unisa/diem/softeng/view/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("Portale Prenotazioni Universitarie");
        primaryStage.setScene(scene);

        InputStream iconStream = getClass().getResourceAsStream("/it/unisa/diem/softeng/view/logo.png");
        if (iconStream != null) {
            primaryStage.getIcons().add(new Image(iconStream));
        }

        primaryStage.show();
    }

    /**
     * @brief Punto di ingresso principale dell'applicazione JavaFX.
     *
     * @param[in] args Argomenti passati da riga di comando.
     */
    public static void main(String[] args) {
        launch(args);
    }
}