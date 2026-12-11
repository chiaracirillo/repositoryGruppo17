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
 * @brief Unit test per la classe GestoreDocenti con JUnit 5
 *
 * @author giusi
 */
public class GestoreDocentiTest {

    private List<Docente> archivioSimulato;
    private List<Prenotazione> prenotazioniSimulate;
    private boolean simulaErroreSalvataggio;
    private boolean simulaErroreCaricamento;
    private boolean simulaErroreSalvataggioPrenotazioni;
    private ArchivioStorage storageInMemoria;
    private GestoreDocenti gestore;
    private Docente lauraBianchi;
    private Docente giovanniEsposito;
    private Docente marcoRossi;

    /**
     * @brief Inizializza storage simulato, gestore e docenti di prova prima di ogni test.
     */
    @BeforeEach
    public void setUp() {
        archivioSimulato = new ArrayList<>();
        prenotazioniSimulate = new ArrayList<>();
        simulaErroreSalvataggio = false;
        simulaErroreCaricamento = false;
        simulaErroreSalvataggioPrenotazioni = false;

        storageInMemoria = new ArchivioStorage() {
            @Override
            public void salvaAule(List<Aula> aule) throws IOException {
            }

            @Override
            public List<Aula> caricaAule() throws IOException {
                return new ArrayList<>();
            }

            @Override
            public void salvaDocenti(List<Docente> docenti) throws IOException {
                if (simulaErroreSalvataggio) {
                    throw new IOException("Errore simulato di scrittura docenti");
                }
                archivioSimulato = new ArrayList<>(docenti);
            }

            @Override
            public List<Docente> caricaDocenti() throws IOException {
                if (simulaErroreCaricamento) {
                    throw new IOException("Errore simulato di lettura docenti");
                }
                return new ArrayList<>(archivioSimulato);
            }

            @Override
            public void salvaPrenotazioni(List<Prenotazione> prenotazioni) throws IOException {
                if (simulaErroreSalvataggioPrenotazioni) {
                    throw new IOException("Errore simulato di scrittura prenotazioni");
                }
                prenotazioniSimulate = new ArrayList<>(prenotazioni);
            }

            @Override
            public List<Prenotazione> caricaPrenotazioni() throws IOException {
                return new ArrayList<>(prenotazioniSimulate);
            }
        };

        gestore = new GestoreDocenti(storageInMemoria);
        lauraBianchi = new Docente("l.bianchi@unisa.it", "Laura", "Bianchi");
        giovanniEsposito = new Docente("g.esposito@unisa.it", "Giovanni", "Esposito");
        marcoRossi = new Docente("m.rossi@unisa.it", "Marco", "Rossi");
    }

    /**
     * @brief Verifica che il costruttore rifiuti uno storage null.
     */
    @Test
    public void testCostruttoreStorageNullLanciaEccezione() {
        Assertions.assertThrows(NullPointerException.class, () -> new GestoreDocenti(null));
    }

    /**
     * @brief Verifica che un errore di lettura all'avvio lanci IllegalStateException.
     */
    @Test
    public void testCostruttoreErroreCaricamentoLanciaEccezione() {
        simulaErroreCaricamento = true;
        Assertions.assertThrows(IllegalStateException.class, () -> new GestoreDocenti(storageInMemoria));
    }

    /**
     * @brief Verifica che il costruttore carichi eventuali docenti già presenti nell'archivio.
     */
    @Test
    public void testCaricamentoInizialeDaStorage() {
        archivioSimulato.add(lauraBianchi);
        GestoreDocenti gestoreCaricato = new GestoreDocenti(storageInMemoria);

        Assertions.assertEquals(1, gestoreCaricato.getElencoDocenti().size());
        Assertions.assertEquals("l.bianchi@unisa.it", gestoreCaricato.getElencoDocenti().get(0).getEmail());
    }

    /**
     * @brief Verifica che inserisciDocente aggiunga un docente valido e rifiuti duplicati o dati invalidi.
     */
    @Test
    public void testInserisciDocente() {
        Assertions.assertTrue(gestore.inserisciDocente(lauraBianchi));
        Assertions.assertEquals(1, gestore.getElencoDocenti().size());
        Assertions.assertEquals(1, archivioSimulato.size());

        Docente duplicato = new Docente("L.BIANCHI@unisa.it", "Laura", "Bianchi");
        Assertions.assertFalse(gestore.inserisciDocente(duplicato));
        Assertions.assertFalse(gestore.inserisciDocente(null));
        Assertions.assertFalse(gestore.inserisciDocente(new Docente("", "Marco", "Rossi")));
    }

