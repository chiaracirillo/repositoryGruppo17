package it.unisa.diem.softeng.gestioneaule.service;
/**
 *
 * @author chiar
 */
import it.unisa.diem.softeng.gestioneaule.model.Aula;
import it.unisa.diem.softeng.gestioneaule.model.Docente;
import it.unisa.diem.softeng.gestioneaule.model.Prenotazione;
import it.unisa.diem.softeng.gestioneaule.storage.ArchivioStorage;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Gestisce le prenotazioni delle aule e i controlli collegati.
 *
 * @invariant listaPrenotazioni != null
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
        this.storage = storage;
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
    public boolean verificaDisponibilita(
            Aula aula,
            Docente docente,
            LocalDate data,
            LocalTime oraInizio,
            LocalTime oraFine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiunge una prenotazione singola, dopo averne controllato la disponibilità.
     * @param prenotazione prenotazione da inserire
     * @return true se l'inserimento riesce
     * @pre prenotazione != null
     * @post se l'inserimento riesce, la prenotazione viene salvata
     */
    public boolean aggiungiPrenotazioneSingola(Prenotazione prenotazione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Crea le prenotazioni settimanali a partire da quella indicata.
     * @param prenotazioneBase dati della prima prenotazione
     * @param dataFineRicorrenza ultimo giorno della serie
     * @return prenotazioni create
     * @pre prenotazioneBase e dataFineRicorrenza non sono null
     * @post la serie viene aggiunta solo se tutte le occorrenze sono disponibili
     */
    public List<Prenotazione> aggiungiSerieRicorrente(
            Prenotazione prenotazioneBase,
            LocalDate dataFineRicorrenza) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove una prenotazione dall'archivio.
     * @param idPrenotazione identificativo della prenotazione
     * @return true se la prenotazione è stata trovata e rimossa
     * @pre idPrenotazione non è null e non è vuoto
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
}
