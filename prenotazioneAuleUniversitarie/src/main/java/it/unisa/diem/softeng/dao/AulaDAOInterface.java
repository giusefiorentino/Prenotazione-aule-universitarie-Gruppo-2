/**
 * @file AulaDAOInterface.java
 * @brief   Definizione dell'interfaccia AulaDAOInterface.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.model.Aula;
import java.util.List;

/**
 * @brief Interfaccia che dichiara i metodi di salvataggio e caricamento degli oggetti di classe Aula su
 * sistema di persistenza
 */
public interface AulaDAOInterface {
    
    /**
     * @brief Salva tutte le istanze delle aule presenti nella lista su sistema di persistenza.
     * 
     * @param[in] aule Lista di oggetti della classe Aula
     */
    void salvaTutti(List<Aula> aule);
    
    /**
     * @brief Restituisce una lista composta da tutte le istanze delle aule presenti sul sistema di persistenza.
     * 
     * @return Lista contenente oggetti di tipo Aula
     */
    List<Aula> caricaTutti();
}
