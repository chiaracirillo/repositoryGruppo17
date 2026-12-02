/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.storage;

import it.unisa.diem.softeng.gestioneaule.model.Aula;
import it.unisa.diem.softeng.gestioneaule.model.Docente;
import it.unisa.diem.softeng.gestioneaule.model.Prenotazione;
import java.io.IOException;
import java.util.List;
/**
 *
 * @author ariannaapicella
 */
/**
 * @brief Implementazione della persistenza dell'archivio su file locali di testo strutturati.
 *
 * Gestisce lettura e scrittura dei dati di aule, docenti e prenotazioni
 * senza dipendere da database esterni, preservando l'integrità dei riferimenti.
 */
public class ArchivioFileStorage implements ArchivioStorage {

    private final String percorsoFileAule;
    private final String percorsoFileDocenti;
    private final String percorsoFilePrenotazioni;

    /**
     * @brief Costruttore della classe ArchivioFileStorage.
     * @param percorsoFileAule Percorso del file locale per il salvataggio delle aule.
     * @param percorsoFileDocenti Percorso del file locale per il salvataggio dei docenti.
     * @param percorsoFilePrenotazioni Percorso del file locale per il salvataggio delle prenotazioni.
     * @pre I percorsi forniti non sono nulli né vuoti.
     * @post L'istanza è inizializzata con i percorsi dei file di archivio.
     */
    public ArchivioFileStorage(String percorsoFileAule, String percorsoFileDocenti, String percorsoFilePrenotazioni) {
        this.percorsoFileAule = percorsoFileAule;
        this.percorsoFileDocenti = percorsoFileDocenti;
        this.percorsoFilePrenotazioni = percorsoFilePrenotazioni;
    }

    /**
     * @brief Salva l'elenco delle aule sul file locale configurato.
     * @param aule Lista delle aule da scrivere su file.
     * @pre aule != null
     * @post Il file delle aule contiene lo stato aggiornato della lista.
     * @throws IOException In caso di errore di scrittura sul file system.
     */
    @Override
    public void salvaAule(List<Aula> aule) throws IOException {
        throw new UnsupportedOperationException("Da implementare nella fase di sviluppo.");
    }

    /**
     * @brief Legge l'elenco delle aule dal file locale configurato.
     * @return Lista delle aule caricate, oppure lista vuota se il file non esiste.
     * @pre Il percorso del file aule è valido.
     * @post Restituisce la lista delle aule senza chiudere l'applicazione in caso di archivio assente.
     * @throws IOException In caso di file corrotto o non leggibile.
     */
    @Override
    public List<Aula> caricaAule() throws IOException {
        throw new UnsupportedOperationException("Da implementare nella fase di sviluppo.");
    }

    /**
     * @brief Salva l'elenco dei docenti sul file locale configurato.
     * @param docenti Lista dei docenti da scrivere su file.
     * @pre docenti != null
     * @post Il file dei docenti contiene lo stato aggiornato della lista.
     * @throws IOException In caso di errore di scrittura sul file system.
     */
    @Override
    public void salvaDocenti(List<Docente> docenti) throws IOException {
        throw new UnsupportedOperationException("Da implementare nella fase di sviluppo.");
    }

    /**
     * @brief Legge l'elenco dei docenti dal file locale configurato.
     * @return Lista dei docenti caricati, oppure lista vuota se il file non esiste.
     * @pre Il percorso del file docenti è valido.
     * @post Restituisce la lista dei docenti senza chiudere l'applicazione in caso di archivio assente.
     * @throws IOException In caso di file corrotto o non leggibile.
     */
    @Override
    public List<Docente> caricaDocenti() throws IOException {
        throw new UnsupportedOperationException("Da implementare nella fase di sviluppo.");
    }

    /**
     * @brief Salva l'elenco delle prenotazioni sul file locale configurato.
     * @param prenotazioni Lista delle prenotazioni da scrivere su file.
     * @pre prenotazioni != null
     * @post Il file delle prenotazioni conserva dati e riferimenti ad aule e docenti.
     * @throws IOException In caso di errore di scrittura sul file system.
     */
    @Override
    public void salvaPrenotazioni(List<Prenotazione> prenotazioni) throws IOException {
        throw new UnsupportedOperationException("Da implementare nella fase di sviluppo.");
    }

    /**
     * @brief Legge l'elenco delle prenotazioni dal file locale configurato.
     * @return Lista delle prenotazioni caricate, oppure lista vuota se il file non esiste.
     * @pre Il percorso del file prenotazioni è valido.
     * @post Restituisce la lista delle prenotazioni senza chiudere l'applicazione in caso di archivio assente.
     * @throws IOException In caso di file corrotto o non leggibile.
     */
    @Override
    public List<Prenotazione> caricaPrenotazioni() throws IOException {
        throw new UnsupportedOperationException("Da implementare nella fase di sviluppo.");
    }
}