/**
 * @file DocenteDAOInterface.java
 * @brief   Definizione dell'interfaccia DocenteDAOInterface.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.model.Docente;
import java.util.List;

/**
 * @brief Interfaccia che dichiara i metodi di salvataggio e caricamento degli oggetti di classe Docente su
 * sistema di persistenza
 */
public interface DocenteDAOInterface {
    
    /**
     * @brief Salva tutte le istanze dei docenti presenti nella lista su sistema di persistenza.
     * 
     * @pre docenti != null
     * @post Tutte le istanze di Docente contenute nella lista docenti sono state salvate nel sistema di persistenza.
     * 
     * @param[in] docenti Lista di oggetti della classe Docente
     */
    void salvaTutti(List<Docente> docenti);
    
    /**
     * @brief Restituisce una lista composta da tutte le istanze dei docenti presenti sul sistema di persistenza.
     * 
     * @post Restituisce una lista non nulla (eventualmente vuota) 
     * contenente tutte le istanze di Docente recuperate dal sistema di persistenza.
     * 
     * @return Lista contenente oggetti di tipo Docente
     */
    List<Docente> caricaTutti();
}
