/**
 * @file AulaDAOInterface.java
 * @brief Definizione dell'interfaccia AulaDAOInterface.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.exception.DatabaseNonTrovatoException;
import it.unisa.diem.softeng.model.Aula;
import java.util.List;
import java.util.Map;

/**
 * @brief Interfaccia che dichiara le operazioni CRUD (Create, Read, Update, Delete)
 *        di persistenza per gli oggetti di classe Aula.
 */
public interface AulaDAOInterface {

    /**
     * @brief Salva una nuova istanza di Aula nel sistema di persistenza.
     *
     * @pre aula != null
     * @post L'istanza di Aula passata come parametro è salvata in maniera persistente.
     *
     * @param[in] aula Oggetto della classe Aula da salvare.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    void salva(Aula aula) throws DatabaseNonTrovatoException;

    /**
     * @brief Aggiorna i dati di un'istanza di Aula già presente nel sistema di persistenza.
     *
     * @pre aula != null
     * @post I dati dell'aula corrispondente all'id di aula sono stati aggiornati nel sistema di persistenza.
     *
     * @param[in] aula Oggetto della classe Aula contenente l'id dell'aula da aggiornare e i nuovi valori.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    void aggiorna(Aula aula) throws DatabaseNonTrovatoException;

    /**
     * @brief Elimina tutte le istanze di Aula presenti nella lista passata come parametro.
     *
     * @post Il sistema di persistenza non contiene alcuna aula presente nella lista passata come parametro.
     *
     * @param[in] aule Lista contenente le aule da eliminare.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    void elimina(List<Aula> aule) throws DatabaseNonTrovatoException;

    /**
     * @brief Restituisce una mappa composta da tutte le istanze delle aule presenti sul sistema di persistenza.
     *
     * @post Restituisce una mappa non nulla (eventualmente vuota)
     *       contenente tutte le istanze di Aula recuperate dal sistema di persistenza, indicizzate per id.
     *
     * @return Mappa contenente oggetti di tipo Aula associati al proprio identificativo.
     * @throws DatabaseNonTrovatoException Se il file del database non viene trovato o è vuoto.
     */
    Map<String, Aula> caricaTutti() throws DatabaseNonTrovatoException;
}