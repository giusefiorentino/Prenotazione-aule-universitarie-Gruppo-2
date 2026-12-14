/**
 * @file AulaDAO.java
 * @brief Definizione della classe AulaDAO.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.AulaDAOInterface;
import it.unisa.diem.softeng.dao.DatabaseManager;
import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import it.unisa.diem.softeng.model.Aula;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief Classe che implementa l'interfaccia AulaDAOInterface mediante database SQLite.
 *
 * @invariant dbManager != null
 *
 * @see AulaDAOInterface
 */
public class AulaDAO implements AulaDAOInterface {
    private final DatabaseManager dbManager; /**< Gestore della connessione al database SQLite. */

    /**
     * @brief Costruttore della classe AulaDAO.
     *
     * @pre dbManager != null
     * @post Viene creata una nuova istanza valida di AulaDAO collegata al DatabaseManager passato come parametro.
     *
     * @param[in] dbManager Oggetto responsabile della gestione della connessione al database SQLite.
     * @throws IllegalArgumentException Se dbManager è nullo.
     */
    public AulaDAO(DatabaseManager dbManager) {
        if (dbManager == null) {
            throw new IllegalArgumentException("Il DatabaseManager non può essere null");
        }
        this.dbManager = dbManager;
    }

    /**
     * @brief Salva una nuova istanza di Aula nel sistema di persistenza.
     *
     * @pre aula != null
     * @post L'istanza di Aula passata come parametro è salvata in maniera persistente.
     *
     * @param[in] aula Oggetto della classe Aula da salvare.
     * @throws IllegalArgumentException Se l'aula passata è nulla.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     * @throws RuntimeException Se si verifica un errore SQL durante il salvataggio.
     */
    @Override
    public void salva(Aula aula) throws DatabaseNonTrovatoException {
        if (aula == null) {
            throw new IllegalArgumentException("L'aula da salvare non può essere null");
        }

        String sql = "INSERT INTO aule (id_aula, nome, edificio, piano, capienza) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, aula.getId());
            pstmt.setString(2, aula.getNome().toUpperCase());
            pstmt.setString(3, aula.getEdificio().toUpperCase());
            pstmt.setInt(4, aula.getPiano());
            pstmt.setInt(5, aula.getCapienza());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante il salvataggio dell'aula sul database: " + e.getMessage(), e);
        }
    }

    /**
     * @brief Aggiorna i dati di un'istanza di Aula già presente nel sistema di persistenza.
     *
     * @pre aula != null
     * @post I dati dell'aula corrispondente all'id di aula sono stati aggiornati nel sistema di persistenza.
     *
     * @param[in] aula Oggetto della classe Aula contenente l'id dell'aula da aggiornare e i nuovi valori.
     * @throws IllegalArgumentException Se l'aula passata è nulla.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     * @throws RuntimeException Se si verifica un errore SQL durante l'aggiornamento.
     */
    @Override
    public void aggiorna(Aula aula) throws DatabaseNonTrovatoException {
        if (aula == null) {
            throw new IllegalArgumentException("L'aula da aggiornare non può essere null");
        }

        String sql = "UPDATE aule SET nome = ?, edificio = ?, piano = ?, capienza = ? WHERE id_aula = ?";

        try (Connection conn = dbManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, aula.getNome().toUpperCase());
            pstmt.setString(2, aula.getEdificio().toUpperCase());
            pstmt.setInt(3, aula.getPiano());
            pstmt.setInt(4, aula.getCapienza());
            pstmt.setString(5, aula.getId());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Errore durante l'aggiornamento dell'aula sul database: " + e.getMessage(), e);
        }
    }

    /**
     * @brief Elimina tutte le istanze di Aula presenti nella lista passata come parametro.
     *
     * @pre aule != null && !aule.isEmpty()
     * @post Il sistema di persistenza non contiene alcuna aula presente nella lista passata come parametro.
     *
     * @param[in] aule Lista contenente le aule da eliminare.
     * @throws IllegalArgumentException Se la lista è nulla, vuota o contiene elementi non validi.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     * @throws RuntimeException Se si verifica un errore SQL durante l'eliminazione.
     */
    @Override
    public void elimina(List<Aula> aule) throws DatabaseNonTrovatoException {
        if (aule == null || aule.isEmpty()) {
            throw new IllegalArgumentException("La lista degli elementi da eliminare non può essere nulla o vuota.");
        }
        for (Aula a : aule) {
            if (a == null || a.getId() == null || a.getId().trim().isEmpty()) {
                throw new IllegalArgumentException("Elemento aula non valido nella lista da eliminare.");
            }
        }

        String sql = "DELETE FROM aule WHERE id_aula = ?";
        try (Connection conn = dbManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);

            for (Aula a : aule) {
                ps.setString(1, a.getId());
                ps.addBatch();
            }

            ps.executeBatch();
            conn.commit();
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante l'eliminazione multipla delle aule", e);
        }
    }

    /**
     * @brief Restituisce una mappa composta da tutte le istanze delle aule presenti sul sistema di persistenza.
     *
     * @post Restituisce una mappa non nulla (eventualmente vuota)
     *       contenente tutte le istanze di Aula recuperate dal database SQLite, indicizzate per id.
     *
     * @return Mappa contenente oggetti di tipo Aula associati al proprio identificativo.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     * @throws RuntimeException Se si verifica un errore SQL durante il caricamento.
     */
    @Override
    public Map<String, Aula> caricaTutti() throws DatabaseNonTrovatoException {
        Map<String, Aula> auleMap = new HashMap<>();
        String sql = "SELECT id_aula, nome, edificio, piano, capienza FROM aule";

        try (Connection conn = dbManager.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String id = rs.getString("id_aula");
                String nome = rs.getString("nome");
                String edificio = rs.getString("edificio");
                int piano = rs.getInt("piano");
                int capienza = rs.getInt("capienza");

                Aula aula = new Aula(id, nome, edificio, piano, capienza);
                auleMap.put(id, aula);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante il caricamento delle aule dal database: " + e.getMessage(), e);
        }

        return auleMap;
    }
}