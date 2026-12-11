/**
 * @file DocenteDAO.java
 * @brief   Definizione della classe DocenteDAO.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.dao.implementazione;

import it.unisa.diem.softeng.dao.DocenteDAOInterface;
import it.unisa.diem.softeng.model.Docente;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

/**
 * @brief Classe che implementa l'interfaccia DocenteDAOInterface.
 * 
 * @invariant dbPath != null && dbPath.startsWith("jdbc:sqlite:") && dbPath.length() > "jdbc:sqlite:".length()
 * 
 * @see DocenteDAOInterface
*/
public class DocenteDAO implements DocenteDAOInterface{
    private final String dbPath; /**< Percorso in cui viene salvato il file. */

    /**
     * @brief Costruttore della classe DocenteDAO, serve ad istanziare un nuovo oggetto della classe DocenteDAO.
     * 
     * @pre url != null && !url.trim().isEmpty()
     * @post Viene creata una nuova istanza valida di DocenteDAO con dbPath impostato all'URL JDBC SQLite normalizzato.
     * 
     * @param[in] url Percorso del file o URL JDBC del database SQLite (non può essere nullo o vuoto).
     * @throws IllegalArgumentException Se il percorso del database è nullo o vuoto.
     */
    public DocenteDAO(String url) {
        if (url == null || url.trim().isEmpty())
            throw new IllegalArgumentException("Il percorso del database non può essere nullo o vuoto");
        
        this.dbPath = url.startsWith("jdbc:sqlite:") ? url : "jdbc:sqlite:" + url;
    }

    /**
     * @brief Salva una nuova istanza di Docente nel database SQLite.
     * 
     * @pre docente != null
     * @post L'istanza di Docente passata come parametro è stata salvata nel database SQLite indicato da dbPath.
     * 
     * @param[in] docente Oggetto della classe Docente da salvare.
     * @throws IllegalArgumentException Se il docente passato è null.
     */
    @Override
    public void salva(Docente docente) {
        if(docente==null){
            throw new IllegalArgumentException("Il docente da salvare non può essere null");
        }
        
        String sql="INSERT INTO docenti (email,nome,cognome) VALUES (?, ?, ?)";
        
        try(Connection conn=DriverManager.getConnection(dbPath);
                PreparedStatement pstmt=conn.prepareStatement(sql)){
            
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
     * @post Restituisce una mappa non nulla (eventualmente vuota) contenente tutte le istanze di 
     * Docente recuperate dal database SQLite indicato da dbPath.
     * 
     * @return mappa contenente oggetti di tipo Docente
     */
    @Override
    public Map<String,Docente> caricaTutti() {
        Map<String,Docente> docentiMap=new HashMap<>();
        String sql="SELECT email, nome, cognome FROM docenti";
        
        try(Connection conn=DriverManager.getConnection(dbPath);
            Statement stmt=conn.createStatement();
            ResultSet rs=stmt.executeQuery(sql)){
        
            while(rs.next()){
                String email=rs.getString("email");
                String nome=rs.getString("nome");
                String cognome=rs.getString("cognome");
                
                Docente docente=new Docente(email,nome,cognome);
                docentiMap.put(email, docente);
            }
        }catch (SQLException e) {
            throw new RuntimeException("Errore durante il caricamento dei docenti dal database: " + e.getMessage(), e);
        }
        return docentiMap;
    }

    /**
     * @brief Aggiorna i dati di un'istanza di Docente già presente nel sistema di persistenza.
     * 
     * @pre docente != null
     * @post I dati del docente corrispondente all'email di docente sono stati aggiornati nel database SQLite.
     * 
     * @param[in] docente Oggetto della classe Docente contenente l'email identificativa e i nuovi valori.
     * @throws IllegalArgumentException Se il docente passato è nullo.
     */
    @Override
    public void aggiorna(Docente docente) {
        if(docente==null){
            throw new IllegalArgumentException("Il docente da aggiornare non può essere null");
        }
        
        String sql="UPDATE docenti SET nome = ?, cognome = ? WHERE email = ?";
    
        try(Connection conn=DriverManager.getConnection(dbPath);
                PreparedStatement pstmt=conn.prepareStatement(sql)){
            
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
     * @post I dati e l'email del docente corrispondente a vecchiaEmail sono stati aggiornati nel database SQLite.
     * 
     * @param[in] vecchiaEmail Email precedente del docente da aggiornare.
     * @param[in] docenteAggiornato Oggetto Docente contenente la nuova email e i nuovi dati anagrafici.
     * @throws IllegalArgumentException Se vecchiaEmail è nulla/vuota o docenteAggiornato è null.
     */
    @Override
    public void aggiornaConEmail(String vecchiaEmail, Docente docenteAggiornato) {
        if (vecchiaEmail == null || vecchiaEmail.trim().isEmpty() || docenteAggiornato == null) {
            throw new IllegalArgumentException("Parametri non validi per l'aggiornamento del docente");
        }

        String sql = "UPDATE docenti SET email = ?, nome = ?, cognome = ? WHERE email = ?";

        try (Connection conn = DriverManager.getConnection(dbPath);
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
     * @brief Elimina un'istanza di Docente dal sistema di persistenza individuandola tramite la sua email.
     * 
     * @pre email != null && !email.trim().isEmpty()
     * @post Il docente con email pari al parametro passato non è più presente nel database SQLite.
     * 
     * @param[in] email Indirizzo email istituzionale univoco del docente da eliminare.
     * @throws IllegalArgumentException Se l'email passata è nulla o vuota.
     */
    @Override
    public void elimina(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("L'email del docente da eliminare non può essere nullo o vuoto");
        }

        String sql = "DELETE FROM docenti WHERE email = ?";

        try (Connection conn = DriverManager.getConnection(dbPath);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante l'eliminazione del docente dal database: " + e.getMessage(), e);
        }
    }

     /**
     * @brief Elimina tutte le istanze di Docente presenti nel sistema di persistenza.
     * 
     * @post La tabella docenti nel database SQLite non contiene alcuna riga.
     */
    @Override
    public void eliminaTutti() {
        String sql="DELETE FROM docenti";
        
        try(Connection conn=DriverManager.getConnection(dbPath);
                Statement stmt=conn.createStatement()){
            
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante lo svuotamento della tabella docenti: " + e.getMessage(), e);
        }
    }
}
