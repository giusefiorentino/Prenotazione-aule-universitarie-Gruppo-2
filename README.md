# Gestione Prenotazione Aule Universitarie

Applicazione desktop per la gestione digitalizzata delle aule, delle anagrafiche dei docenti e della pianificazione delle attività didattiche e istituzionali di un dipartimento universitario.

Progetto realizzato per il corso di **Ingegneria del Software** — **A.A. 2026/2027**  
*Dipartimento di Ingegneria dell'Informazione ed Elettrica e Matematica Applicata (DIEM) — Università degli Studi di Salerno*

---

## Team di Sviluppo — Gruppo 2

| Nome e Cognome | Profilo GitHub |
| :--- | :--- |
| `[Raffaele Carrano]` | `[@raffaelecarrano]` |
| `[Giuseppe Fiorentino]` | `[@giusefiorentino]` |
| `[Daniele Di Landro]` | `[@Dany-dl]` |
| `[Adriano Borrelli]` | `[@adribor]` |

---

## Scopo dell'Applicazione

L’applicazione nasce per digitalizzare i processi operativi legati alla gestione delle aule, delle anagrafiche dei docenti e della pianificazione delle attività didattiche e istituzionali all'interno di un dipartimento universitario, sostituendo registrazioni manuali soggette a errori e riducendo inefficienze organizzative, sovrapposizioni d'aula e conflitti temporali.

Il sistema agisce come punto di controllo unico per l'intero ciclo di vita delle prenotazioni — dall'inserimento delle anagrafiche alla verifica delle disponibilità, fino alla consultazione filtrata del registro e al salvataggio permanente dei dati — ed è progettato per l'**addetto alla segreteria**, unico attore che interagisce direttamente con l'interfaccia.

---

## Funzionalità Principali

L'interfaccia grafica (GUI) è organizzata in **tre sezioni operative principali**:

### 1. Gestione Aule
* Inserimento, modifica ed eliminazione delle aule del dipartimento con specifica di **nome**, **edificio**, **piano** e **capienza**.
* Assegnazione automatica di un **codice identificativo univoco** (`AULA-XXXX`) a ciascuna aula.
* Ricerca e filtraggio per codice identificativo, nome, edificio, capienza minima e **disponibilità effettiva in una specifica data e fascia oraria**.

### 2. Gestione Docenti
* Inserimento, modifica ed eliminazione dei profili docente con **nome**, **cognome** ed **e-mail istituzionale** (generata come identificativo univoco).
* Visualizzazione ordinata alfabeticamente per cognome e nome (case-insensitive) con ricerca per nome, cognome o indirizzo e-mail.

### 3. Gestione Prenotazioni
* Creazione, modifica ed eliminazione di prenotazioni **singole** oppure **a ricorrenza settimanale** fino a una data di termine.
* Specifica di data, ora di inizio, ora di fine, docente responsabile, tipologia di attività (es. *Lezione*, *Esame*, *Seminario*) e denominazione del corso/attività, con filtraggio automatico delle sole aule e dei soli docenti liberi nella fascia oraria scelta.
* Ricerca e filtraggio per codice identificativo (`PREN-XXXXXX`), aula, docente, tipologia e denominazione dell'attività.
* In fase di eliminazione di una prenotazione ricorrente, scelta tra rimozione della **singola occorrenza** oppure dell'**intera serie ricorrente** (`RIC-XXXXXX`).

### Vincoli e Controlli di Integrità
* **Assenza di sovrapposizioni temporali:** verifica automatica (sia sulle prenotazioni singole sia su ogni singola occorrenza delle serie ricorrenti) che la stessa aula non sia già occupata in fasce orarie sovrapposte e che il docente non sia assegnato ad attività concomitanti in aule diverse.
* **Eliminazione a cascata:** la rimozione di un'aula o di un docente dall'anagrafica elimina automaticamente tutte le prenotazioni associate, preservando la coerenza dell'archivio.

---

## Tecnologie Utilizzate

* **Linguaggio:** Java (JDK 1.8)
* **Interfaccia Grafica:** JavaFX (FXML + CSS)
* **Build & Dependency Management:** Apache Maven
* **Persistenza Dati:** SQLite (`sqlite-jdbc` 3.45.1.0)
* **Testing:** JUnit 5 (`junit-jupiter-engine` 5.11.3) con test unitari, di integrazione e di carico
* **Documentazione & Modellazione:** Doxygen (`Doxyfile`) e PlantUML (`plantuml-generator-maven-plugin`)

---

## Struttura della Repository

```text
Prenotazione-aule-universitarie-Gruppo-2/
├── Documents/                        # Documentazione HTML generata da Doxygen e Requirements Document e Design Document
├── prenotazioneAuleUniversitarie/    # Progetto Maven / NetBeans
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/it/unisa/diem/softeng/
│   │   │   │   ├── dao/              # Accesso ai dati e gestione SQLite (DatabaseManager, DAO)
│   │   │   │   ├── exception/        # Eccezioni personalizzate di dominio e validazione
│   │   │   │   ├── main/             # Entry point dell'applicazione (Launcher, MainApp)
│   │   │   │   ├── model/            # Entità di dominio (Aula, Docente, Prenotazione, TipoAttivita)
│   │   │   │   ├── service/          # Logica di business, validazioni e gestione conflitti
│   │   │   │   └── controller/       # Controller JavaFX
│   │   │   └── resources/            # File FXML, fogli di stile CSS, immagini e font
│   │   └── test/                     # Suite di test JUnit 5 (Unit, Integrazione, Prestazioni)
│   └── pom.xml                       # Configurazione Maven
├── Doxyfile                          # Configurazione per la generazione della documentazione Doxygen
├── LICENSE                           # Licenza del progetto
└── README.md                         # Documentazione principale del repository
