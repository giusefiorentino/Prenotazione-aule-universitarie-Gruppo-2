/**
 * @file DocenteService.java
 * @brief   Definizione della classe DocenteService.
 *          
 * Maggiori informazioni e dettagli riguardo il file e i suoi elementi sono presenti nel progetto.
 * 
 * @author Gruppo2
 * 
 * 
*/
package it.unisa.diem.softeng.service;

import it.unisa.diem.softeng.dao.DocenteDAOInterface;
import it.unisa.diem.softeng.exception.DatoDuplicatoException;
import it.unisa.diem.softeng.exception.ValidazioneException;
import it.unisa.diem.softeng.model.Docente;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * @brief Classe di servizio per la gestione dei docenti del dipartimento.
 *
 * Si occupa di verificare che i dati dei docenti siano corretti (es. assenza di duplicati),
 * mantiene aggiornata la mappa dei docenti in memoria e comunica con il DAO
 * per salvare o recuperare i dati dal meccanismo per la persistenza.
 * 
 * @invariant docenteDAO != null
 * @invariant docenti != null
 * @invariant La mappa docenti non contiene elementi nulli né due docenti con la stessa email.
 */
public class DocenteService {
    private final DocenteDAOInterface docenteDAO; /**< Oggetto responsabile del salvataggio delle informazioni in maniera persistente. */
    private final Map<String,Docente> docenti; /**< Collezione di docenti presenti nel dipartimento universitario. */

    /**
     * @brief Costruttore della classe DocenteService, serve ad istanziare un nuovo oggetto della classe DocenteService.
     * 
     * @pre docenteDAO != null
     * @post L'istanza di DocenteService è inizializzata con il DAO specificato e la mappa
     * docenti contiene i dati caricati dalla persistenza.
     * 
     * @param[in] docenteDAO Oggetto responsabile del salvataggio delle informazioni in maniera persistente.
     */
    public DocenteService(DocenteDAOInterface docenteDAO) {
        this.docenteDAO = docenteDAO;
        this.docenti = docenteDAO.caricaTutti();
    }
    
    /**
     * @brief Restituisce una email istituzionale univoca da assegnare ad un docente.
     * 
     * @pre nome != null && !nome.trim().isEmpty() && cognome != null && !cognome.trim().isEmpty()
     * @post Restituisce una stringa email non nulla, non vuota e non ancora presente tra i docenti registrati.
     * 
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @return Email istituzionale univoca.
     */
    public String generaEmail(String nome, String cognome){
        String nomePulito=nome.trim().toLowerCase().replace(" ", "").replace("'", "");
        String cognomePulito=cognome.trim().toLowerCase().replace(" ", "").replace("'", "");
        String mail=nomePulito.charAt(0)+"."+cognomePulito+"@docenti.unisa.it";
        int i=1;
        while(docenti.containsKey(mail)){
            mail=nomePulito.charAt(0)+"."+cognomePulito+i+"@docenti.unisa.it";
            i++;
        }
        return mail;
    }
    
    /**
     * @brief Verifica che i campi anagrafici obbligatori di un docente siano validi.
     * 
     * @pre Nessuna.
     * @post Restituisce true se sia il nome che il cognome sono non nulli e non composti da soli spazi; false altrimenti.
     * 
     * @param[in] nome Nome del docente da validare.
     * @param[in] cognome Cognome del docente da validare.
     * @return true se nome e cognome sono validi, false altrimenti.
     */
    private boolean controlloAttributi(String nome, String cognome) {
        return !(nome==null||nome.trim().isEmpty()||cognome==null||cognome.trim().isEmpty());
    }
    
    /**
    * @brief Verifica se esiste già un docente con gli stessi dati anagrafici nella mappa.
    * 
    * @pre nome != null && cognome != null
    * @post Restituisce true se esiste un docente con lo stesso nome e cognome (escludendo quello con emailDaIgnorare), false altrimenti.
    * 
    * @param[in] nome Nome del docente da verificare.
    * @param[in] cognome Cognome del docente da verificare.
    * @param[in] emailDaIgnorare Email del docente da escludere dal controllo (utile in fase di modifica; null in fase di aggiunta).
    * @return true se esiste un duplicato, false altrimenti.
    */
   private boolean esisteDuplicato(String nome, String cognome, String emailDaIgnorare) {
       String nomePulito = nome.trim();
       String cognomePulito = cognome.trim();

       for (Docente d : docenti.values()) {
           if (emailDaIgnorare != null && emailDaIgnorare.equalsIgnoreCase(d.getEmail())) {
               continue; // Salta il docente stesso durante una modifica
           }

           boolean stessoNome = d.getNome().trim().equalsIgnoreCase(nomePulito);
           boolean stessoCognome = d.getCognome().trim().equalsIgnoreCase(cognomePulito);

           if (stessoNome && stessoCognome) {
               return true;
           }
       }
       return false;
   }
    
    /**
     * @brief Aggiunge un docente al suo attributo docenti e al meccanismo per la persistenza solo
     * se è verificata la validità dei dati.
     * 
     * @pre docente != null
     * @post Se il docente è valido e non duplicato, viene aggiunto alla mappa docenti e salvato tramite docenteDAO;
     * in caso di eccezione, lo stato di docenti rimane invariato.
     * 
     * @param[in] docente Oggetto che verrà potenzialmente inserito nella mappa.
     * @throws DatoDuplicatoException Viene lanciata se il dato è già presente in elenco.
     * @throws ValidazioneException Viene lanciata se i dati inseriti non sono corretti nella forma o nei valori.
     */
    public void aggiungiDocente(Docente docente) throws DatoDuplicatoException, ValidazioneException {
        if(!controlloAttributi(docente.getNome(),docente.getCognome())){
            throw new ValidazioneException("Dati inseriti non validi: verificare nome e cogome.");
        }
        
        if(esisteDuplicato(docente.getNome(),docente.getCognome(),null)){
            throw new DatoDuplicatoException("Docente già esistente.");
        }
        
        String mail=generaEmail(docente.getNome(),docente.getCognome());
        Docente nuovoDocente=new Docente(mail,docente.getNome(),docente.getCognome());
        
        docenteDAO.salva(nuovoDocente);
        docenti.put(mail, nuovoDocente);
    }

