/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.service; 
import it.unisa.diem.softeng.gestioneaule.model.Aula; 
import it.unisa.diem.softeng.gestioneaule.storage.ArchivioStorage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List; 

/**
 * @brief gestisce le operazioni di inserimento, modifica, cancellazione e consultazione delle aule
 *
 * @author giusi
 */
public class GestoreAule { 
    private final List<Aula> listaAule;
    private final ArchivioStorage storage;

    /**
     * @brief costruttore del gestore aule
     * @param storage (archivio per il salvataggio e caricamento dei dati)
     * @pre storage != null
     * @post la lista delle aule è inizializzata
     */
    public GestoreAule(ArchivioStorage storage) {
        this.listaAule = new ArrayList<>();
        this.storage = storage;
    }
    
    /**
     * @brief salva la lista corrente delle aule sull'archivio se dispobinile
     */
    private void salvaSuArchivio(){
        if(this.storage !=null){
            try{
                this.storage.salvaAule(this.listaAule);
            }catch(IOException ex){
            System.err.println("Errore durante il salvataggio delle aule: " +ex.getMessage());
            }
        }
    }
    
    /**
     * @brief cerca l'indice di un'aula nella lista in base al codice (case-insensitive)
     * @param codcie (codcie identificativo dell'aula)
     * @return indice dell'aula se trovata, altrimenti -1
     */
    private int trovaIndicePerCodice(String codice){
        if(codice == null){
            return -1;
        }
        for(int i=0; i < listaAule.size(); i++){
          Aula corrente=listaAule.get(i);
          if(corrente !=null && codice.equalsIgnoreCase(corrente.getCodice())){
            return i;
          }
        }
        return -1;
    }

    /**
     * @brief aggiunge una nuova aula al gestore
     * @param aula (aula da aggiungere)
     * @return restituisce true se l'inserimento va a buon fine, altrimenti false
     * @pre aula != null
     * @post se l'inserimento riesce, l'aula è presente nell'elenco e salvata nell'archivio
     */
    public boolean inserisciAula(Aula aula) { 
        if(aula == null || aula.getCodice() == null || aula.getCodice().trim().isEmpty()){
            return false;
        }
        if(trovaIndicePerCodice(aula.getCodice()) != -1){
            return false;
        }
        listaAule.add(aula);
        salvaSuArchivio();
        return true; 
    }

    /**
     * @brief modifica i dati di un'aula esistente
     * @param codice (codice dell'aula da modificare)
     * @param aulaAggiornata (oggetto Aula con i nuovi dati)
     * @return restituisce true se la modifica va a buon fine, altrimenti false
     * @pre codice != null && aulaAggiornata != null
     * @post se l'aula esiste, i suoi dati sono aggiornati nell'archivio
     */
    public boolean modificaAula(String codice, Aula aulaAggiornata) { 
        if(codice == null || aulaAggiornata == null){
            return false;
        }
        int indice = trovaIndicePerCodice(codice);
        if(indice == -1){
            return false;
        }
        String nuovoCodice = aulaAggiornata.getCodice();
        if(nuovoCodice != null && !nuovoCodice.trim().isEmpty()){
            int indiceDuplicato = trovaIndicePerCodice(nuovoCodice);
            if(indiceDuplicato != -1 && indiceDuplicato != indice){
                return false;
            }
        }
        listaAule.set(indice, aulaAggiornata);
        salvaSuArchivio();
        return true;
    }  

    /**
     * @brief elimina un'aula dal gestore in base al codice
     * @param codice (il codice dell'aula da eliminare)
     * @return restituisce true se l'eliminazione va a buon fine, altrimenti false
     * @pre codice != null
     * @post se l'aula esiste, viene rimossa dall'elenco e dall'archivio
     */
    public boolean eliminaAula(String codice) { 
        int indice = trovaIndicePerCodice(codice);
        if(indice == -1){
            return false;
        }
        listaAule.remove(indice);
        salvaSuArchivio();
        return true;
    }

    /**
     * @brief restituisce l'elenco di tutte le aule registrate
     * @return una List contenente le aule
     * @post la lista interna non viene modificata
     */
    public List<Aula> getElencoAule() { 
        return new ArrayList<>(listaAule);
    }
}