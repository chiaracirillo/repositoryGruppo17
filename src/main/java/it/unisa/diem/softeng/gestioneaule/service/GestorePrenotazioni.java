package it.unisa.diem.softeng.gestioneaule.service;

import it.unisa.diem.softeng.gestioneaule.model.Aula;
import it.unisa.diem.softeng.gestioneaule.model.Docente;
import it.unisa.diem.softeng.gestioneaule.model.Prenotazione;
import it.unisa.diem.softeng.gestioneaule.storage.ArchivioStorage;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * @brief Gestisce le prenotazioni delle aule e i controlli collegati.
 *
 * @invariant listaPrenotazioni != null
 * @author chiar
 */
public class GestorePrenotazioni {

    private final List<Prenotazione> listaPrenotazioni;
    private final ArchivioStorage storage;

    /**
     * @brief Crea il gestore e gli assegna l'archivio da usare.
     * @param storage archivio per salvare e caricare le prenotazioni
     * @pre storage != null
     * @post la lista delle prenotazioni è inizializzata
     */
    public GestorePrenotazioni(ArchivioStorage storage) {
        this.listaPrenotazioni = new ArrayList<>();
        this.storage = Objects.requireNonNull(storage, "Lo storage non può essere null.");
        try {
            List<Prenotazione> caricate = this.storage.caricaPrenotazioni();
            if (caricate != null) {
                this.listaPrenotazioni.addAll(caricate);
            }
        } catch (IOException errore) {
            throw new IllegalStateException("Impossibile caricare le prenotazioni dall'archivio.", errore);
        }
    }

