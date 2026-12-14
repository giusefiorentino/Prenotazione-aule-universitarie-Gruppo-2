/**
 * @file DocenteDAO.java
 * @brief Definizione della classe DocenteDAO.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.dao.DocenteDAOInterface;
import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import it.unisa.diem.softeng.model.Docente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief Classe che implementa l'interfaccia DocenteDAOInterface mediante database SQLite.
 *
 * @invariant dbManager != null
 *
 * @see DocenteDAOInterface
 */
public class DocenteDAO implements DocenteDAOInterface {
    private final DatabaseManager dbManager; /**< Gestore della connessione al database SQLite. */

    /**
     * @brief Costruttore della classe DocenteDAO.
     *
     * @pre dbManager != null
     * @post Viene creata una nuova istanza valida di DocenteDAO collegata al DatabaseManager passato come parametro.
     *
     * @param[in] dbManager Oggetto responsabile della gestione della connessione al database SQLite.
     * @throws IllegalArgumentException Se dbManager è nullo.
     */
    public DocenteDAO(DatabaseManager dbManager) {
        if (dbManager == null) {
            throw new IllegalArgumentException("Il DatabaseManager non può essere null");
        }
        this.dbManager = dbManager;
    }

    /**
     * @brief Salva una nuova istanza di Docente nel sistema di persistenza.
     *
     * @pre docente != null
     * @post L'istanza di Docente passata come parametro è salvata in maniera persistente.
     *
     * @param[in] docente Oggetto della classe Docente da salvare.
     * @throws IllegalArgumentException Se il docente passato è nullo.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     * @throws RuntimeException Se si verifica un errore SQL durante il salvataggio.
     */
    @Override
    public void salva(Docente docente) throws DatabaseNonTrovatoException {
        if (docente == null) {
            throw new IllegalArgumentException("Il docente da salvare non può essere null");
        }

        String sql = "INSERT INTO docenti (email,nome,cognome) VALUES (?, ?, ?)";

        try (Connection conn = dbManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, docente.getEmail());
            pstmt.setString(2, docente.getNome().toUpperCase());
            pstmt.setString(3, docente.getCognome().toUpperCase());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante il salvataggio del docente sul database: " + e.getMessage(), e);
        }
    }

    /**
     * @brief Restituisce una mappa composta da tutte le istanze dei docenti presenti sul sistema di persistenza.
     *
     * @post Restituisce una mappa non nulla (eventualmente vuota)
     *       contenente tutte le istanze di Docente recuperate dal sistema di persistenza, indicizzate per email.
     *
     * @return Mappa contenente oggetti di tipo Docente associati alla propria email istituzionale.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     * @throws RuntimeException Se si verifica un errore SQL durante il caricamento.
     */
    @Override
    public Map<String, Docente> caricaTutti() throws DatabaseNonTrovatoException {
        Map<String, Docente> docentiMap = new HashMap<>();
        String sql = "SELECT email, nome, cognome FROM docenti";

        try (Connection conn = dbManager.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String email = rs.getString("email");
                String nome = rs.getString("nome");
                String cognome = rs.getString("cognome");

                Docente docente = new Docente(email, nome, cognome);
                docentiMap.put(email, docente);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante il caricamento dei docenti dal database: " + e.getMessage(), e);
        }
        return docentiMap;
    }

    /**
     * @brief Aggiorna i dati di un'istanza di Docente già presente nel sistema di persistenza.
     *
     * @pre docente != null
     * @post I dati del docente corrispondente all'email di docente sono stati aggiornati nel sistema di persistenza.
     *
     * @param[in] docente Oggetto della classe Docente contenente l'email del docente da aggiornare e i nuovi valori.
     * @throws IllegalArgumentException Se il docente passato è nullo.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     * @throws RuntimeException Se si verifica un errore SQL durante l'aggiornamento.
     */
    @Override
    public void aggiorna(Docente docente) throws DatabaseNonTrovatoException {
        if (docente == null) {
            throw new IllegalArgumentException("Il docente da aggiornare non può essere null");
        }

        String sql = "UPDATE docenti SET nome = ?, cognome = ? WHERE email = ?";

        try (Connection conn = dbManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, docente.getNome().toUpperCase());
            pstmt.setString(2, docente.getCognome().toUpperCase());
            pstmt.setString(3, docente.getEmail());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante l'aggiornamento del docente sul database: " + e.getMessage(), e);
        }
    }

    /**
     * @brief Aggiorna i dati e l'email istituzionale di un'istanza di Docente già presente nel sistema di persistenza.
     *
     * @pre vecchiaEmail != null && !vecchiaEmail.trim().isEmpty()
     * @pre docenteAggiornato != null
     * @post I dati e l'email del docente corrispondente a vecchiaEmail sono stati aggiornati nel sistema di persistenza.
     *
     * @param[in] vecchiaEmail Email precedente del docente da aggiornare.
     * @param[in] docenteAggiornato Oggetto Docente contenente la nuova email e i nuovi dati anagrafici.
     * @throws IllegalArgumentException Se vecchiaEmail è nulla/vuota o docenteAggiornato è nullo.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     * @throws RuntimeException Se si verifica un errore SQL durante l'aggiornamento.
     */
    @Override
    public void aggiornaConEmail(String vecchiaEmail, Docente docenteAggiornato) throws DatabaseNonTrovatoException {
        if (vecchiaEmail == null || vecchiaEmail.trim().isEmpty() || docenteAggiornato == null) {
            throw new IllegalArgumentException("Parametri non validi per l'aggiornamento del docente");
        }

        String sql = "UPDATE docenti SET email = ?, nome = ?, cognome = ? WHERE email = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, docenteAggiornato.getEmail());
            pstmt.setString(2, docenteAggiornato.getNome().toUpperCase());
            pstmt.setString(3, docenteAggiornato.getCognome().toUpperCase());
            pstmt.setString(4, vecchiaEmail);

            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante l'aggiornamento del docente sul database: " + e.getMessage(), e);
        }
    }

    /**
     * @brief Elimina tutte le istanze di Docente presenti nella lista passata come parametro.
     *
     * @pre docenti != null && !docenti.isEmpty()
     * @post Il sistema di persistenza non contiene alcun docente presente nella lista passata come parametro.
     *
     * @param[in] docenti Lista contenente i docenti da eliminare.
     * @throws IllegalArgumentException Se la lista è nulla, vuota o contiene elementi non validi.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     * @throws RuntimeException Se si verifica un errore SQL durante l'eliminazione.
     */
    @Override
    public void elimina(List<Docente> docenti) throws DatabaseNonTrovatoException {
        if (docenti == null || docenti.isEmpty()) {
            throw new IllegalArgumentException("La lista degli elementi da eliminare non può essere nulla o vuota.");
        }
        for (Docente d : docenti) {
            if (d == null || d.getEmail() == null || d.getEmail().trim().isEmpty()) {
                throw new IllegalArgumentException("Elemento docente non valido nella lista da eliminare.");
            }
        }

        String sql = "DELETE FROM docenti WHERE email = ?";
        try (Connection conn = dbManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);

            for (Docente d : docenti) {
                ps.setString(1, d.getEmail());
                ps.addBatch();
            }

            ps.executeBatch();
            conn.commit();

        } catch (SQLException e) {
            throw new RuntimeException("Errore durante l'eliminazione multipla dei docenti", e);
        }
    }
}