/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.service;  
import it.unisa.diem.softeng.gestioneaule.model.Docente; 
import it.unisa.diem.softeng.gestioneaule.storage.ArchivioStorage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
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
    private void salvaSuArchivio() {
        if (this.storage != null) {
            try {
                this.storage.salvaDocenti(this.listaDocenti);
            } catch (IOException ex) {
                System.err.println("Errore durante il salvataggio dei docenti: " + ex.getMessage());
            }
        }
    }
    
    /**
     * @brief cerca l'indice di un docente nella lista in base all'email (case-insensitive)
     * @param email (email istituzionale del docente)
     * @return indice del docente se trovato, altrimenti -1
     */
    private int trovaIndicePerEmail(String email){
        if(email == null) {
            return -1;
        }
        for(int i = 0; i < listaDocenti.size(); i++){
            Docente corrente = listaDocenti.get(i);
            if (corrente != null && corrente.getEmail() != null && email.trim().equalsIgnoreCase(corrente.getEmail().trim())){
                return i;
            }
        }
        return -1;
    }
    
    /**
     * @brief verifica che i campi obbligatori di un docente siano presenti e non vuoti
     * @param docente (docente da validare)
     * @return true se email, nome e cognome sono validi, altrimenti false
     */
    private boolean datiDocenteValidi(Docente docente){
        return docente != null && docente.getEmail() != null && !docente.getEmail().trim().isEmpty() && docente.getNome() != null && !docente.getNome().trim().isEmpty() && docente.getCognome() != null && !docente.getCognome().trim().isEmpty();
    }
    
    /**
     * @brief aggiunge un nuovo docente al gestore
     * @param docente (docente da aggiungere)
     * @return restituisce true se l'inserimento va a buon fine, altrimenti false
     * @pre docente != null
     * @post se l'inserimento riesce, il docente è presente nell'elenco e salvato nell'archivio
     */
    public boolean inserisciDocente(Docente docente){
        if(!datiDocenteValidi(docente)){
            return false;
        }
        if(trovaIndicePerEmail(docente.getEmail()) != -1){
            return false;
        }
        listaDocenti.add(docente);
        salvaSuArchivio();
        return true;
    }

    /**
     * @brief Modifica i dati di un docente esistente
     * @param email (email del docente da modificare)
     * @param docenteAggiornato (oggetto docente con i nuovi dati)
     * @return restituisce true se la modifica va a buon fine, altrimenti false
     * @pre email != null && docenteAggiornato != null
     * @post se il docente esiste, i suoi dati sono aggiornati nell'archivio
     */
    public boolean modificaDocente(String email, Docente docenteAggiornato){
        if(email == null || email.trim().isEmpty() || !datiDocenteValidi(docenteAggiornato)){
            return false;
        }
        int indice = trovaIndicePerEmail(email);
        if(indice == -1){
            return false;
        }
        int indiceDuplicato = trovaIndicePerEmail(docenteAggiornato.getEmail());
        if(indiceDuplicato != -1 && indiceDuplicato != indice){
            return false;
        }
        listaDocenti.set(indice, docenteAggiornato);
        salvaSuArchivio();
        return true;
    }

    /**
     * @brief Elimina un docente in base all'email
     * @param email (email del docente da eliminare)
     * @return restituisce true se l'eliminazione va a buon fine, altrimenti false
     * @pre email != null
     * @post se il docente esiste, viene rimosso dall'elenco e dall'archivio
     */
    public boolean eliminaDocente(String email){
        int indice = trovaIndicePerEmail(email);
        if(indice == -1){
            return false;
        }
        listaDocenti.remove(indice);
        salvaSuArchivio();
        return true;
    }

    /**
     * @brief Restituisce l'elenco ordinato dei docenti.
     * @return una List contenente i docenti ordinati per cognome e nome.
     * @post la lista interna non viene modificata.
     */
    public List<Docente> getElencoDocenti(){
        List<Docente> ordinata = new ArrayList<>(listaDocenti);
        ordinata.sort(Comparator
                .comparing(Docente::getCognome, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(Docente::getNome, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(Docente::getEmail, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        return ordinata;
    }
}