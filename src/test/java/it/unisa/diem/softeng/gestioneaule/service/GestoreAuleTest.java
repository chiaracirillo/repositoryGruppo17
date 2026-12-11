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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @brief Unit test per la classe GestoreAule con JUnit 5
 *
 * @author giusi
 */
public class GestoreAuleTest {

    private List<Aula> archivioSimulato;
    private List<Prenotazione> prenotazioniSimulate;
    private boolean simulaErroreSalvataggio;
    private boolean simulaErroreCaricamento;
    private ArchivioStorage storageInMemoria;
    private GestoreAule gestore;
    private Aula aula1;
    private Aula aula2;

    /**
     * @brief Inizializza storage simulato, gestore e aule di prova prima di ogni test.
     */
    @BeforeEach
    public void setUp() {
        archivioSimulato = new ArrayList<>();
        prenotazioniSimulate = new ArrayList<>();
        simulaErroreSalvataggio = false;
        simulaErroreCaricamento = false;

        storageInMemoria = new ArchivioStorage() {
            @Override
            public void salvaAule(List<Aula> aule) throws IOException {
                if (simulaErroreSalvataggio) {
                    throw new IOException("Errore simulato di scrittura aule");
                }
                archivioSimulato = new ArrayList<>(aule);
            }

            @Override
            public List<Aula> caricaAule() throws IOException {
                if (simulaErroreCaricamento) {
                    throw new IOException("Errore simulato di lettura aule");
                }
                return new ArrayList<>(archivioSimulato);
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
                prenotazioniSimulate = new ArrayList<>(prenotazioni);
            }

            @Override
            public List<Prenotazione> caricaPrenotazioni() throws IOException {
                return new ArrayList<>(prenotazioniSimulate);
            }
        };

        gestore = new GestoreAule(storageInMemoria);
        aula1 = new Aula("A1", "Aula P1", "Edificio F2", 1, 120);
        aula2 = new Aula("A2", "Aula P2", "Edificio F3", 2, 80);
    }

    /**
     * @brief Verifica che il costruttore rifiuti uno storage null.
     */
    @Test
    public void testCostruttoreStorageNullLanciaEccezione() {
        Assertions.assertThrows(NullPointerException.class, () -> new GestoreAule(null));
    }

    /**
     * @brief Verifica che un errore di lettura all'avvio lanci IllegalStateException.
     */
    @Test
    public void testCostruttoreErroreCaricamentoLanciaEccezione() {
        simulaErroreCaricamento = true;
        Assertions.assertThrows(IllegalStateException.class, () -> new GestoreAule(storageInMemoria));
    }

    /**
     * @brief Verifica che il costruttore carichi eventuali aule già presenti nell'archivio.
     */
    @Test
    public void testCaricamentoInizialeDaStorage() {
        archivioSimulato.add(aula1);
        GestoreAule gestoreCaricato = new GestoreAule(storageInMemoria);

        Assertions.assertEquals(1, gestoreCaricato.getElencoAule().size());
        Assertions.assertEquals("A1", gestoreCaricato.getElencoAule().get(0).getCodice());
    }

    /**
     * @brief Verifica che inserisciAula aggiunga un'aula valida e rifiuti duplicati o dati nulli.
     */
    @Test
    public void testInserisciAula() {
        Assertions.assertTrue(gestore.inserisciAula(aula1));
        Assertions.assertEquals(1, gestore.getElencoAule().size());
        Assertions.assertEquals(1, archivioSimulato.size());
        Aula duplicata = new Aula("a1", "Altra", "Edificio F2", 1, 50);
        Assertions.assertFalse(gestore.inserisciAula(duplicata));
        Assertions.assertFalse(gestore.inserisciAula(null));
    }

    /**
     * @brief Verifica che modificaAula aggiorni un'aula esistente mantenendo lo stesso codice.
     */
    @Test
    public void testModificaAula() {
        gestore.inserisciAula(aula1);
        gestore.inserisciAula(aula2);

        Aula modificata = new Aula("A1", "Aula P1 Ristrutturata", "Edificio F2", 1, 150);
        Assertions.assertTrue(gestore.modificaAula("A1", modificata));
        Assertions.assertEquals("Aula P1 Ristrutturata", gestore.getElencoAule().get(0).getNome());
        Assertions.assertEquals(150, gestore.getElencoAule().get(0).getCapienza());
        Assertions.assertFalse(gestore.modificaAula("INESISTENTE", modificata));
        Aula cambioCodice = new Aula("A3", "Nuovo Codice", "Edificio F2", 1, 60);
        Assertions.assertFalse(gestore.modificaAula("A1", cambioCodice));
    }

