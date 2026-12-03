/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.service; 
import it.unisa.diem.softeng.gestioneaule.model.Aula; 
import it.unisa.diem.softeng.gestioneaule.storage.ArchivioStorage;
import java.util.ArrayList;
import java.util.List; 

/**
 * @brief Gestisce le operazioni di inserimento, modifica, cancellazione e consultazione delle aule.
 *
 * @author giusi
 */
public class GestoreAule { 
    private final List<Aula> listaAule;
    private final ArchivioStorage storage;

    /**
     * @brief Costruttore del gestore aule.
     * @param storage archivio per il salvataggio e caricamento dei dati.
     * @pre storage != null
     * @post la lista delle aule è inizializzata.
     */
    public GestoreAule(ArchivioStorage storage) {
        this.listaAule = new ArrayList<>();
        this.storage = storage;
    }

    /**
     * @brief Aggiunge una nuova aula al gestore.
     * @param aula l'aula da aggiungere.
     * @return restituisce true se l'inserimento va a buon fine, altrimenti false.
     * @pre aula != null
     * @post se l'inserimento riesce, l'aula è presente nell'elenco e salvata nell'archivio.
     */
    public boolean inserisciAula(Aula aula) { 
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica i dati di un'aula esistente.
     * @param codice il codice dell'aula da modificare.
     * @param aulaAggiornata oggetto Aula con i nuovi dati.
     * @return restituisce true se la modifica va a buon fine, altrimenti false.
     * @pre codice != null && aulaAggiornata != null
     * @post se l'aula esiste, i suoi dati sono aggiornati nell'archivio.
     */
    public boolean modificaAula(String codice, Aula aulaAggiornata) { 
        throw new UnsupportedOperationException("Da implementare");
    }  

    /**
     * @brief Elimina un'aula dal gestore in base al codice.
     * @param codice il codice dell'aula da eliminare.
     * @return restituisce true se l'eliminazione va a buon fine, altrimenti false.
     * @pre codice != null
     * @post se l'aula esiste, viene rimossa dall'elenco e dall'archivio.
     */
    public boolean eliminaAula(String codice) { 
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'elenco di tutte le aule registrate.
     * @return una List contenente le aule.
     * @post la lista interna non viene modificata.
     */
    public List<Aula> getElencoAule() { 
        throw new UnsupportedOperationException("Da implementare");
    }
}