/**
 * @file Aula.java
 * @brief   Definizione della classe Aula.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.model;

import java.util.Objects;

/**
 * @brief Rappresenta un'aula di un dipartimento universitario.
 * 
 * @invariant id != null && !id.trim().isEmpty()
 * @invariant nome != null && !nome.trim().isEmpty()
 * @invariant edificio != null && !edificio.trim().isEmpty()
 * @invariant capienza > 0
*/
public class Aula {
    private String id; /**< Codice identificativo univoco dell'aula */
    private String nome;/**< Nome dell'aula */
    private String edificio;/**< Edificio in cui si trova l'aula */
    private int piano;/**< Piano dell'edificio in cui si trova l'aula */
    private int capienza;/**< Capienza massima dell'aula */

    /**
     * @brief Costruttore della classe Aula, serve ad istanziare un nuovo oggetto della classe Aula
     * 
     * @pre id != null && !id.trim().isEmpty()
     * @pre nome != null && !nome.trim().isEmpty()
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @pre capienza > 0
     * @post Viene creata una nuova istanza valida di Aula con gli attributi inizializzati ai valori passati come parametri.
     * 
     * @param[in] id Codice identificativo univoco.
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Edificio in cui risiede l'aula.
     * @param[in] piano Piano in cui si trova l'aula.
     * @param[in] capienza Capienza massima dell'aula.
     */
    public Aula(String id, String nome, String edificio, int piano, int capienza) {
        this.id = id;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * @brief Restituisce l'id del chiamante.
     * 
     * @return Id Attributo del chiamante.
     */
    public String getId() {
        return id;
    }

    /**
     * @brief Restituisce il nome del chiamante.
     * 
     * @return Nome Attributo del chiamante.
     */
    public String getNome() {
        return nome;
    }

    /**
     *@brief Restituisce l'edificio del chiamante.
     * 
     * @return Edificio Attributo del chiamante.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano del chiamante.
     * 
     * @return Piano Attributo del chiamante. 
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza del chiamante.
     * 
     * @return Capienza Attributo del chiamante.
     */
    public int getCapienza() {
        return capienza;
    }
    
    /**
     * @brief Imposta il nome dell'aula.
     * 
     * @pre nome != null && !nome.trim().isEmpty()
     * @post L'attributo nome è aggiornato al nuovo valore fornito.
     * 
     * @param[in] nome Il nuovo nome da assegnare all'aula.
     */
    public void setNome(String nome) {
        this.nome = nome;
    }
    
    /**
     * @brief Imposta l'id dell'aula
     * 
     * @pre id != null && !id.trim().isEmpty()
     * @post L'attributo id è aggiornato al nuovo valore fornito.
     * 
     * @param[in] id Il nuovo id da assegnare all'aula.
     */
    public void setIdAula(String id) {
        this.id = id;
    }

    /**
     * @brief Imposta l'edificio dell'aula
     * 
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @post L'attributo edificio è aggiornato al nuovo valore fornito.
     * 
     * @param[in] edificio Il nuovo edificio da assegnare all'aula
     */
    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    /**
     * @brief Imposta il piano dell'aula.
     * 
     * 
     * @param[in] piano  Il nuovo piano da assegnare all'aula.
     */
    public void setPiano(int piano) {
        this.piano = piano;
    }

    /**
     * @brief Imposta la capienza dell'aula.
     * 
     * @pre capienza > 0
     * @post L'attributo capienza è aggiornato al nuovo valore fornito.
     * 
     * @param[in] capienza La nuova capienza da assegnare all'aula.
     */
    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }

    /**
     * @brief Realizza il codice hash dell'aula a partire dal suo id univoco.
     * 
     * @return Intero che rappresenta il codice hash dell'oggetto della classe Aula.
     */
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 83 * hash + Objects.hashCode(this.id);
        return hash;
    }

    /**
     * @brief Confronta l'oggetto passato come parametro con l'oggetto aula che l'ha chiamato e verifica se sono uguali.
     * 
     * Viene utilizzato l'id (codice identificativo univoco) per stabilire se due oggetti della classe Aula sono uguali.
     * 
     * 
     * @param[in] obj Oggetto da confrontare con l'aula.
     * @return Vero (true) se sono uguali, falso (false) se sono diversi.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        Aula aula = (Aula) obj;
        if (!this.id.equals(aula.id)) {
            return false;
        }
        return true;
    }

    /**
     * @brief Realizza una rappresentazione dell'oggetto aula su stringa.
     * 
     * @return Stringa rappresentativa dell'oggetto.
     */
    @Override
    public String toString() {
        return nome + ", Edificio: " + edificio + ", Piano: " + piano + ", Posti: " + capienza;
    }
}