    /**
     * @brief Verifica che eliminaAula rimuova un'aula esistente e restituisca false se assente.
     */
    @Test
    public void testEliminaAula() {
        gestore.inserisciAula(aula1);
        Assertions.assertTrue(gestore.eliminaAula("A1"));
        Assertions.assertTrue(gestore.getElencoAule().isEmpty());
        Assertions.assertFalse(gestore.eliminaAula("A1"));
    }

    /**
     * @brief Verifica il divieto di eliminare un'aula che ha prenotazioni associate.
     */
    @Test
    public void testEliminaAulaBloccataSePresentiPrenotazioni() {
        GestorePrenotazioni gestorePrenotazioni = new GestorePrenotazioni(storageInMemoria);
        GestoreAule gestoreIntegrato = new GestoreAule(storageInMemoria, gestorePrenotazioni);
        gestoreIntegrato.inserisciAula(aula1);

        Docente docente = new Docente("m.rossi@unisa.it", "Marco", "Rossi");
        Prenotazione prenotazione = new Prenotazione(
                aula1,
                docente,
                TipoAttivita.LEZIONE,
                "Analisi",
                LocalDateTime.of(2027, 1, 18, 9, 0),
                LocalDateTime.of(2027, 1, 18, 11, 0),
                false,
                null,
                null);
        gestorePrenotazioni.aggiungiPrenotazioneSingola(prenotazione);

        Assertions.assertFalse(gestoreIntegrato.eliminaAula("A1"));
        Assertions.assertEquals(1, gestoreIntegrato.getElencoAule().size());
    }

    /**
     * @brief Verifica che la modifica di un'aula aggiorni il riferimento nelle prenotazioni associate.
     */
    @Test
    public void testModificaAulaAggiornaRiferimentoInPrenotazioni() {
        GestorePrenotazioni gestorePrenotazioni = new GestorePrenotazioni(storageInMemoria);
        GestoreAule gestoreIntegrato = new GestoreAule(storageInMemoria, gestorePrenotazioni);
        gestoreIntegrato.inserisciAula(aula1);

        Docente docente = new Docente("m.rossi@unisa.it", "Marco", "Rossi");
        Prenotazione prenotazione = new Prenotazione(
                aula1,
                docente,
                TipoAttivita.LEZIONE,
                "Analisi",
                LocalDateTime.of(2027, 1, 18, 9, 0),
                LocalDateTime.of(2027, 1, 18, 11, 0),
                false,
                null,
                null);
        gestorePrenotazioni.aggiungiPrenotazioneSingola(prenotazione);

        Aula aggiornata = new Aula("A1", "Aula P1 Nuova", "Edificio F2", 1, 180);
        Assertions.assertTrue(gestoreIntegrato.modificaAula("A1", aggiornata));

        List<Prenotazione> prenotazioni = gestorePrenotazioni.getPrenotazioniPerAula(aggiornata);
        Assertions.assertEquals(1, prenotazioni.size());
        Assertions.assertEquals("Aula P1 Nuova", prenotazioni.get(0).getAula().getNome());
        Assertions.assertEquals(180, prenotazioni.get(0).getAula().getCapienza());
    }

    /**
     * @brief Verifica che un errore di salvataggio su storage restituisca false e faccia rollback.
     */
    @Test
    public void testErroreSalvataggioSuStorage() {
        simulaErroreSalvataggio = true;
        Assertions.assertFalse(gestore.inserisciAula(aula1));
        Assertions.assertTrue(gestore.getElencoAule().isEmpty());
    }

    /**
     * @brief Verifica il rollback in caso di errore di salvataggio durante modifica ed eliminazione.
     */
    @Test
    public void testRollbackModificaEdEliminaSuErroreStorage() {
        gestore.inserisciAula(aula1);
        simulaErroreSalvataggio = true;

        Aula modificata = new Aula("A1", "Nome Fallito", "Edificio F2", 1, 90);
        Assertions.assertFalse(gestore.modificaAula("A1", modificata));
        Assertions.assertEquals("Aula P1", gestore.getElencoAule().get(0).getNome());

        Assertions.assertFalse(gestore.eliminaAula("A1"));
        Assertions.assertEquals(1, gestore.getElencoAule().size());
    }

    /**
     * @brief Verifica che getElencoAule restituisca una copia senza esporre la lista interna.
     */
    @Test
    public void testGetElencoAule() {
        gestore.inserisciAula(aula1);
        List<Aula> elenco = gestore.getElencoAule();
        elenco.clear();
        Assertions.assertEquals(1, gestore.getElencoAule().size());
    }
}