/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.service; 
import it.unisa.diem.softeng.gestioneaule.model.Aula; 
import java.util.Set; 

/**
 *
 * @author giusi
 */
/*
@brief //gestisce le operazioni di inserimento, modifica, cancellazione e ricerca delle aule
*/
public class GestoreAule { 
    /**
     * @brief aggiunge una nuova aula al gestore
     * @param aula (l'aula da aggiungere)
    * @return restituisce true se l'inserimento va a buon fine, altrimenti false
    */
    public boolean inserisciAula(Aula aula){ 
        
        return false;
    }
    /**
    * @brief modifica i dati di un'aula esistente 
    * @param codice (il codice dell'aula da modificare)
    * @param aulaAggiornata (oggetto Aula con i nuovi dati)
    * @return restituisce true se la modifca va a buon fine, altrimenti false
    */
public boolean modificaAula(String codice, Aula aulaAggiornata){ 
    
    return false;
}  
/**
 * @brief elimina un'aula del gestore in base al codice
 * @param codice (il codice dell'aula da eliminare)
 * @return restituisce true se l'eliminazione va a buon fine, altrimenti false
*/
public boolean eliminaAula(String codice){ 

    return false;
}
/**
 * @brief restituisce l'elenco di tutte le aule registrate
 * @return un Set contenente le aule
*/
public Set<Aula> getElencoAule(){ 

    return null;
}
}
