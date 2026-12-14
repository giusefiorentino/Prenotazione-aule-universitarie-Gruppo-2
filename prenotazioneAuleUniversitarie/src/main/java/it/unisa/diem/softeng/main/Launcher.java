/**
 * @file Launcher.java
 * @brief Definizione della classe Launcher.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.main;

/**
 * @brief Classe launcher che permette l'avvio dell'applicazione.
 *
 * Delega l'inizializzazione e l'avvio dell'interfaccia grafica alla classe MainApp.
 *
 * @see MainApp
 */
public class Launcher {

    /**
     * @brief Effettua la chiamata al metodo statico main di MainApp.
     *
     * @param[in] args Argomenti passati da riga di comando.
     */
    public static void main(String[] args) {
        MainApp.main(args);
    }
}