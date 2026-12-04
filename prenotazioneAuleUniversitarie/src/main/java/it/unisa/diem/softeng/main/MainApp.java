/**
 * @file MainApp.java
 * @brief   Definizione della classe MainApp.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 */
package it.unisa.diem.softeng.main;

import javafx.application.Application;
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
        // Inizializzazione applicazione (da completare)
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