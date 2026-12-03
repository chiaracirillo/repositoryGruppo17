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
 *
 * @author giusi
 */
/**
 * @brief gestisce le operazioni di inserimento, modifica, cancellazione e ricerca delle aule.
 */
public class GestoreAule { 
    private List<Aula> listaAule;
    private ArchivioStorage storage;

    /**
     * @brief costruttore del gestore aule.
     * @param storage archivio per il salvataggio e caricamento dei dati.
     */
    public GestoreAule(ArchivioStorage storage) {
        this.listaAule = new ArrayList<>();
        this.storage = storage;
    }

    /**
     * @brief aggiunge una nuova aula al gestore.
     * @param aula l'aula da aggiungere.
     * @return restituisce true se l'inserimento va a buon fine, altrimenti false.
     */
    public boolean inserisciAula(Aula aula) { 

        return false;
    }

    /**
     * @brief modifica i dati di un'aula esistente.
     * @param codice il codice dell'aula da modificare.
     * @param aulaAggiornata oggetto Aula con i nuovi dati.
     * @return restituisce true se la modifica va a buon fine, altrimenti false.
     */
    public boolean modificaAula(String codice, Aula aulaAggiornata) { 

        return false;
    }  

    /**
     * @brief elimina un'aula dal gestore in base al codice.
     * @param codice il codice dell'aula da eliminare.
     * @return restituisce true se l'eliminazione va a buon fine, altrimenti false.
     */
    public boolean eliminaAula(String codice) { 

        return false;
    }

    /**
     * @brief restituisce l'elenco di tutte le aule registrate.
     * @return una List contenente le aule.
     */
    public List<Aula> getElencoAule() { 
        return listaAule;
    }
}
