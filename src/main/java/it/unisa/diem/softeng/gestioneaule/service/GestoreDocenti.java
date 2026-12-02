/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.service; //indirizzo della classe; si trova nella rarella service perché qui risiede la logica di gestione dei dati, separata dalla grafica e dalle classi modello
import it.unisa.diem.softeng.gestioneaule.model.Docente; //importare oggetti di tipo Docente che si trovano nel package model
import java.util.Set; //importiamo interfaccia Set di Java, una collezione che garantisce di non avere elementi duplicati (es. 2 docenti con la stessa e-mail)

/**
 *
 * @author giusi
 */
// @brief gestisce le operazioni di inserimento, modifica, cancellazione e ricerca dei docenti 
public class GestoreDocenti { //classe pubblica che farà da contenitore e coordinatore pe tutte le operazioni sui docenti
    /**
     * @brief aggiunge un nuovo docente la gestore
    * @param docente (il docente da aggiungere)
    * @return restituisce true se l'inserimento va a buon fine, altrimenti false
    */
public boolean inserisciDocente(Docente docente){ //metodo per aggiungere un docente; ristituisce un booleano (true/false) a seconda se l'operazione abbia successo o meno (es. se il docente esiste già)
    //TODO:
    return false;
}  
/**
 * @brief modifica i dati di un docente esistente
 * @param email (l'email del docente da modificare)
 * @param docenteAggiornato (l'oggetto docente con i nuovi dati)
 * @return restituisce true se la modifica va a buon fine, altrimenti false
*/
public boolean modificaDocente(String email, Docente docenteAggiornato){ //prende in ingresso l'e-mail univoca del docente da cercare e l'oggetto con i nuovi dati da aggiornare
    //TODO:
    return false;
}
/**
 * @brief elimina un docente in base all'email
 * @param email (l'email del docente da eliminare)
 * @return restituisce true se l'eliminazione va a buon fine, altrimenti false
*/
public boolean eliminaDocente(String email){ //rimuove un docemte dall'archidio basandosi sulla sua e-mail che fa da chiave identificativa univoca
    //TODO:
    return false;
}
/**
 * @brief restituisce l'elenco ordinato dei docenti
 * @return un Set contenente i docenti ordinati per cognome e nome
*/
public Set<Docente> getElencoDocenti(){ //restituisce la collezione di tutti i docenti registrati;
    //TODO:
    return null;
}
}