    /**
     * @brief Controlla che aula e docente siano liberi nell'orario indicato.
     * @param aula aula richiesta
     * @param docente docente responsabile
     * @param data giorno della prenotazione
     * @param oraInizio ora di inizio
     * @param oraFine ora di fine
     * @return true se aula e docente sono disponibili
     * @pre aula, docente, data, oraInizio e oraFine non sono null
     * @pre oraInizio deve precedere oraFine
     * @post la lista delle prenotazioni non cambia
     */
    public boolean verificaDisponibilita(Aula aula, Docente docente, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        Objects.requireNonNull(aula, "L'aula non può essere null.");
        Objects.requireNonNull(docente, "Il docente non può essere null.");
        Objects.requireNonNull(data, "La data non può essere null.");
        Objects.requireNonNull(oraInizio, "L'ora di inizio non può essere null.");
        Objects.requireNonNull(oraFine, "L'ora di fine non può essere null.");
        if (!oraInizio.isBefore(oraFine)) {
            throw new IllegalArgumentException("L'ora di inizio deve precedere l'ora di fine.");
        }
        LocalDateTime inizioRichiesto = LocalDateTime.of(data, oraInizio);
        LocalDateTime fineRichiesta = LocalDateTime.of(data, oraFine);
        for (Prenotazione esistente : listaPrenotazioni) {
            if (siSovrappongono(esistente.getInizio(), esistente.getFine(), inizioRichiesto, fineRichiesta)) {
                if (stessaAula(esistente.getAula(), aula) || stessoDocente(esistente.getDocenteResponsabile(), docente)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * @brief Aggiunge una prenotazione singola, dopo averne controllato la disponibilità.
     * @param prenotazione prenotazione da inserire
     * @return true se l'inserimento riesce
     * @pre prenotazione != null
     * @post se l'inserimento riesce, la prenotazione viene salvata
     */
    public boolean aggiungiPrenotazioneSingola(Prenotazione prenotazione) {
        validaPrenotazione(prenotazione);
        if (!verificaDisponibilita(prenotazione.getAula(), prenotazione.getDocenteResponsabile(),
                prenotazione.getInizio().toLocalDate(), prenotazione.getInizio().toLocalTime(),
                prenotazione.getFine().toLocalTime())) {
            return false;
        }
        listaPrenotazioni.add(prenotazione);
        salvaConRollback(() -> listaPrenotazioni.remove(prenotazione));
        return true;
    }

    /**
     * @brief Crea le prenotazioni settimanali a partire da quella indicata.
     * @param prenotazioneBase dati della prima prenotazione
     * @param dataFineRicorrenza ultimo giorno della serie
     * @return prenotazioni create
     * @pre prenotazioneBase e dataFineRicorrenza non sono null
     * @post la serie viene aggiunta solo se tutte le occorrenze sono disponibili
     */
    public List<Prenotazione> aggiungiSerieRicorrente(Prenotazione prenotazioneBase, LocalDate dataFineRicorrenza) {
        validaPrenotazione(prenotazioneBase);
        Objects.requireNonNull(dataFineRicorrenza, "La data finale non può essere null.");
        LocalDate dataInizio = prenotazioneBase.getInizio().toLocalDate();
        if (!dataFineRicorrenza.isAfter(dataInizio)) {
            throw new IllegalArgumentException("La data finale deve essere successiva alla data iniziale.");
        }
        String idSerie = "SER-" + UUID.randomUUID();
        List<Prenotazione> occorrenze = new ArrayList<>();
        LocalTime oraInizio = prenotazioneBase.getInizio().toLocalTime();
        LocalTime oraFine = prenotazioneBase.getFine().toLocalTime();
        for (LocalDate giorno = dataInizio; !giorno.isAfter(dataFineRicorrenza); giorno = giorno.plusWeeks(1)) {
            if (!verificaDisponibilita(prenotazioneBase.getAula(), prenotazioneBase.getDocenteResponsabile(), giorno, oraInizio, oraFine)) {
                return new ArrayList<>();
            }
            occorrenze.add(new Prenotazione(
                    prenotazioneBase.getAula(),
                    prenotazioneBase.getDocenteResponsabile(),
                    prenotazioneBase.getTipoAttivita(),
                    prenotazioneBase.getDenominazioneAttivita(),
                    LocalDateTime.of(giorno, oraInizio),
                    LocalDateTime.of(giorno, oraFine),
                    true,
                    dataFineRicorrenza,
                    idSerie));
        }
        listaPrenotazioni.addAll(occorrenze);
        salvaConRollback(() -> listaPrenotazioni.removeAll(occorrenze));
        return new ArrayList<>(occorrenze);
    }

    /**
     * @brief Rimuove una prenotazione dall'archivio.
     * @param prenotazione prenotazione da rimuovere
     * @return true se la prenotazione è stata trovata e rimossa
     * @pre prenotazione != null
     * @post la prenotazione rimossa non compare più nell'archivio
     */
    public boolean rimuoviPrenotazioneSingola(Prenotazione prenotazione) {
        Objects.requireNonNull(prenotazione, "La prenotazione non può essere null.");
        int indice = trovaIndicePrenotazione(prenotazione);
        if (indice < 0) {
            return false;
        }
        Prenotazione rimossa = listaPrenotazioni.remove(indice);
        salvaConRollback(() -> listaPrenotazioni.add(indice, rimossa));
        return true;
    }

    /**
     * @brief Rimuove le occorrenze future di una serie ricorrente.
     * @param idSerie identificativo della serie
     * @param dataPartenza giorno da cui iniziare la rimozione
     * @return numero di prenotazioni rimosse
     * @pre idSerie e dataPartenza non sono null
     * @post le occorrenze della serie dalla data indicata in poi sono rimosse
     */
    public int rimuoviSerieRicorrente(String idSerie, LocalDate dataPartenza) {
        Objects.requireNonNull(idSerie, "L'identificativo della serie non può essere null.");
        Objects.requireNonNull(dataPartenza, "La data di partenza non può essere null.");
        if (idSerie.trim().isEmpty()) {
            return 0;
        }
        List<Prenotazione> backup = new ArrayList<>(listaPrenotazioni);
        int rimosse = 0;
        for (int i = listaPrenotazioni.size() - 1; i >= 0; i--) {
            Prenotazione p = listaPrenotazioni.get(i);
            if (idSerie.equals(p.getIdSerie()) && !p.getInizio().toLocalDate().isBefore(dataPartenza)) {
                listaPrenotazioni.remove(i);
                rimosse++;
            }
        }

        if (rimosse == 0) {
            return 0;
        }

        aggiornaTermineSerieResidua(idSerie);
        salvaConRollback(() -> {
            listaPrenotazioni.clear();
            listaPrenotazioni.addAll(backup);
        });
        return rimosse;
    }

    /**
     * @brief Cerca le aule libere nella fascia oraria indicata.
     * @param tutteLeAule elenco delle aule presenti nel sistema
     * @param data giorno da controllare
     * @param oraInizio ora di inizio
     * @param oraFine ora di fine
     * @return aule senza prenotazioni sovrapposte
     * @pre gli argomenti non sono null
     * @pre oraInizio deve precedere oraFine
     * @post la lista delle prenotazioni non cambia
     */
    public List<Aula> cercaAuleLibere(List<Aula> tutteLeAule, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        Objects.requireNonNull(tutteLeAule, "La lista delle aule non può essere null.");
        Objects.requireNonNull(data, "La data non può essere null.");
        Objects.requireNonNull(oraInizio, "L'ora di inizio non può essere null.");
        Objects.requireNonNull(oraFine, "L'ora di fine non può essere null.");

        if (!oraInizio.isBefore(oraFine)) {
            throw new IllegalArgumentException("L'ora di inizio deve precedere quella di fine.");
        }
        LocalDateTime inizioRichiesto = LocalDateTime.of(data, oraInizio);
        LocalDateTime fineRichiesta = LocalDateTime.of(data, oraFine);
        List<Aula> libere = new ArrayList<>();
        for (Aula aula : tutteLeAule) {
            if (aula == null) {
                continue;
            }
            boolean occupata = false;
            for (Prenotazione p : listaPrenotazioni) {
                if (stessaAula(p.getAula(), aula) && siSovrappongono(p.getInizio(), p.getFine(), inizioRichiesto, fineRichiesta)) {
                    occupata = true;
                    break;
                }
            }
            if (!occupata) {
                libere.add(aula);
            }
        }
        return libere;
    }

    /**
     * @brief Restituisce tutte le prenotazioni in ordine cronologico.
     * @return elenco ordinato delle prenotazioni
     * @post la lista interna non viene modificata
     */
    public List<Prenotazione> getTutteLePrenotazioni() {
        List<Prenotazione> risultato = new ArrayList<>(listaPrenotazioni);
        risultato.sort(Comparator.comparing(Prenotazione::getInizio).thenComparing(Prenotazione::getFine));
        return risultato;
    }

    /**
     * @brief Restituisce le prenotazioni associate a un'aula.
     * @param aula aula da cercare
     * @return prenotazioni dell'aula in ordine cronologico
     * @pre aula != null
     * @post la lista interna non viene modificata
     */
    public List<Prenotazione> getPrenotazioniPerAula(Aula aula) {
        Objects.requireNonNull(aula, "L'aula non può essere null.");
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : listaPrenotazioni) {
            if (stessaAula(p.getAula(), aula)) {
                risultato.add(p);
            }
        }
        risultato.sort(Comparator.comparing(Prenotazione::getInizio).thenComparing(Prenotazione::getFine));
        return risultato;
    }

    /**
     * @brief Restituisce le prenotazioni assegnate a un docente.
     * @param docente docente da cercare
     * @return prenotazioni del docente in ordine cronologico
     * @pre docente != null
     * @post la lista interna non viene modificata
     */
    public List<Prenotazione> getPrenotazioniPerDocente(Docente docente) {
        Objects.requireNonNull(docente, "Il docente non può essere null.");
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : listaPrenotazioni) {
            if (stessoDocente(p.getDocenteResponsabile(), docente)) {
                risultato.add(p);
            }
        }
        risultato.sort(Comparator.comparing(Prenotazione::getInizio).thenComparing(Prenotazione::getFine));
        return risultato;
    }

    /**
     * @brief Aggiorna il riferimento al docente in tutte le prenotazioni associate e salva su archivio.
     * @param emailPrecedente email precedente del docente modificato
     * @param docenteAggiornato oggetto Docente aggiornato
     * @pre emailPrecedente != null && docenteAggiornato != null
     * @post tutte le prenotazioni del docente puntano al nuovo oggetto e sono salvate su archivio
     * @throws IllegalStateException se il salvataggio sull'archivio fallisce (con rollback in memoria)
     */
    public void aggiornaRiferimentoDocente(String emailPrecedente, Docente docenteAggiornato) {
        Objects.requireNonNull(emailPrecedente, "L'email precedente non può essere null.");
        Objects.requireNonNull(docenteAggiornato, "Il docente aggiornato non può essere null.");

        List<Prenotazione> backup = new ArrayList<>(listaPrenotazioni);
        boolean modificato = false;

        for (int i = 0; i < listaPrenotazioni.size(); i++) {
            Prenotazione p = listaPrenotazioni.get(i);
            Docente responsabile = p.getDocenteResponsabile();
            if (responsabile != null && responsabile.getEmail() != null
                    && emailPrecedente.trim().equalsIgnoreCase(responsabile.getEmail().trim())) {
                listaPrenotazioni.set(i, new Prenotazione(
                        p.getAula(),
                        docenteAggiornato,
                        p.getTipoAttivita(),
                        p.getDenominazioneAttivita(),
                        p.getInizio(),
                        p.getFine(),
                        p.isRicorrenzaSettimanale(),
                        p.getTermineRicorrenza(),
                        p.getIdSerie()));
                modificato = true;
            }
        }

        if (modificato) {
            salvaConRollback(() -> {
                listaPrenotazioni.clear();
                listaPrenotazioni.addAll(backup);
            });
        }
    }

    /**
     * @brief Aggiorna in memoria il riferimento a un'aula modificata in tutte le prenotazioni associate.
     * @param aulaAggiornata oggetto Aula con i dati aggiornati e lo stesso codice identificativo
     * @pre aulaAggiornata != null
     * @post le prenotazioni dell'aula puntano all'oggetto Aula aggiornato
     */
    public void aggiornaRiferimentoAula(Aula aulaAggiornata) {
        Objects.requireNonNull(aulaAggiornata, "L'aula aggiornata non può essere null.");
        for (int i = 0; i < listaPrenotazioni.size(); i++) {
            Prenotazione p = listaPrenotazioni.get(i);
            if (stessaAula(p.getAula(), aulaAggiornata)) {
                listaPrenotazioni.set(i, new Prenotazione(
                        aulaAggiornata,
                        p.getDocenteResponsabile(),
                        p.getTipoAttivita(),
                        p.getDenominazioneAttivita(),
                        p.getInizio(),
                        p.getFine(),
                        p.isRicorrenzaSettimanale(),
                        p.getTermineRicorrenza(),
                        p.getIdSerie()));
            }
        }
    }

    private boolean siSovrappongono(LocalDateTime inizio1, LocalDateTime fine1, LocalDateTime inizio2, LocalDateTime fine2) {
        return inizio1.isBefore(fine2) && inizio2.isBefore(fine1);
    }

    private boolean stessaAula(Aula a1, Aula a2) {
        if (a1 == null || a2 == null || a1.getCodice() == null || a2.getCodice() == null) {
            return false;
        }
        return a1.getCodice().trim().equalsIgnoreCase(a2.getCodice().trim());
    }

    private boolean stessoDocente(Docente d1, Docente d2) {
        if (d1 == null || d2 == null || d1.getEmail() == null || d2.getEmail() == null) {
            return false;
        }
        return d1.getEmail().trim().equalsIgnoreCase(d2.getEmail().trim());
    }

    private void validaPrenotazione(Prenotazione p) {
        Objects.requireNonNull(p, "La prenotazione non può essere null.");
        Objects.requireNonNull(p.getAula(), "L'aula non può essere null.");
        Objects.requireNonNull(p.getDocenteResponsabile(), "Il docente non può essere null.");
        Objects.requireNonNull(p.getTipoAttivita(), "Il tipo di attività non può essere null.");
        Objects.requireNonNull(p.getInizio(), "Data e ora di inizio non possono essere null.");
        Objects.requireNonNull(p.getFine(), "Data e ora di fine non possono essere null.");
        if (p.getDenominazioneAttivita() == null || p.getDenominazioneAttivita().trim().isEmpty()) {
            throw new IllegalArgumentException("La denominazione dell'attività non può essere vuota.");
        }
        if (!p.getInizio().toLocalDate().equals(p.getFine().toLocalDate())) {
            throw new IllegalArgumentException("Inizio e fine devono appartenere alla stessa data.");
        }
        if (!p.getInizio().isBefore(p.getFine())) {
            throw new IllegalArgumentException("L'ora di inizio deve precedere quella di fine.");
        }
    }

    /**
     * @brief Salva lo stato corrente e ripristina la lista se il salvataggio fallisce.
     * @param ripristina operazione che annulla la modifica appena effettuata
     */
    private void salvaConRollback(Runnable ripristina) {
        try {
            storage.salvaPrenotazioni(new ArrayList<>(listaPrenotazioni));
        } catch (IOException errore) {
            ripristina.run();
            throw new IllegalStateException("Impossibile salvare le prenotazioni nell'archivio.", errore);
        }
    }

    private int trovaIndicePrenotazione(Prenotazione target) {
        for (int i = 0; i < listaPrenotazioni.size(); i++) {
            Prenotazione p = listaPrenotazioni.get(i);
            if (p == target || (stessaAula(p.getAula(), target.getAula())
                    && stessoDocente(p.getDocenteResponsabile(), target.getDocenteResponsabile())
                    && p.getTipoAttivita() == target.getTipoAttivita()
                    && Objects.equals(p.getInizio(), target.getInizio())
                    && Objects.equals(p.getFine(), target.getFine())
                    && Objects.equals(p.getDenominazioneAttivita(), target.getDenominazioneAttivita())
                    && Objects.equals(p.getIdSerie(), target.getIdSerie()))) {
                return i;
            }
        }
        return -1;
    }

    private void aggiornaTermineSerieResidua(String idSerie) {
        LocalDate ultimaDataRimasta = null;
        for (Prenotazione p : listaPrenotazioni) {
            if (idSerie.equals(p.getIdSerie())) {
                LocalDate dataOccorrenza = p.getInizio().toLocalDate();
                if (ultimaDataRimasta == null || dataOccorrenza.isAfter(ultimaDataRimasta)) {
                    ultimaDataRimasta = dataOccorrenza;
                }
            }
        }

        if (ultimaDataRimasta == null) {
            return;
        }

        for (int i = 0; i < listaPrenotazioni.size(); i++) {
            Prenotazione p = listaPrenotazioni.get(i);
            if (idSerie.equals(p.getIdSerie())) {
                listaPrenotazioni.set(i, new Prenotazione(
                        p.getAula(),
                        p.getDocenteResponsabile(),
                        p.getTipoAttivita(),
                        p.getDenominazioneAttivita(),
                        p.getInizio(),
                        p.getFine(),
                        p.isRicorrenzaSettimanale(),
                        ultimaDataRimasta,
                        p.getIdSerie()));
            }
        }
    }
}