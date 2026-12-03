/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.service;  
import it.unisa.diem.softeng.gestioneaule.model.Docente; 
import it.unisa.diem.softeng.gestioneaule.storage.ArchivioStorage;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Gestisce le operazioni di inserimento, modifica, cancellazione e consultazione dei docenti.
 *
 * @author giusi
 */
public class GestoreDocenti { 
    private final List<Docente> listaDocenti;
    private final ArchivioStorage storage;

    /**
     * @brief Costruttore del gestore docenti.
     * @param storage archivio per il salvataggio e caricamento dei dati.
     * @pre storage != null
     * @post la lista dei docenti è inizializzata.
     */
    public GestoreDocenti(ArchivioStorage storage) {
        this.listaDocenti = new ArrayList<>();
        this.storage = storage;
    }

    /**
     * @brief Aggiunge un nuovo docente al gestore.
     * @param docente il docente da aggiungere.
     * @return restituisce true se l'inserimento va a buon fine, altrimenti false.
     * @pre docente != null
     * @post se l'inserimento riesce, il docente è presente nell'elenco e salvato nell'archivio.
     */
    public boolean inserisciDocente(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }  

    /**
     * @brief Modifica i dati di un docente esistente.
     * @param email l'email del docente da modificare.
     * @param docenteAggiornato l'oggetto docente con i nuovi dati.
     * @return restituisce true se la modifica va a buon fine, altrimenti false.
     * @pre email != null && docenteAggiornato != null
     * @post se il docente esiste, i suoi dati sono aggiornati nell'archivio.
     */
    public boolean modificaDocente(String email, Docente docenteAggiornato) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina un docente in base all'email.
     * @param email l'email del docente da eliminare.
     * @return restituisce true se l'eliminazione va a buon fine, altrimenti false.
     * @pre email != null
     * @post se il docente esiste, viene rimosso dall'elenco e dall'archivio.
     */
    public boolean eliminaDocente(String email) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'elenco ordinato dei docenti.
     * @return una List contenente i docenti ordinati per cognome e nome.
     * @post la lista interna non viene modificata.
     */
    public List<Docente> getElencoDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }
}