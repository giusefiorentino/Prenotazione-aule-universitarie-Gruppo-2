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
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    void salva(Docente docente) throws DatabaseNonTrovatoException;

    /**
     * @brief Aggiorna i dati di un'istanza di Docente già presente nel sistema di persistenza.
     *
     * @pre docente != null
     * @post I dati del docente corrispondente all'email di docente sono stati aggiornati nel sistema di persistenza.
     *
     * @param[in] docente Oggetto della classe Docente contenente l'email del docente da aggiornare e i nuovi valori.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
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
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    void aggiornaConEmail(String vecchiaEmail, Docente docenteAggiornato) throws DatabaseNonTrovatoException;

    /**
     * @brief Elimina tutte le istanze di Docente presenti nella lista passata come parametro.
     *
     * @post Il sistema di persistenza non contiene alcun docente presente nella lista passata come parametro.
     *
     * @param[in] docenti Lista contenente i docenti da eliminare.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    void elimina(List<Docente> docenti) throws DatabaseNonTrovatoException;

    /**
     * @brief Restituisce una mappa composta da tutte le istanze dei docenti presenti sul sistema di persistenza.
     *
     * @post Restituisce una mappa non nulla (eventualmente vuota)
     *       contenente tutte le istanze di Docente recuperate dal sistema di persistenza, indicizzate per email.
     *
     * @return Mappa contenente oggetti di tipo Docente associati alla propria email istituzionale.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    Map<String, Docente> caricaTutti() throws DatabaseNonTrovatoException;
}