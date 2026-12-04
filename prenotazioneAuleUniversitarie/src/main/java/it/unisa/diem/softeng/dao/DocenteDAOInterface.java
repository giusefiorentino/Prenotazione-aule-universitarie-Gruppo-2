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
     * @param[in] docenti Lista di oggetti della classe Docente
     */
    void salvaTutti(List<Docente> docenti);
    
    /**
     * @brief Restituisce una lista composta da tutte le istanze dei docenti presenti sul sistema di persistenza.
     * 
     * @return Lista contenente oggetti di tipo Docente
     */
    List<Docente> caricaTutti();
}
