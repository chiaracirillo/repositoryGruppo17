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
import java.util.Objects;

/**
 * @brief Gestisce le operazioni di inserimento, modifica, cancellazione e consultazione delle aule.
 *
 * @author giusi
 */
public class GestoreAule {

    private final List<Aula> listaAule;
    private final ArchivioStorage storage;
    private final GestorePrenotazioni gestorePrenotazioni;

    /**
     * @brief Costruttore del gestore aule senza collegamento al gestore prenotazioni.
     * @param storage archivio per il salvataggio e caricamento dei dati
     * @pre storage != null
     * @post la lista delle aule è inizializzata e popolata dall'archivio
     * @throws NullPointerException se storage è null
     * @throws IllegalStateException se il caricamento dall'archivio fallisce
     */
    public GestoreAule(ArchivioStorage storage) {
        this(storage, null);
    }

    /**
     * @brief Costruttore del gestore aule con controllo di integrità sulle prenotazioni.
     * @param storage archivio per il salvataggio e caricamento dei dati
     * @param gestorePrenotazioni gestore prenotazioni per verificare i vincoli referenziali (può essere null)
     * @pre storage != null
     * @post la lista delle aule è inizializzata e popolata dall'archivio
     * @throws NullPointerException se storage è null
     * @throws IllegalStateException se il caricamento dall'archivio fallisce
     */
    public GestoreAule(ArchivioStorage storage, GestorePrenotazioni gestorePrenotazioni) {
        this.listaAule = new ArrayList<>();
        this.storage = Objects.requireNonNull(storage, "Lo storage non può essere null.");
        this.gestorePrenotazioni = gestorePrenotazioni;
        try {
            List<Aula> caricate = this.storage.caricaAule();
            if (caricate != null) {
                this.listaAule.addAll(caricate);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Impossibile caricare l'archivio delle aule.", ex);
        }
    }

    /**
     * @brief Salva la lista corrente delle aule sull'archivio.
     * @return true se il salvataggio riesce, false in caso di errore di I/O
     */
    private boolean salvaSuArchivio() {
        try {
            this.storage.salvaAule(this.listaAule);
            return true;
        } catch (IOException ex) {
            System.err.println("Errore durante il salvataggio delle aule: " + ex.getMessage());
            return false;
        }
    }

    /**
     * @brief Verifica che tutti i campi obbligatori e la capienza dell'aula siano validi.
     * @param aula aula da validare
     * @return true se codice, nome, edificio sono non vuoti e capienza è positiva
     */
    private boolean datiAulaValidi(Aula aula) {
        return aula != null
                && aula.getCodice() != null && !aula.getCodice().trim().isEmpty()
                && aula.getNome() != null && !aula.getNome().trim().isEmpty()
                && aula.getEdificio() != null && !aula.getEdificio().trim().isEmpty()
                && aula.getCapienza() > 0;
    }

    /**
     * @brief Cerca l'indice di un'aula nella lista in base al codice (case-insensitive).
     * @param codice codice identificativo dell'aula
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
     * @brief Aggiunge una nuova aula al gestore.
     * @param aula aula da aggiungere
     * @return true se l'inserimento e il salvataggio vanno a buon fine, altrimenti false
     * @pre aula != null
     * @post se l'inserimento riesce, l'aula è presente nell'elenco e salvata nell'archivio
     */
    public boolean inserisciAula(Aula aula) {
        if (!datiAulaValidi(aula)) {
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
     * @brief Modifica i dati di un'aula esistente mantenendo lo stesso codice identificativo.
     * @param codice codice dell'aula da modificare
     * @param aulaAggiornata oggetto Aula con i nuovi dati
     * @return true se la modifica e il salvataggio vanno a buon fine, altrimenti false
     * @pre codice != null && aulaAggiornata != null
     * @post se l'aula esiste e mantiene lo stesso codice, i suoi dati sono aggiornati nell'archivio e nei riferimenti
     */
    public boolean modificaAula(String codice, Aula aulaAggiornata) {
        if (codice == null || codice.trim().isEmpty() || !datiAulaValidi(aulaAggiornata)) {
            return false;
        }
        int indice = trovaIndicePerCodice(codice);
        if (indice == -1) {
            return false;
        }
        if (!codice.trim().equalsIgnoreCase(aulaAggiornata.getCodice().trim())) {
            return false;
        }
        Aula precedente = listaAule.get(indice);
        listaAule.set(indice, aulaAggiornata);
        if (!salvaSuArchivio()) {
            listaAule.set(indice, precedente);
            return false;
        }
        if (gestorePrenotazioni != null) {
            gestorePrenotazioni.aggiornaRiferimentoAula(aulaAggiornata);
        }
        return true;
    }

    /**
     * @brief Elimina un'aula dal gestore in base al codice, se priva di prenotazioni associate.
     * @param codice codice dell'aula da eliminare
     * @return true se l'eliminazione e il salvataggio vanno a buon fine, altrimenti false
     * @pre codice != null
     * @post se l'aula esiste e non ha prenotazioni associate, viene rimossa dall'elenco e dall'archivio
     */
    public boolean eliminaAula(String codice) {
        int indice = trovaIndicePerCodice(codice);
        if (indice == -1) {
            return false;
        }
        Aula daEliminare = listaAule.get(indice);
        if (gestorePrenotazioni != null && !gestorePrenotazioni.getPrenotazioniPerAula(daEliminare).isEmpty()) {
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
     * @brief Restituisce l'elenco di tutte le aule registrate.
     * @return una List contenente le aule
     * @post la lista interna non viene modificata
     */
    public List<Aula> getElencoAule() {
        return new ArrayList<>(listaAule);
    }
}