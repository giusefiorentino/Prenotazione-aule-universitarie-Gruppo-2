/**
 * @file PrenotazioneDAO.java
 * @brief Definizione della classe PrenotazioneDAO.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.dao.PrenotazioneDAOInterface;
import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.model.TipoAttivita;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief Classe che implementa l'interfaccia PrenotazioneDAOInterface mediante database SQLite.
 *
 * @invariant dbManager != null
 *
 * @see PrenotazioneDAOInterface
 */
public class PrenotazioneDAO implements PrenotazioneDAOInterface {
    private final DatabaseManager dbManager; /**< Gestore della connessione al database SQLite. */

    /**
     * @brief Costruttore della classe PrenotazioneDAO.
     *
     * @pre dbManager != null
     * @post Viene creata una nuova istanza valida di PrenotazioneDAO collegata al DatabaseManager passato come parametro.
     *
     * @param[in] dbManager Oggetto responsabile della gestione della connessione al database SQLite.
     * @throws IllegalArgumentException Se dbManager è nullo.
     */
    public PrenotazioneDAO(DatabaseManager dbManager) {
        if (dbManager == null) {
            throw new IllegalArgumentException("Il DatabaseManager non può essere null");
        }
        this.dbManager = dbManager;
    }

    /**
     * @brief Salva una nuova istanza di Prenotazione nel sistema di persistenza.
     *
     * @pre prenotazione != null
     * @post L'istanza di Prenotazione passata come parametro è salvata in maniera persistente.
     *
     * @param[in] prenotazione Oggetto della classe Prenotazione da salvare.
     * @throws IllegalArgumentException Se la prenotazione passata è nulla.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     * @throws RuntimeException Se si verifica un errore SQL durante il salvataggio.
     */
    @Override
    public void salva(Prenotazione prenotazione) throws DatabaseNonTrovatoException {
        if (prenotazione == null) {
            throw new IllegalArgumentException("La prenotazione da salvare non può essere null");
        }

        String sql = "INSERT INTO prenotazioni (id, id_aula, email_docente, tipo_attivita, denominazione_corso, " +
                     "data, ora_inizio, ora_fine, ricorrente, id_prenotazione_ricorrente, data_termine_ricorrente) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, prenotazione.getId());
            pstmt.setString(2, prenotazione.getAula().getId());
            pstmt.setString(3, prenotazione.getDocente().getEmail());
            pstmt.setString(4, prenotazione.getTipo().name());
            pstmt.setString(5, prenotazione.getDenominazioneCorso().toUpperCase());
            pstmt.setString(6, prenotazione.getData().toString());
            pstmt.setString(7, prenotazione.getOraInizio().toString());
            pstmt.setString(8, prenotazione.getOraFine().toString());
            pstmt.setInt(9, prenotazione.isRicorrente() ? 1 : 0);
            pstmt.setString(10, prenotazione.getIdPrenotazioneRicorrente());
            pstmt.setString(11, prenotazione.getDataTerminePrenotazioneRicorrente() != null
                                ? prenotazione.getDataTerminePrenotazioneRicorrente().toString()
                                : null);

            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante il salvataggio della prenotazione sul database: " + e.getMessage(), e);
        }
    }

    /**
     * @brief Restituisce una mappa composta da tutte le istanze delle prenotazioni presenti sul sistema di persistenza.
     *
     * @post Restituisce una mappa non nulla (eventualmente vuota)
     *       contenente tutte le istanze di Prenotazione recuperate dal sistema di persistenza, indicizzate per id.
     *
     * @return Mappa contenente oggetti di tipo Prenotazione associati al proprio identificativo.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     * @throws RuntimeException Se si verifica un errore SQL durante il caricamento.
     */
    @Override
    public Map<String, Prenotazione> caricaTutti() throws DatabaseNonTrovatoException {
        Map<String, Prenotazione> prenotazioniMap = new HashMap<>();
        String sql = "SELECT p.id, p.tipo_attivita, p.denominazione_corso, p.data, p.ora_inizio, p.ora_fine, " +
                     "p.ricorrente, p.id_prenotazione_ricorrente, p.data_termine_ricorrente, " +
                     "a.id_aula, a.nome AS aula_nome, a.edificio AS aula_edificio, a.piano AS aula_piano, a.capienza AS aula_capienza, " +
                     "d.email AS docente_email, d.nome AS docente_nome, d.cognome AS docente_cognome " +
                     "FROM prenotazioni p " +
                     "JOIN aule a ON p.id_aula = a.id_aula " +
                     "JOIN docenti d ON p.email_docente = d.email";

        try (Connection conn = dbManager.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String id = rs.getString("id");

                Aula aula = new Aula(
                        rs.getString("id_aula"),
                        rs.getString("aula_nome"),
                        rs.getString("aula_edificio"),
                        rs.getInt("aula_piano"),
                        rs.getInt("aula_capienza")
                );

                Docente docente = new Docente(
                        rs.getString("docente_email"),
                        rs.getString("docente_nome"),
                        rs.getString("docente_cognome")
                );

                TipoAttivita tipo = TipoAttivita.valueOf(rs.getString("tipo_attivita"));
                String denominazioneCorso = rs.getString("denominazione_corso");
                LocalDate data = LocalDate.parse(rs.getString("data"));
                LocalTime oraInizio = LocalTime.parse(rs.getString("ora_inizio"));
                LocalTime oraFine = LocalTime.parse(rs.getString("ora_fine"));
                boolean ricorrente = rs.getInt("ricorrente") == 1;
                String idRicorrente = rs.getString("id_prenotazione_ricorrente");

                String dataTermineStr = rs.getString("data_termine_ricorrente");
                LocalDate dataTermine = (dataTermineStr != null) ? LocalDate.parse(dataTermineStr) : null;

                Prenotazione prenotazione = new Prenotazione(
                        id, aula, docente, tipo, denominazioneCorso,
                        data, oraInizio, oraFine, ricorrente, idRicorrente, dataTermine
                );
                prenotazioniMap.put(id, prenotazione);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante il caricamento delle prenotazioni dal database: " + e.getMessage(), e);
        }
        return prenotazioniMap;
    }

    /**
     * @brief Aggiorna i dati di un'istanza di Prenotazione già presente nel sistema di persistenza.
     *
     * @pre prenotazione != null
     * @post I dati della prenotazione corrispondente all'id di prenotazione sono stati aggiornati nel sistema di persistenza.
     *
     * @param[in] prenotazione Oggetto della classe Prenotazione contenente l'id della prenotazione da aggiornare e i nuovi valori.
     * @throws IllegalArgumentException Se la prenotazione passata è nulla.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     * @throws RuntimeException Se si verifica un errore SQL durante l'aggiornamento.
     */
    @Override
    public void aggiorna(Prenotazione prenotazione) throws DatabaseNonTrovatoException {
        if (prenotazione == null) {
            throw new IllegalArgumentException("La prenotazione da aggiornare non può essere null");
        }

        String sql = "UPDATE prenotazioni SET id_aula = ?, email_docente = ?, tipo_attivita = ?, " +
                     "denominazione_corso = ?, data = ?, ora_inizio = ?, ora_fine = ?, " +
                     "ricorrente = ?, id_prenotazione_ricorrente = ?, data_termine_ricorrente = ? " +
                     "WHERE id = ?";

        try (Connection conn = dbManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, prenotazione.getAula().getId());
            pstmt.setString(2, prenotazione.getDocente().getEmail());
            pstmt.setString(3, prenotazione.getTipo().name());
            pstmt.setString(4, prenotazione.getDenominazioneCorso().toUpperCase());
            pstmt.setString(5, prenotazione.getData().toString());
            pstmt.setString(6, prenotazione.getOraInizio().toString());
            pstmt.setString(7, prenotazione.getOraFine().toString());
            pstmt.setInt(8, prenotazione.isRicorrente() ? 1 : 0);
            pstmt.setString(9, prenotazione.getIdPrenotazioneRicorrente());
            pstmt.setString(10, prenotazione.getDataTerminePrenotazioneRicorrente() != null ? prenotazione.getDataTerminePrenotazioneRicorrente().toString() : null);

            pstmt.setString(11, prenotazione.getId());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Errore durante l'aggiornamento della prenotazione sul database: " + e.getMessage(), e);
        }
    }

    /**
     * @brief Elimina un'istanza di Prenotazione dal sistema di persistenza individuandola tramite il suo id.
     *
     * @pre id != null && !id.trim().isEmpty()
     * @post La prenotazione con identificativo pari a id non è più presente nel sistema di persistenza.
     *
     * @param[in] id Codice identificativo univoco della prenotazione da eliminare.
     * @throws IllegalArgumentException Se l'id passato è nullo o vuoto.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     * @throws RuntimeException Se si verifica un errore SQL durante l'eliminazione.
     */
    @Override
    public void elimina(String id) throws DatabaseNonTrovatoException {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("L'id della prenotazione da eliminare non può essere nullo o vuoto");
        }
        String sql = "DELETE FROM prenotazioni WHERE id = ?";

        try (Connection conn = dbManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Errore durante l'eliminazione della prenotazione dal database: " + e.getMessage(), e);
        }
    }

    /**
     * @brief Elimina tutte le istanze di Prenotazione presenti nella lista passata come parametro.
     *
     * @pre prenotazioni != null && !prenotazioni.isEmpty()
     * @post Il sistema di persistenza non contiene alcuna prenotazione presente nella lista passata come parametro.
     *
     * @param[in] prenotazioni Lista contenente le prenotazioni da eliminare.
     * @throws IllegalArgumentException Se la lista è nulla, vuota o contiene elementi non validi.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     * @throws RuntimeException Se si verifica un errore SQL durante l'eliminazione.
     */
    @Override
    public void elimina(List<Prenotazione> prenotazioni) throws DatabaseNonTrovatoException {
        if (prenotazioni == null || prenotazioni.isEmpty()) {
            throw new IllegalArgumentException("La lista degli elementi da eliminare non può essere nulla o vuota.");
        }
        for (Prenotazione p : prenotazioni) {
            if (p == null || p.getId() == null || p.getId().trim().isEmpty()) {
                throw new IllegalArgumentException("Elemento prenotazione non valido nella lista da eliminare.");
            }
        }

        String sql = "DELETE FROM prenotazioni WHERE id = ?";
        try (Connection conn = dbManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);

            for (Prenotazione p : prenotazioni) {
                ps.setString(1, p.getId());
                ps.addBatch();
            }

            ps.executeBatch();
            conn.commit();

        } catch (SQLException e) {
            throw new RuntimeException("Errore durante l'eliminazione multipla delle prenotazioni", e);
        }
    }
}