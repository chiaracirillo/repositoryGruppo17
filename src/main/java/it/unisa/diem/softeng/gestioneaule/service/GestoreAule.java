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
     * @post la lista delle aule è inizializzata e popolata dall'archivio se disponibile
     */
    public GestoreAule(ArchivioStorage storage) {
        this.listaAule = new ArrayList<>();
        this.storage = storage;
        if (this.storage != null) {
            try {
                List<Aula> caricate = this.storage.caricaAule();
                if (caricate != null) {
                    this.listaAule.addAll(caricate);
                }
            } catch (IOException ex) {
                throw new IllegalStateException("Impossibile caricare l'archivio delle aule.", ex);
            }
        }
    }

    /**
     * @brief salva la lista corrente delle aule sull'archivio se disponibile
     * @return true se il salvataggio riesce (o se storage è null), false in caso di errore di I/O
     */
    private boolean salvaSuArchivio() {
        if (this.storage != null) {
            try {
                this.storage.salvaAule(this.listaAule);
                return true;
            } catch (IOException ex) {
                System.err.println("Errore durante il salvataggio delle aule: " + ex.getMessage());
                return false;
            }
        }
        return true;
    }

    /**
     * @brief cerca l'indice di un'aula nella lista in base al codice (case-insensitive)
     * @param codice (codice identificativo dell'aula)
     * @return indice dell'aula se trovata, altrimenti -1
     */
    private int trovaIndicePerCodice(String codice) {
        if (codice == null) {
            return -1;
        }
        for (int i = 0; i < listaAule.size(); i++) {
            Aula corrente = listaAule.get(i);
            if (corrente != null && corrente.getCodice() != null
                    && codice.trim().equalsIgnoreCase(corrente.getCodice().trim())) {
                return i;
            }
        }
        return -1;
    }

    /**
     * @brief aggiunge una nuova aula al gestore
     * @param aula (aula da aggiungere)
     * @return restituisce true se l'inserimento e il salvataggio vanno a buon fine, altrimenti false
     * @pre aula != null
     * @post se l'inserimento riesce, l'aula è presente nell'elenco e salvata nell'archivio
     */
    public boolean inserisciAula(Aula aula) {
        if (aula == null || aula.getCodice() == null || aula.getCodice().trim().isEmpty()) {
            return false;
        }
        if (trovaIndicePerCodice(aula.getCodice()) != -1) {
            return false;
        }
        listaAule.add(aula);
        if (!salvaSuArchivio()) {
            listaAule.remove(listaAule.size() - 1);
            return false;
        }
        return true;
    }

    /**
     * @brief modifica i dati di un'aula esistente mantenendo lo stesso codice identificativo
     * @param codice (codice dell'aula da modificare)
     * @param aulaAggiornata (oggetto Aula con i nuovi dati)
     * @return restituisce true se la modifica e il salvataggio vanno a buon fine, altrimenti false
     * @pre codice != null && aulaAggiornata != null
     * @post se l'aula esiste e mantiene lo stesso codice, i suoi dati sono aggiornati nell'archivio
     */
    public boolean modificaAula(String codice, Aula aulaAggiornata) {
        if (codice == null || codice.trim().isEmpty() || aulaAggiornata == null) {
            return false;
        }
        int indice = trovaIndicePerCodice(codice);
        if (indice == -1) {
            return false;
        }
        String nuovoCodice = aulaAggiornata.getCodice();
        if (nuovoCodice == null || !codice.trim().equalsIgnoreCase(nuovoCodice.trim())) {
            return false;
        }
        Aula precedente = listaAule.get(indice);
        listaAule.set(indice, aulaAggiornata);
        if (!salvaSuArchivio()) {
            listaAule.set(indice, precedente);
            return false;
        }
        return true;
    }

    /**
     * @brief elimina un'aula dal gestore in base al codice
     * @param codice (codice dell'aula da eliminare)
     * @return restituisce true se l'eliminazione e il salvataggio vanno a buon fine, altrimenti false
     * @pre codice != null
     * @post se l'aula esiste, viene rimossa dall'elenco e dall'archivio
     */
    public boolean eliminaAula(String codice) {
        int indice = trovaIndicePerCodice(codice);
        if (indice == -1) {
            return false;
        }
        Aula rimossa = listaAule.remove(indice);
        if (!salvaSuArchivio()) {
            listaAule.add(indice, rimossa);
            return false;
        }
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
