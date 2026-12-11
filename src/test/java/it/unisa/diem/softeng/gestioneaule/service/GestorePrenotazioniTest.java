/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.service;

import it.unisa.diem.softeng.gestioneaule.model.Aula;
import it.unisa.diem.softeng.gestioneaule.model.Docente;
import it.unisa.diem.softeng.gestioneaule.model.Prenotazione;
import it.unisa.diem.softeng.gestioneaule.model.TipoAttivita;
import it.unisa.diem.softeng.gestioneaule.storage.ArchivioStorage;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari per la classe GestorePrenotazioni.
 *
 * @author chiar
 */
public class GestorePrenotazioniTest {

    /**
     * Stub in memoria di ArchivioStorage per isolare i test dal file system.
     */
    private static class StorageStub implements ArchivioStorage {

        private List<Prenotazione> prenotazioniSalvate = new ArrayList<>();
        private boolean fallisciSalvataggio = false;
        private boolean fallisciCaricamento = false;

        @Override
        public void salvaAule(List<Aula> aule) throws IOException {
        }

        @Override
        public List<Aula> caricaAule() throws IOException {
            return new ArrayList<>();
        }

        @Override
        public void salvaDocenti(List<Docente> docenti) throws IOException {
        }

        @Override
        public List<Docente> caricaDocenti() throws IOException {
            return new ArrayList<>();
        }

        @Override
        public void salvaPrenotazioni(List<Prenotazione> prenotazioni) throws IOException {
            if (fallisciSalvataggio) {
                throw new IOException("Errore simulato in scrittura");
            }
            this.prenotazioniSalvate = new ArrayList<>(prenotazioni);
        }

        @Override
        public List<Prenotazione> caricaPrenotazioni() throws IOException {
            if (fallisciCaricamento) {
                throw new IOException("Errore simulato in lettura");
            }
            return new ArrayList<>(prenotazioniSalvate);
        }
    }

    private StorageStub storage;
    private GestorePrenotazioni gestore;
    private Aula aula1;
    private Aula aula2;
    private Docente docente1;
    private Docente docente2;
    private LocalDate dataBase;

    @BeforeEach
    public void setUp() {
        storage = new StorageStub();
        gestore = new GestorePrenotazioni(storage);
        aula1 = new Aula("A1", "Aula 1", "Edificio F", 1, 60);
        aula2 = new Aula("A2", "Aula 2", "Edificio F", 2, 40);
        docente1 = new Docente("rossi@unisa.it", "Mario", "Rossi");
        docente2 = new Docente("bianchi@unisa.it", "Laura", "Bianchi");
        dataBase = LocalDate.of(2026, 12, 10);
    }