    /**
     * @brief Aggiorna i dati di un docente già esistente nel meccanismo per la persistenza e nella mappa,
     * individuandolo tramite la sua email e sovrascrivendo gli altri attributi.
     * 
     * @pre docente != null
     * @post Se i dati sono validi, l'email esiste in docenti e non si creano duplicati, il docente corrispondente
     *       viene aggiornato in memoria e salvato tramite docenteDAO; in caso di eccezione, lo stato rimane invariato.
     * 
     * @param[in] nome Nuovo nome da assegnare al docente.
     * @param[in] cognome Nuovo cognome da assegnare al docente.
     * @param[in] docente Oggetto Docente da modificare (utilizzato per recuperarne l'email identificativa).
     * @throws ValidazioneException Viene lanciata se il docente non esiste o se i nuovi dati inseriti non sono validi.
     * @throws DatoDuplicatoException Viene lanciata se esiste già un altro docente con lo stesso nome e cognome.
     */
    public void modificaDocente(String nome,String cognome,Docente docente) throws ValidazioneException, DatoDuplicatoException{
        if(docente==null || !docenti.containsKey(docente.getEmail())){
            throw new ValidazioneException("Docente da modificare non trovato.");
        }
        
        if (!controlloAttributi(nome,cognome)) {
            throw new ValidazioneException("Dati inseriti non validi: verificare nome e cognome.");
        }
        
        if (esisteDuplicato(nome, cognome,docente.getEmail())) {
            throw new DatoDuplicatoException("Docente già esistente.");
        }
        
        Docente docenteAggiornato=new Docente(docente.getEmail(),nome.trim(),cognome.trim());
        docenteDAO.aggiorna(docenteAggiornato);
        docenti.put(docente.getEmail(), docenteAggiornato);
    }

  /**
     * @brief Elimina un docente già esistente nel meccanismo per la persistenza e nella mappa,
     * individuandolo tramite la sua email.
     * 
     * @pre docente != null
     * @post Se il docente è valido ed esiste nella mappa, viene rimosso da docenti e dal sistema
     *       di persistenza tramite docenteDAO; in caso di eccezione, lo stato rimane invariato.
     * 
     * @param[in] docente Oggetto Docente contenente la mail del docente da eliminare.
     * @throws ValidazioneException Viene lanciata se il docente passato è nullo, privo di email o non presente in elenco.
     */
    public void eliminaDocente(Docente docente) throws ValidazioneException{
        if(docente==null||!docenti.containsKey(docente.getEmail())){
            throw new ValidazioneException("Selezionare un docente valido da eliminare");
        }
        
        docenteDAO.elimina(docente.getEmail());
        docenti.remove(docente.getEmail());
    }

    /**
     * @brief Filtra e restituisce i docenti che contengono il testo cercato (cognome o email).
     *
     * @post Restituisce una lista non nulla contenente tutti e soli i docenti in docenti che soddisfano il filtro di ricerca,
     * senza modificare lo stato interno.
     * 
     * @param[in] filtroTesto Stringa di testo da ricercare nei campi del docente (se vuoto o null, non applica filtri testuali).
     * @return lista dei docenti che corrispondono ai criteri di ricerca (lista vuota se nessun docente soddisfa i requisiti).
     */
    public List<Docente> cercaDocenti(String filtroTesto) {
        List<Docente> risultati=new ArrayList<>();
        String filtro=(filtroTesto==null)?"":filtroTesto.trim().toLowerCase();
        
        for(Docente d:docenti.values()){
            boolean matchTesto=filtro.isEmpty()
                    ||d.getCognome().toLowerCase().contains(filtro)
                    ||d.getEmail().toLowerCase().contains(filtro);
            
            if(matchTesto){
                risultati.add(d);
            }
        }
        return risultati;
    }

    /**
     * @brief Ritorna una lista di docenti ordinata per cognome e poi nome.
     * 
     * @post Restituisce una nuova lista non nulla contenente tutti i docenti ordinati alfabeticamente per cognome e nome,
     * senza modificare l'ordine della mappa interna.
     * 
     * @return lista ordinata per cognome e nome dei docenti.
     */
    public List<Docente> getDocentiOrdinatiPerCognome() {
        List<Docente> docentiOrdinati=new ArrayList<>();
        
        docentiOrdinati.sort(Comparator.comparing(Docente::getCognome,String.CASE_INSENSITIVE_ORDER)
        .thenComparing(Docente::getNome,String.CASE_INSENSITIVE_ORDER));
        
        return docentiOrdinati;
    }

    /**
     * @brief Restituisce tutti i docenti presenti nel meccanismo per la persistenza.
     * 
     * @post Restituisce una mappa non nulla contenente i docenti gestiti dal service.
     * 
     * @return mappa dei docenti presenti nel meccanismo per la persistenza.
     */
    public Map<String,Docente> getTuttiDocenti() {
        return docenti;
    }
}