    /**
     * @brief Verifica il rifiuto di email con formato non valido in inserimento e modifica.
     */
    @Test
    public void testFormatoEmailNonValidoRifiutato() {
        Assertions.assertFalse(gestore.inserisciDocente(new Docente("email_senza_chiocciola", "Marco", "Rossi")));
        Assertions.assertFalse(gestore.inserisciDocente(new Docente("m.rossi@unisa", "Marco", "Rossi")));
        Assertions.assertFalse(gestore.inserisciDocente(new Docente("m. rossi@unisa.it", "Marco", "Rossi")));
        Assertions.assertTrue(gestore.getElencoDocenti().isEmpty());

        gestore.inserisciDocente(marcoRossi);
        Assertions.assertFalse(gestore.modificaDocente("m.rossi@unisa.it", new Docente("nonvalida@", "Marco", "Rossi")));
        Assertions.assertEquals("m.rossi@unisa.it", gestore.getElencoDocenti().get(0).getEmail());
    }

    /**
     * @brief Verifica che modificaDocente aggiorni i dati di un docente esistente.
     */
    @Test
    public void testModificaDocente() {
        gestore.inserisciDocente(lauraBianchi);
        gestore.inserisciDocente(marcoRossi);

        Docente aggiornato = new Docente("l.bianchi@unisa.it", "Laura Maria", "Bianchi");
        Assertions.assertTrue(gestore.modificaDocente("l.bianchi@unisa.it", aggiornato));
        Assertions.assertEquals("Laura Maria", gestore.getElencoDocenti().get(0).getNome());
        Assertions.assertFalse(gestore.modificaDocente("inesistente@unisa.it", aggiornato));
        Docente conflittoEmail = new Docente("m.rossi@unisa.it", "Laura Maria", "Bianchi");
        Assertions.assertFalse(gestore.modificaDocente("l.bianchi@unisa.it", conflittoEmail));
    }

    /**
     * @brief Verifica che modificaDocente aggiorni email e anagrafica anche nelle prenotazioni associate.
     */
    @Test
    public void testModificaDocenteAggiornaRiferimentiNellePrenotazioni() {
        GestorePrenotazioni gestorePrenotazioni = new GestorePrenotazioni(storageInMemoria);
        GestoreDocenti gestoreIntegrato = new GestoreDocenti(storageInMemoria, gestorePrenotazioni);
        gestoreIntegrato.inserisciDocente(marcoRossi);

        Aula aula = new Aula("A1", "Aula Magna", "Edificio F", 1, 100);
        Prenotazione prenotazione = new Prenotazione(
                aula,
                marcoRossi,
                TipoAttivita.LEZIONE,
                "Ingegneria del Software",
                LocalDateTime.of(2027, 1, 18, 9, 0),
                LocalDateTime.of(2027, 1, 18, 11, 0),
                false,
                null,
                null);
        gestorePrenotazioni.aggiungiPrenotazioneSingola(prenotazione);

        Docente aggiornato = new Docente("marco.rossi@unisa.it", "Marco Antonio", "Rossi");
        Assertions.assertTrue(gestoreIntegrato.modificaDocente("m.rossi@unisa.it", aggiornato));

        Assertions.assertTrue(gestorePrenotazioni.getPrenotazioniPerDocente(marcoRossi).isEmpty());
        List<Prenotazione> perNuovoDocente = gestorePrenotazioni.getPrenotazioniPerDocente(aggiornato);
        Assertions.assertEquals(1, perNuovoDocente.size());
        Assertions.assertEquals("marco.rossi@unisa.it", perNuovoDocente.get(0).getDocenteResponsabile().getEmail());
        Assertions.assertEquals("Marco Antonio", perNuovoDocente.get(0).getDocenteResponsabile().getNome());
        Assertions.assertEquals("marco.rossi@unisa.it", prenotazioniSimulate.get(0).getDocenteResponsabile().getEmail());
    }

