package it.unisa.diem.softeng.gestioneaule.service;

import it.unisa.diem.softeng.gestioneaule.model.Aula;
import it.unisa.diem.softeng.gestioneaule.model.Docente;
import it.unisa.diem.softeng.gestioneaule.model.Prenotazione;
import it.unisa.diem.softeng.gestioneaule.storage.ArchivioStorage;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.util.ArrayList;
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
        this.storage = Objects.requireNonNull(storage,"lo storage non può essere null. ");
        try{
    List<Prenotazione> caricate= this.storage.caricaPrenotazioni();
    if(caricate!= null){
        this.listaPrenotazioni.addAll(caricate);
    }
} catch(IOException errore){
    throw new IllegalStateException( "impossibile caricare le prenotazioni dall'archivio. ", errore);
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
    public boolean verificaDisponibilita(Aula aula,Docente docente,LocalDate data,LocalTime oraInizio,LocalTime oraFine){
        Objects.requireNonNull(aula, "l'aula non può essere null.");
        Objects.requireNonNull(docente, "il docente non può essere null.");
        Objects.requireNonNull(data, "la data non può essere null.");
        Objects.requireNonNull(oraInizio, "l'ora di inizio non può essere null.");
        Objects.requireNonNull(oraFine, "l'ora di fine non può essere null.");
        if(!oraInizio.isBefore(oraFine)){
            throw new IllegalArgumentException("l'ora di inizio deve precedere l'ora di fine.");
        }
        LocalDateTime inizioRichiesto= LocalDateTime.of(data, oraInizio);
        LocalDateTime fineRichiesta = LocalDateTime.of(data, oraFine);
        for(Prenotazione esistente : listaPrenotazioni){
            if(siSovrappongono(esistente.getInizio(), esistente.getFine(), inizioRichiesto, fineRichiesta)){
                if(stessaAula(esistente.getAula(), aula) || stessoDocente(esistente.getDocenteResponsabile(), docente)){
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
        if(!verificaDisponibilita(prenotazione.getAula(), prenotazione.getDocenteResponsabile(), prenotazione.getInizio().toLocalDate(),prenotazione.getInizio().toLocalTime(), prenotazione.getFine().toLocalTime())){
            return false;
        }
        listaPrenotazioni.add(prenotazione);
        salvaConRollback(()-> listaPrenotazioni.remove(prenotazione));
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
    public List<Prenotazione> aggiungiSerieRicorrente(Prenotazione prenotazioneBase,LocalDate dataFineRicorrenza) {
        validaPrenotazione(prenotazioneBase);
        Objects.requireNonNull(dataFineRicorrenza, "La data finale non può essere null.");
        LocalDate dataInizio = prenotazioneBase.getInizio().toLocalDate();
        if (!dataFineRicorrenza.isAfter(dataInizio)){
            throw new IllegalArgumentException("La data finale deve essere successiva alla data iniziale.");
        }
            String idSerie = "SER-" + UUID.randomUUID();
            List<Prenotazione> occorrenze = new ArrayList<>();
            LocalTime oraInizio = prenotazioneBase.getInizio().toLocalTime();
            LocalTime oraFine = prenotazioneBase.getFine().toLocalTime();
            for(LocalDate giorno=dataInizio; !giorno.isAfter(dataFineRicorrenza); giorno = giorno.plusWeeks(1)){
                if(!verificaDisponibilita(prenotazioneBase.getAula(),prenotazioneBase.getDocenteResponsabile(),giorno,oraInizio, oraFine)){
                    return new ArrayList<>();
                }
                occorrenze.add(new Prenotazione(prenotazioneBase.getAula(),prenotazioneBase.getDocenteResponsabile(), prenotazioneBase.getTipoAttivita(), prenotazioneBase.getDenominazioneAttivita(), LocalDateTime.of(giorno, oraInizio), LocalDateTime.of(giorno, oraFine),true,dataFineRicorrenza, idSerie));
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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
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
    public List<Aula> cercaAuleLibere(
            List<Aula> tutteLeAule,
            LocalDate data,
            LocalTime oraInizio,
            LocalTime oraFine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce tutte le prenotazioni in ordine cronologico.
     * @return elenco ordinato delle prenotazioni
     * @post la lista interna non viene modificata
     */
    public List<Prenotazione> getTutteLePrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le prenotazioni associate a un'aula.
     * @param aula aula da cercare
     * @return prenotazioni dell'aula in ordine cronologico
     * @pre aula != null
     * @post la lista interna non viene modificata
     */
    public List<Prenotazione> getPrenotazioniPerAula(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le prenotazioni assegnate a un docente.
     * @param docente docente da cercare
     * @return prenotazioni del docente in ordine cronologico
     * @pre docente != null
     * @post la lista interna non viene modificata
     */
    public List<Prenotazione> getPrenotazioniPerDocente(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }
    
    
    // metodi privati
    private boolean siSovrappongono(LocalDateTime inizio1,LocalDateTime fine1, LocalDateTime inizio2,LocalDateTime fine2){
        return inizio1.isBefore(fine2) && inizio2.isBefore(fine1);
    }
    
    private boolean stessaAula(Aula a1, Aula a2){
        if (a1 == null || a2 == null || a1.getCodice() == null || a2.getCodice() == null){
            return false;
        }
        return a1.getCodice().equalsIgnoreCase(a2.getCodice());
    }

    private boolean stessoDocente(Docente d1, Docente d2) {
        if (d1 == null || d2 == null || d1.getEmail() == null || d2.getEmail() == null){
            return false;
        }
        return d1.getEmail().equalsIgnoreCase(d2.getEmail());
    }
    
    private void validaPrenotazione(Prenotazione p){
        Objects.requireNonNull(p, "La prenotazione non può essere null.");
        Objects.requireNonNull(p.getAula(), "L'aula non può essere null.");
        Objects.requireNonNull(p.getDocenteResponsabile(), "Il docente non può essere null.");
        Objects.requireNonNull(p.getTipoAttivita(), "Il tipo di attività non può essere null.");
        Objects.requireNonNull(p.getInizio(), "Data e ora di inizio non possono essere null.");
        Objects.requireNonNull(p.getFine(), "Data e ora di fine non possono essere null.");
        if (p.getDenominazioneAttivita() == null || p.getDenominazioneAttivita().trim().isEmpty()){
            throw new IllegalArgumentException("La denominazione dell'attività non può essere vuota.");
        }
        if (!p.getInizio().toLocalDate().equals(p.getFine().toLocalDate())){
            throw new IllegalArgumentException("Inizio e fine devono appartenere alla stessa data.");
        }
        if (!p.getInizio().isBefore(p.getFine())){
            throw new IllegalArgumentException("L'ora di inizio deve precedere quella di fine.");
        }
    }
    /**
     * @brief Salva lo stato corrente e ripristina la lista se il salvataggio fallisce.
     * @param ripristina operazione che annulla la modifica appena effettuata
     */
    private void salvaConRollback(Runnable ripristina){
        try {
            storage.salvaPrenotazioni(new ArrayList<>(listaPrenotazioni));
        } catch (IOException errore){
            ripristina.run();
            throw new IllegalStateException("Impossibile salvare le prenotazioni nell'archivio.", errore);
        }
    }
}

