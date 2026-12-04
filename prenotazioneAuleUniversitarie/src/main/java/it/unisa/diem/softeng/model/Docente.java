/**
 * @file Docente.java
 * @brief   Definizione della classe Docente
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
 * @brief Rappresenta un docente di un dipartimento universitario
*/
public class Docente{
    private final String email; /**< Email univoca del docente */
    private String nome; /**< Nome del docente */
    private String cognome; /**< Cognome del docente */
    
    /**
     * @brief Costruttore della classe Docente, serve ad istanziare un nuovo oggetto della classe Docente
     * 
     * @param[in] email Indirizzo mail univoco del docente
     * @param[in] nome Nome del docente
     * @param[in] cognome Cognome del docente
     */
    public Docente(String email, String nome, String cognome) {
        this.email = email;
        this.nome = nome;
        this.cognome = cognome;
    }

    /**
     * @brief Restituisce la mail del chiamante
     * 
     * @return email Attributo del chiamante
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Restituisce il nome del chiamante
     * 
     * @return nome Attributo del chiamante
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce il cognome del chiamante
     * 
     * @return cognome Attributo del chiamante
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Imposta il nome del docente
     * 
     * @param[in] nome Il nuovo nome da assegnare al docente
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Imposta il cognome del docente
     * 
     * @param[in] cognome Il nuovo cognome da assegnare al docente
     */
    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    /**
     * @brief Realizza il codice hash del docente
     * 
     * @return Codice hash
     */
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 61 * hash + Objects.hashCode(this.email);
        return hash;
    }

    /**
     * @brief Confronta l'oggetto passato come parametro con l'oggetto docente che l'ha chiamato e verifica se sono uguali
     * 
     * @param[in] obj Oggetto da confrontare con il docente
     * @return Vero (true) se sono uguali, falso (false) se sono diversi
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Docente other = (Docente) obj;
        if (!Objects.equals(this.email, other.email)) {
            return false;
        }
        return true;
    }

    /**
     * @brief Realizza una rappresentazione dell'oggetto docente su stringa
     * 
     * @return Stringa rappresentativa dell'oggetto
     */
    @Override
    public String toString() {
        return "Docente{" + "email=" + email + ", nome=" + nome + ", cognome=" + cognome + '}';
    }
    
    
}