    /**
     * @brief Verifica il rollback di docenti e prenotazioni se il salvataggio delle prenotazioni fallisce dopo una modifica.
     */
    @Test
    public void testRollbackModificaDocenteSeSalvataggioPrenotazioniFallisce() {
        GestorePrenotazioni gestorePrenotazioni = new GestorePrenotazioni(storageInMemoria);
        GestoreDocenti gestoreIntegrato = new GestoreDocenti(storageInMemoria, gestorePrenotazioni);
        gestoreIntegrato.inserisciDocente(marcoRossi);

        Aula aula = new Aula("A1", "Aula Magna", "Edificio F", 1, 100);
        Prenotazione prenotazione = new Prenotazione(
                aula,
                marcoRossi,
                TipoAttivita.LEZIONE,
                "Ingegneria del Software",
                LocalDateTime.of(2027, 1, 18, 9, 0),
                LocalDateTime.of(2027, 1, 18, 11, 0),
                false,
                null,
                null);
        gestorePrenotazioni.aggiungiPrenotazioneSingola(prenotazione);

        simulaErroreSalvataggioPrenotazioni = true;
        Docente aggiornato = new Docente("marco.rossi@unisa.it", "Marco Antonio", "Rossi");

        Assertions.assertFalse(gestoreIntegrato.modificaDocente("m.rossi@unisa.it", aggiornato));
        Assertions.assertEquals("m.rossi@unisa.it", gestoreIntegrato.getElencoDocenti().get(0).getEmail());
        Assertions.assertEquals("m.rossi@unisa.it", archivioSimulato.get(0).getEmail());
        Assertions.assertEquals("m.rossi@unisa.it", gestorePrenotazioni.getTutteLePrenotazioni().get(0).getDocenteResponsabile().getEmail());
    }

    /**
     * @brief Verifica che eliminaDocente rimuova un docente esistente e restituisca false se assente.
     */
    @Test
    public void testEliminaDocente() {
        gestore.inserisciDocente(giovanniEsposito);
        Assertions.assertTrue(gestore.eliminaDocente("g.esposito@unisa.it"));
        Assertions.assertTrue(gestore.getElencoDocenti().isEmpty());
        Assertions.assertFalse(gestore.eliminaDocente("g.esposito@unisa.it"));
    }

    /**
     * @brief Verifica il divieto di eliminare un docente che ha prenotazioni associate.
     */
    @Test
    public void testEliminaDocenteBloccataSePresentiPrenotazioni() {
        GestorePrenotazioni gestorePrenotazioni = new GestorePrenotazioni(storageInMemoria);
        GestoreDocenti gestoreIntegrato = new GestoreDocenti(storageInMemoria, gestorePrenotazioni);
        gestoreIntegrato.inserisciDocente(marcoRossi);

        Aula aula = new Aula("A1", "Aula Magna", "Edificio F", 1, 100);
        Prenotazione prenotazione = new Prenotazione(
                aula,
                marcoRossi,
                TipoAttivita.ESAME,
                "Appello",
                LocalDateTime.of(2027, 1, 18, 9, 0),
                LocalDateTime.of(2027, 1, 18, 11, 0),
                false,
                null,
                null);
        gestorePrenotazioni.aggiungiPrenotazioneSingola(prenotazione);

        Assertions.assertFalse(gestoreIntegrato.eliminaDocente("m.rossi@unisa.it"));
        Assertions.assertEquals(1, gestoreIntegrato.getElencoDocenti().size());
    }

    /**
     * @brief Verifica che getElencoDocenti restituisca i docenti ordinati per cognome e poi per nome.
     */
    @Test
    public void testGetElencoDocentiOrdinato() {
        Docente annaRossi = new Docente("a.rossi@unisa.it", "Anna", "Rossi");

        gestore.inserisciDocente(marcoRossi);
        gestore.inserisciDocente(lauraBianchi);
        gestore.inserisciDocente(giovanniEsposito);
        gestore.inserisciDocente(annaRossi);

        List<Docente> elenco = gestore.getElencoDocenti();
        Assertions.assertEquals(4, elenco.size());

        Assertions.assertEquals("Bianchi", elenco.get(0).getCognome());
        Assertions.assertEquals("Laura", elenco.get(0).getNome());

        Assertions.assertEquals("Esposito", elenco.get(1).getCognome());
        Assertions.assertEquals("Giovanni", elenco.get(1).getNome());

        Assertions.assertEquals("Rossi", elenco.get(2).getCognome());
        Assertions.assertEquals("Anna", elenco.get(2).getNome());

        Assertions.assertEquals("Rossi", elenco.get(3).getCognome());
        Assertions.assertEquals("Marco", elenco.get(3).getNome());
    }

    /**
     * @brief Verifica che un errore di salvataggio su storage restituisca false e faccia rollback.
     */
    @Test
    public void testErroreSalvataggioSuStorage() {
        simulaErroreSalvataggio = true;
        Assertions.assertFalse(gestore.inserisciDocente(giovanniEsposito));
        Assertions.assertTrue(gestore.getElencoDocenti().isEmpty());
    }

    /**
     * @brief Verifica il rollback in caso di errore di salvataggio durante l'eliminazione.
     */
    @Test
    public void testRollbackEliminaDocenteSuErroreStorage() {
        gestore.inserisciDocente(giovanniEsposito);
        simulaErroreSalvataggio = true;

        Assertions.assertFalse(gestore.eliminaDocente("g.esposito@unisa.it"));
        Assertions.assertEquals(1, gestore.getElencoDocenti().size());
    }
}