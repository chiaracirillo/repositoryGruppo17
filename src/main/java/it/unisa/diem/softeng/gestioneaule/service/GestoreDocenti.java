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
import java.util.Objects;

/**
 * @brief Gestisce le operazioni di inserimento, modifica, cancellazione e consultazione dei docenti.
 *
 * @author giusi
 */
public class GestoreDocenti {

    private static final String REGEX_EMAIL = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    private final List<Docente> listaDocenti;
    private final ArchivioStorage storage;
    private final GestorePrenotazioni gestorePrenotazioni;

    /**
     * @brief Costruttore del gestore docenti senza collegamento al gestore prenotazioni.
     * @param storage archivio per il salvataggio e caricamento dei dati
     * @pre storage != null
     * @post la lista dei docenti è inizializzata e popolata dall'archivio
     * @throws NullPointerException se storage è null
     * @throws IllegalStateException se il caricamento dall'archivio fallisce
     */
    public GestoreDocenti(ArchivioStorage storage) {
        this(storage, null);
    }

    /**
     * @brief Costruttore del gestore docenti con controllo di integrità sulle prenotazioni.
     * @param storage archivio per il salvataggio e caricamento dei dati
     * @param gestorePrenotazioni gestore prenotazioni per aggiornare e verificare i riferimenti (può essere null)
     * @pre storage != null
     * @post la lista dei docenti è inizializzata e popolata dall'archivio
     * @throws NullPointerException se storage è null
     * @throws IllegalStateException se il caricamento dall'archivio fallisce
     */
    public GestoreDocenti(ArchivioStorage storage, GestorePrenotazioni gestorePrenotazioni) {
        this.listaDocenti = new ArrayList<>();
        this.storage = Objects.requireNonNull(storage, "Lo storage non può essere null.");
        this.gestorePrenotazioni = gestorePrenotazioni;
        try {
            List<Docente> caricati = this.storage.caricaDocenti();
            if (caricati != null) {
                this.listaDocenti.addAll(caricati);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Impossibile caricare l'archivio dei docenti.", ex);
        }
    }

    /**
     * @brief Salva la lista corrente dei docenti sull'archivio.
     * @return true se il salvataggio riesce, false in caso di errore di I/O
     */
    private boolean salvaSuArchivio() {
        try {
            this.storage.salvaDocenti(this.listaDocenti);
            return true;
        } catch (IOException ex) {
            System.err.println("Errore durante il salvataggio dei docenti: " + ex.getMessage());
            return false;
        }
    }

    /**
     * @brief Cerca l'indice di un docente nella lista in base all'email (case-insensitive).
     * @param email email istituzionale del docente
     * @return indice del docente se trovato, altrimenti -1
     */
    private int trovaIndicePerEmail(String email) {
        if (email == null) {
            return -1;
        }
        for (int i = 0; i < listaDocenti.size(); i++) {
            Docente corrente = listaDocenti.get(i);
            if (corrente != null && corrente.getEmail() != null
                    && email.trim().equalsIgnoreCase(corrente.getEmail().trim())) {
                return i;
            }
        }
        return -1;
    }

    /**
     * @brief Verifica che i campi obbligatori di un docente siano presenti e che l'email abbia un formato valido.
     * @param docente docente da validare
     * @return true se email, nome e cognome sono validi, false altrimenti
     */
    private boolean datiDocenteValidi(Docente docente) {
        return docente != null
                && docente.getEmail() != null && docente.getEmail().trim().matches(REGEX_EMAIL)
                && docente.getNome() != null && !docente.getNome().trim().isEmpty()
                && docente.getCognome() != null && !docente.getCognome().trim().isEmpty();
    }

    /**
     * @brief Aggiunge un nuovo docente al gestore.
     * @param docente docente da aggiungere
     * @return true se l'inserimento e il salvataggio vanno a buon fine, altrimenti false
     * @pre docente != null
     * @post se l'inserimento riesce, il docente è presente nell'elenco e salvato nell'archivio
     */
    public boolean inserisciDocente(Docente docente) {
        if (!datiDocenteValidi(docente)) {
            return false;
        }
        if (trovaIndicePerEmail(docente.getEmail()) != -1) {
            return false;
        }
        listaDocenti.add(docente);
        if (!salvaSuArchivio()) {
            listaDocenti.remove(listaDocenti.size() - 1);
            return false;
        }
        return true;
    }

    /**
     * @brief Modifica i dati di un docente esistente e aggiorna i riferimenti nelle prenotazioni associate.
     * @param email email del docente da modificare
     * @param docenteAggiornato oggetto Docente con i nuovi dati
     * @return true se la modifica e il salvataggio vanno a buon fine, altrimenti false
     * @pre email != null && docenteAggiornato != null
     * @post se il docente esiste, i suoi dati e i riferimenti nelle prenotazioni sono aggiornati nell'archivio
     */
    public boolean modificaDocente(String email, Docente docenteAggiornato) {
        if (email == null || email.trim().isEmpty() || !datiDocenteValidi(docenteAggiornato)) {
            return false;
        }
        int indice = trovaIndicePerEmail(email);
        if (indice == -1) {
            return false;
        }
        int indiceDuplicato = trovaIndicePerEmail(docenteAggiornato.getEmail());
        if (indiceDuplicato != -1 && indiceDuplicato != indice) {
            return false;
        }
        Docente precedente = listaDocenti.get(indice);
        listaDocenti.set(indice, docenteAggiornato);
        if (!salvaSuArchivio()) {
            listaDocenti.set(indice, precedente);
            return false;
        }
        if (gestorePrenotazioni != null) {
            try {
                gestorePrenotazioni.aggiornaRiferimentoDocente(precedente.getEmail(), docenteAggiornato);
            } catch (IllegalStateException ex) {
                listaDocenti.set(indice, precedente);
                salvaSuArchivio();
                return false;
            }
        }
        return true;
    }

    /**
     * @brief Elimina un docente in base all'email, se privo di prenotazioni associate.
     * @param email email del docente da eliminare
     * @return true se l'eliminazione e il salvataggio vanno a buon fine, altrimenti false
     * @pre email != null
     * @post se il docente esiste e non ha prenotazioni associate, viene rimosso dall'elenco e dall'archivio
     */
    public boolean eliminaDocente(String email) {
        int indice = trovaIndicePerEmail(email);
        if (indice == -1) {
            return false;
        }
        Docente daEliminare = listaDocenti.get(indice);
        if (gestorePrenotazioni != null && !gestorePrenotazioni.getPrenotazioniPerDocente(daEliminare).isEmpty()) {
            return false;
        }
        Docente rimosso = listaDocenti.remove(indice);
        if (!salvaSuArchivio()) {
            listaDocenti.add(indice, rimosso);
            return false;
        }
        return true;
    }

    /**
     * @brief Restituisce l'elenco ordinato dei docenti.
     * @return una List contenente i docenti ordinati per cognome e nome
     * @post la lista interna non viene modificata
     */
    public List<Docente> getElencoDocenti() {
        List<Docente> ordinata = new ArrayList<>(listaDocenti);
        ordinata.sort(Comparator
                .comparing(Docente::getCognome, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(Docente::getNome, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(Docente::getEmail, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        return ordinata;
    }
}