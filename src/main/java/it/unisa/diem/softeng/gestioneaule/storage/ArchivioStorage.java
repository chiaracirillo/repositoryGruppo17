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
 * @brief Interfaccia per la persistenza locale dell'archivio del sistema Gestione Aule.
 *
 * Definisce le operazioni di caricamento e salvataggio su file strutturati
 * per le anagrafiche di aule e docenti e per il calendario delle prenotazioni.
 */
public interface ArchivioStorage {

    /**
     * @brief Salva l'elenco completo delle aule nell'archivio persistente.
     * @param aule Lista delle aule da salvare.
     * @pre aule != null
     * @post I dati delle aule sono memorizzati in modo persistente.
     * @throws IOException In caso di errore di scrittura su file.
     */
    void salvaAule(List<Aula> aule) throws IOException;

    /**
     * @brief Carica tutte le aule presenti nell'archivio persistente.
     * @return Lista delle aule caricate (lista vuota se l'archivio non esiste ancora).
     * @pre Il percorso dell'archivio è configurato.
     * @post Restituisce una lista non nulla contenente le aule memorizzate.
     * @throws IOException In caso di file corrotto o errore di lettura.
     */
    List<Aula> caricaAule() throws IOException;

    /**
     * @brief Salva l'elenco completo dei docenti nell'archivio persistente.
     * @param docenti Lista dei docenti da salvare.
     * @pre docenti != null
     * @post I dati dei docenti sono memorizzati in modo persistente.
     * @throws IOException In caso di errore di scrittura su file.
     */
    void salvaDocenti(List<Docente> docenti) throws IOException;

    /**
     * @brief Carica tutti i docenti presenti nell'archivio persistente.
     * @return Lista dei docenti caricati (lista vuota se l'archivio non esiste ancora).
     * @pre Il percorso dell'archivio è configurato.
     * @post Restituisce una lista non nulla contenente i docenti memorizzati.
     * @throws IOException In caso di file corrotto o errore di lettura.
     */
    List<Docente> caricaDocenti() throws IOException;

    /**
     * @brief Salva l'elenco completo delle prenotazioni nell'archivio persistente.
     * @param prenotazioni Lista delle prenotazioni da salvare.
     * @pre prenotazioni != null
     * @post Tutte le prenotazioni e i relativi riferimenti sono salvati in modo persistente.
     * @throws IOException In caso di errore di scrittura su file.
     */
    void salvaPrenotazioni(List<Prenotazione> prenotazioni) throws IOException;

    /**
     * @brief Carica tutte le prenotazioni presenti nell'archivio persistente.
     * @return Lista delle prenotazioni caricate (lista vuota se l'archivio non esiste ancora).
     * @pre Il percorso dell'archivio è configurato.
     * @post Restituisce una lista non nulla contenente le prenotazioni memorizzate.
     * @throws IOException In caso di file corrotto o errore di lettura.
     */
    List<Prenotazione> caricaPrenotazioni() throws IOException;
}
