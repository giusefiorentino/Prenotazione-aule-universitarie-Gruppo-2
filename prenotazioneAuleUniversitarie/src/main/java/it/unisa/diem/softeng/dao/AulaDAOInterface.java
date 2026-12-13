/**
 * @file AulaDAOInterface.java
 * @brief Definizione dell'interfaccia AulaDAOInterface.
 *
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 *
 * @author Gruppo2
 */
package it.unisa.diem.softeng.dao;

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
     */
    void salva(Aula aula);

    /**
     * @brief Aggiorna i dati di un'istanza di Aula già presente nel sistema di persistenza.
     *
     * @pre aula != null
     * @post I dati dell'aula corrispondente all'id di aula sono stati aggiornati nel sistema di persistenza.
     *
     * @param[in] aula Oggetto della classe Aula contenente l'id dell'aula da aggiornare e i nuovi valori.
     */
    void aggiorna(Aula aula);

    /**
     * @brief Elimina un'istanza di Aula dal sistema di persistenza individuandola tramite il suo id.
     *
     * @pre idAula != null && !idAula.trim().isEmpty()
     * @post L'aula con identificativo pari a idAula non è più presente nel sistema di persistenza.
     *
     * @param[in] idAula Codice identificativo univoco dell'aula da eliminare.
     */
    //void elimina(String idAula);

    /**
     * @brief Elimina tutte le istanze di Aula presenti nella lista passata come parametro.
     *
     * @post Il sistema di persistenza non contiene alcuna aula presente nella lista passata come parametro.
     * 
     * @param[in] prenotazioni Lista contentente le aule da eliminare.
     */
    void elimina(List<Aula> aule);

    /**
     * @brief Restituisce una mappa composta da tutte le istanze delle aule presenti sul sistema di persistenza.
     *
     * @post Restituisce una mappa non nulla (eventualmente vuota)
     *       contenente tutte le istanze di Aula recuperate dal sistema di persistenza, indicizzate per id.
     *
     * @return Mappa contenente oggetti di tipo Aula associati al proprio identificativo.
     */
    Map<String, Aula> caricaTutti();
}
