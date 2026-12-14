/**
 * @file DocenteDAOInterface.java
 * @brief Definizione dell'interfaccia DocenteDAOInterface.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import java.util.List;
import java.util.Map;

/**
 * @brief Interfaccia che dichiara le operazioni CRUD di persistenza per gli oggetti di classe Docente.
 */
public interface DocenteDAOInterface {

    /**
     * @brief Salva una nuova istanza di Docente nel sistema di persistenza.
     *
     * @pre docente != null
     * @post L'istanza di Docente passata come parametro è salvata in maniera persistente.
     *
     * @param[in] docente Oggetto della classe Docente da salvare.
     */
    void salva(Docente docente) throws DatabaseNonTrovatoException;

    /**
     * @brief Aggiorna i dati di un'istanza di Docente già presente nel sistema di persistenza.
     *
     * @pre docente != null
     * @post I dati del docente corrispondente all'email di docente sono stati aggiornati nel sistema di persistenza.
     *
     * @param[in] docente Oggetto della classe Docente contenente l'email del docente da aggiornare e i nuovi valori.
     */
    void aggiorna(Docente docente) throws DatabaseNonTrovatoException;

    /**
     * @brief Aggiorna i dati e l'email istituzionale di un'istanza di Docente già presente nel sistema di persistenza.
     *
     * @pre vecchiaEmail != null && !vecchiaEmail.trim().isEmpty()
     * @pre docenteAggiornato != null
     * @post I dati e l'email del docente corrispondente a vecchiaEmail sono stati aggiornati nel sistema di persistenza.
     *
     * @param[in] vecchiaEmail Email precedente del docente da aggiornare.
     * @param[in] docenteAggiornato Oggetto Docente contenente la nuova email e i nuovi dati anagrafici.
     */
    void aggiornaConEmail(String vecchiaEmail, Docente docenteAggiornato) throws DatabaseNonTrovatoException;
    
    /**
     * @brief Elimina un'istanza di Docente dal sistema di persistenza individuandola tramite la sua email.
     *
     * @pre email != null && !email.trim().isEmpty()
     * @post Il docente con email pari al parametro passato non è più presente nel sistema di persistenza.
     *
     * @param[in] email Indirizzo email istituzionale univoco del docente da eliminare.
     */
    //void elimina(String email);

    /**
     * @brief Elimina tutte le istanze di Docente presenti nella lista passata come parametro.
     *
     * @post Il sistema di persistenza non contiene alcun docente presente nella lista passata come parametro.
     * 
     * @param[in] prenotazioni Lista contentente i docenti da eliminare.
     */
    void elimina(List<Docente> docenti) throws DatabaseNonTrovatoException;

    /**
     * @brief Restituisce una mappa composta da tutte le istanze dei docenti presenti sul sistema di persistenza.
     *
     * @post Restituisce una mappa non nulla (eventualmente vuota)
     *       contenente tutte le istanze di Docente recuperate dal sistema di persistenza, indicizzate per email.
     *
     * @return Mappa contenente oggetti di tipo Docente associati alla propria email istituzionale.
     */
    Map<String, Docente> caricaTutti() throws DatabaseNonTrovatoException;
}