    private Prenotazione creaSingola(Aula aula, Docente docente, LocalDate data, int oraInizio, int oraFine, String titolo) {
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, titolo, LocalDateTime.of(data, LocalTime.of(oraInizio, 0)), LocalDateTime.of(data, LocalTime.of(oraFine, 0)), false, null, null);
    }

    /**
     * @brief Verifica che il costruttore rifiuti uno storage null.
     */
    @Test
    public void testCostruttoreStorageNullLanciaEccezione() {
        assertThrows(NullPointerException.class, () -> new GestorePrenotazioni(null));
    }

    /**
     * @brief Verifica che il costruttore carichi all'avvio le prenotazioni presenti nello storage.
     */
    @Test
    public void testCostruttoreCaricaPrenotazioniDaStorage() {
        Prenotazione p = creaSingola(aula1, docente1, dataBase, 9, 11, "Analisi");
        storage.prenotazioniSalvate.add(p);
        GestorePrenotazioni nuovoGestore = new GestorePrenotazioni(storage);
        assertEquals(1, nuovoGestore.getTutteLePrenotazioni().size());
        assertEquals("Analisi", nuovoGestore.getTutteLePrenotazioni().get(0).getDenominazioneAttivita());
    }

    /**
     * @brief Verifica che un errore di lettura in fase di avvio generi IllegalStateException.
     */
    @Test
    public void testCostruttoreErroreCaricamentoLanciaEccezione() {
        storage.fallisciCaricamento = true;
        assertThrows(IllegalStateException.class, () -> new GestorePrenotazioni(storage));
    }

    /**
     * @brief Verifica che fasce orarie adiacenti non generino conflitti di disponibilità.
     */
    @Test
    public void testVerificaDisponibilitaLiberaEAdiacente() {
        gestore.aggiungiPrenotazioneSingola(creaSingola(aula1, docente1, dataBase, 9, 11, "Lezione 1"));

        // Fasce adiacenti subito dopo (11:00-13:00) e subito prima (07:00-09:00): nessun conflitto
        assertTrue(gestore.verificaDisponibilita(aula1, docente1, dataBase, LocalTime.of(11, 0), LocalTime.of(13, 0)));
        assertTrue(gestore.verificaDisponibilita(aula1, docente1, dataBase, LocalTime.of(7, 0), LocalTime.of(9, 0)));
    }

    /**
     * @brief Verifica il rilevamento dei conflitti orari sulla stessa aula o sullo stesso docente.
     */
    @Test
    public void testVerificaDisponibilitaConflittoAulaODocente() {
        gestore.aggiungiPrenotazioneSingola(creaSingola(aula1, docente1, dataBase, 9, 11, "Lezione 1"));

        // Stessa aula, docente diverso -> conflitto
        assertFalse(gestore.verificaDisponibilita(aula1, docente2, dataBase, LocalTime.of(10, 0), LocalTime.of(12, 0)));
        // Aula diversa, stesso docente -> conflitto
        assertFalse(gestore.verificaDisponibilita(aula2, docente1, dataBase, LocalTime.of(10, 0), LocalTime.of(12, 0)));
        // Aula diversa e docente diverso -> disponibile
        assertTrue(gestore.verificaDisponibilita(aula2, docente2, dataBase, LocalTime.of(10, 0), LocalTime.of(12, 0)));
    }

    /**
     * @brief Verifica che parametri null o orari non validi lancino le eccezioni attese.
     */
    @Test
    public void testVerificaDisponibilitaParametriNonValidi() {
        assertThrows(IllegalArgumentException.class, () -> gestore.verificaDisponibilita(aula1, docente1, dataBase, LocalTime.of(11, 0), LocalTime.of(11, 0)));
        assertThrows(IllegalArgumentException.class, () -> gestore.verificaDisponibilita(aula1, docente1, dataBase, LocalTime.of(12, 0), LocalTime.of(10, 0)));
        assertThrows(NullPointerException.class, () -> gestore.verificaDisponibilita(null, docente1, dataBase, LocalTime.of(9, 0), LocalTime.of(11, 0)));
    }

    /**
     * @brief Verifica l'inserimento di una prenotazione singola valida e il rifiuto di una sovrapposta.
     */
    @Test
    public void testAggiungiPrenotazioneSingolaSuccessoEConflitto() {
        Prenotazione p1 = creaSingola(aula1, docente1, dataBase, 9, 11, "SoftEng");
        Prenotazione pConflitto = creaSingola(aula1, docente2, dataBase, 10, 12, "Reti");
        assertTrue(gestore.aggiungiPrenotazioneSingola(p1));
        assertFalse(gestore.aggiungiPrenotazioneSingola(pConflitto));
        assertEquals(1, gestore.getTutteLePrenotazioni().size());
        assertEquals(1, storage.prenotazioniSalvate.size());
    }

    /**
     * @brief Verifica il rollback in memoria se il salvataggio su storage fallisce con IOException.
     */
    @Test
    public void testAggiungiPrenotazioneSingolaRollbackSuErroreIO() {
        storage.fallisciSalvataggio = true;
        Prenotazione p = creaSingola(aula1, docente1, dataBase, 9, 11, "SoftEng");
        assertThrows(IllegalStateException.class, () -> gestore.aggiungiPrenotazioneSingola(p));
        assertTrue(gestore.getTutteLePrenotazioni().isEmpty());
    }

    /**
     * @brief Verifica la creazione corretta di una serie ricorrente settimanale.
     */
    @Test
    public void testAggiungiSerieRicorrenteSuccesso() {
        Prenotazione base = creaSingola(aula1, docente1, dataBase, 9, 11, "Corso SoftEng");
        LocalDate fineRicorrenza = dataBase.plusWeeks(2); // 3 occorrenze: settimana 0, 1, 2
        List<Prenotazione> create = gestore.aggiungiSerieRicorrente(base, fineRicorrenza);
        assertEquals(3, create.size());
        assertEquals(3, gestore.getTutteLePrenotazioni().size());
        String idSerie = create.get(0).getIdSerie();
        assertNotNull(idSerie);
        for (Prenotazione p : create) {
            assertTrue(p.isRicorrenzaSettimanale());
            assertEquals(idSerie, p.getIdSerie());
            assertEquals(fineRicorrenza, p.getTermineRicorrenza());
        }
    }

    /**
     * @brief Verifica l'atomicità: se anche una sola settimana è occupata, non salva nessuna occorrenza.
     */
    @Test
    public void testAggiungiSerieRicorrenteAtomicitaSuConflitto() {
        // Occupo la seconda settimana
        gestore.aggiungiPrenotazioneSingola(creaSingola(aula1, docente2, dataBase.plusWeeks(1), 9, 11, "Esame bloccante"));
        Prenotazione base = creaSingola(aula1, docente1, dataBase, 9, 11, "Corso SoftEng");
        List<Prenotazione> create = gestore.aggiungiSerieRicorrente(base, dataBase.plusWeeks(2));
        assertTrue(create.isEmpty());
        assertEquals(1, gestore.getTutteLePrenotazioni().size());
    }

    /**
     * @brief Verifica che una data finale uguale o precedente a quella iniziale lanci IllegalArgumentException.
     */
    @Test
    public void testAggiungiSerieRicorrenteDataFinaleNonValida() {
        Prenotazione base = creaSingola(aula1, docente1, dataBase, 9, 11, "Corso SoftEng");

        // Valore limite: data finale uguale alla data iniziale
        assertThrows(IllegalArgumentException.class,() -> gestore.aggiungiSerieRicorrente(base, dataBase));
        // Data finale precedente alla data iniziale
        assertThrows(IllegalArgumentException.class, () -> gestore.aggiungiSerieRicorrente(base, dataBase.minusDays(1)));
    }

    /**
     * @brief Verifica la rimozione di una prenotazione singola anche passando una copia con gli stessi dati.
     */
    @Test
    public void testRimuoviPrenotazioneSingola() {
        Prenotazione p = creaSingola(aula1, docente1, dataBase, 9, 11, "SoftEng");
        gestore.aggiungiPrenotazioneSingola(p);

        Prenotazione copia = creaSingola(aula1, docente1, dataBase, 9, 11, "SoftEng");
        assertTrue(gestore.rimuoviPrenotazioneSingola(copia));
        assertTrue(gestore.getTutteLePrenotazioni().isEmpty());
        assertFalse(gestore.rimuoviPrenotazioneSingola(copia));
    }

    /**
     * @brief Verifica la rimozione delle occorrenze future e l'aggiornamento del termine residuo della serie.
     */
    @Test
    public void testRimuoviSerieRicorrenteEAggiornamentoTermine() {
        Prenotazione base = creaSingola(aula1, docente1, dataBase, 9, 11, "Corso SoftEng");
        List<Prenotazione> serie = gestore.aggiungiSerieRicorrente(base, dataBase.plusWeeks(3)); // 4 settimane
        String idSerie = serie.get(0).getIdSerie();

        // Rimuovo dalla terza settimana in poi (rimuove settimana 2 e 3)
        int rimosse = gestore.rimuoviSerieRicorrente(idSerie, dataBase.plusWeeks(2));

        assertEquals(2, rimosse);
        List<Prenotazione> rimaste = gestore.getTutteLePrenotazioni();
        assertEquals(2, rimaste.size());
        LocalDate nuovaDataFineAttesa = dataBase.plusWeeks(1);
        for (Prenotazione p : rimaste) {
            assertEquals(nuovaDataFineAttesa, p.getTermineRicorrenza());
        }
    }

    /**
     * @brief Verifica che la ricerca restituisca solo le aule libere nella fascia oraria indicata.
     */
    @Test
    public void testCercaAuleLibere() {
        gestore.aggiungiPrenotazioneSingola(creaSingola(aula1, docente1, dataBase, 9, 11, "Lezione"));

        List<Aula> libere = gestore.cercaAuleLibere( Arrays.asList(aula1, aula2), dataBase, LocalTime.of(10, 0), LocalTime.of(12, 0));

        assertEquals(1, libere.size());
        assertEquals("A2", libere.get(0).getCodice());
    }

    /**
     * @brief Verifica l'ordinamento cronologico e l'immutabilità dello stato interno sulla lista restituita.
     */
    @Test
    public void testGetTutteLePrenotazioniOrdineCronologico() {
        Prenotazione pomeriggio = creaSingola(aula1, docente1, dataBase, 15, 17, "Pomeriggio");
        Prenotazione mattina = creaSingola(aula2, docente2, dataBase, 9, 11, "Mattina");

        gestore.aggiungiPrenotazioneSingola(pomeriggio);
        gestore.aggiungiPrenotazioneSingola(mattina);

        List<Prenotazione> elenco = gestore.getTutteLePrenotazioni();
        assertEquals(2, elenco.size());
        assertEquals("Mattina", elenco.get(0).getDenominazioneAttivita());
        assertEquals("Pomeriggio", elenco.get(1).getDenominazioneAttivita());

        // La modifica della lista restituita non deve alterare lo stato interno
        elenco.clear();
        assertEquals(2, gestore.getTutteLePrenotazioni().size());
    }

    /**
     * @brief Verifica il filtraggio delle prenotazioni per aula e per docente.
     */
    @Test
    public void testGetPrenotazioniPerAulaEDocente() {
        gestore.aggiungiPrenotazioneSingola(creaSingola(aula1, docente1, dataBase, 9, 11, "P1"));
        gestore.aggiungiPrenotazioneSingola(creaSingola(aula2, docente2, dataBase, 9, 11, "P2"));

        List<Prenotazione> perAula1 = gestore.getPrenotazioniPerAula(aula1);
        assertEquals(1, perAula1.size());
        assertEquals("P1", perAula1.get(0).getDenominazioneAttivita());

        List<Prenotazione> perDocente2 = gestore.getPrenotazioniPerDocente(docente2);
        assertEquals(1, perDocente2.size());
        assertEquals("P2", perDocente2.get(0).getDenominazioneAttivita());
    }
    
    /**
     * @brief Verifica che l'aggiornamento del riferimento docente modifichi le prenotazioni e le salvi.
     */
    @Test
    public void testAggiornaRiferimentoDocenteSuccesso() {
        gestore.aggiungiPrenotazioneSingola(creaSingola(aula1, docente1, dataBase, 9, 11, "P1"));
        gestore.aggiungiPrenotazioneSingola(creaSingola(aula2, docente2, dataBase, 9, 11, "P2"));

        Docente aggiornato = new Docente("mario.rossi@unisa.it", "Mario Alberto", "Rossi");
        gestore.aggiornaRiferimentoDocente("rossi@unisa.it", aggiornato);

        assertTrue(gestore.getPrenotazioniPerDocente(docente1).isEmpty());
        List<Prenotazione> trovate = gestore.getPrenotazioniPerDocente(aggiornato);
        assertEquals(1, trovate.size());
        assertEquals("Mario Alberto", trovate.get(0).getDocenteResponsabile().getNome());
        assertEquals("mario.rossi@unisa.it", storage.prenotazioniSalvate.get(0).getDocenteResponsabile().getEmail());
    }

    /**
     * @brief Verifica il rollback dell'aggiornamento riferimento docente se il salvataggio fallisce.
     */
    @Test
    public void testAggiornaRiferimentoDocenteRollbackSuErroreIO() {
        gestore.aggiungiPrenotazioneSingola(creaSingola(aula1, docente1, dataBase, 9, 11, "P1"));
        storage.fallisciSalvataggio = true;

        Docente aggiornato = new Docente("mario.rossi@unisa.it", "Mario Alberto", "Rossi");
        assertThrows(IllegalStateException.class,
                () -> gestore.aggiornaRiferimentoDocente("rossi@unisa.it", aggiornato));
        assertEquals("rossi@unisa.it", gestore.getTutteLePrenotazioni().get(0).getDocenteResponsabile().getEmail());
    }

    /**
     * @brief Verifica che l'aggiornamento del riferimento aula sincronizzi i dati dell'aula nelle prenotazioni.
     */
    @Test
    public void testAggiornaRiferimentoAulaSuccesso() {
        gestore.aggiungiPrenotazioneSingola(creaSingola(aula1, docente1, dataBase, 9, 11, "P1"));

        Aula aulaAggiornata = new Aula("A1", "Aula 1 Ristrutturata", "Edificio F", 1, 90);
        gestore.aggiornaRiferimentoAula(aulaAggiornata);

        Prenotazione aggiornata = gestore.getTutteLePrenotazioni().get(0);
        assertEquals("Aula 1 Ristrutturata", aggiornata.getAula().getNome());
        assertEquals(90, aggiornata.getAula().getCapienza());
    }
}