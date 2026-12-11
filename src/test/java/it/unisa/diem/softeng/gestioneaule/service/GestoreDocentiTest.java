/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.service;

import it.unisa.diem.softeng.gestioneaule.model.Aula;
import it.unisa.diem.softeng.gestioneaule.model.Docente;
import it.unisa.diem.softeng.gestioneaule.model.Prenotazione;
import it.unisa.diem.softeng.gestioneaule.storage.ArchivioStorage;
import java.io.IOException;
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
    private boolean simulaErroreSalvataggio;
    private ArchivioStorage storageInMemoria;
    private GestoreDocenti gestore;
    private Docente lauraBianchi;
    private Docente giovanniEsposito;
    private Docente marcoRossi;

    /**
     * @brief inizializza storage simulato, gestore e docenti di prova prima di ogni test
     */
    @BeforeEach
    public void setUp() {
        archivioSimulato = new ArrayList<>();
        simulaErroreSalvataggio = false;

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
                return new ArrayList<>(archivioSimulato);
            }

            @Override
            public void salvaPrenotazioni(List<Prenotazione> prenotazioni) throws IOException {
            }

            @Override
            public List<Prenotazione> caricaPrenotazioni() throws IOException {
                return new ArrayList<>();
            }
        };

        gestore = new GestoreDocenti(storageInMemoria);
        lauraBianchi = new Docente("l.bianchi@unisa.it", "Laura", "Bianchi");
        giovanniEsposito = new Docente("g.esposito@unisa.it", "Giovanni", "Esposito");
        marcoRossi = new Docente("m.rossi@unisa.it", "Marco", "Rossi");
    }

    /**
     * @brief verifica che il costruttore carichi eventuali docenti già presenti nell'archivio
     */
    @Test
    public void testCaricamentoInizialeDaStorage() {
        archivioSimulato.add(lauraBianchi);
        GestoreDocenti gestoreCaricato = new GestoreDocenti(storageInMemoria);

        Assertions.assertEquals(1, gestoreCaricato.getElencoDocenti().size());
        Assertions.assertEquals("l.bianchi@unisa.it", gestoreCaricato.getElencoDocenti().get(0).getEmail());
    }

    /**
     * @brief verifica che inserisciDocente aggiunga un docente valido e rifiuti duplicati o dati invalidi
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
     * @brief verifica che modificaDocente aggiorni i dati di un docente esistente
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
     * @brief verifica che eliminaDocente rimuova un docente esistente e restituisca false se assente
     */
    @Test
    public void testEliminaDocente() {
        gestore.inserisciDocente(giovanniEsposito);
        Assertions.assertTrue(gestore.eliminaDocente("g.esposito@unisa.it"));
        Assertions.assertTrue(gestore.getElencoDocenti().isEmpty());
        Assertions.assertFalse(gestore.eliminaDocente("g.esposito@unisa.it"));
    }

    /**
     * @brief verifica che getElencoDocenti restituisca i docenti ordinati per cognome e poi per nome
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
     * @brief verifica che un errore di salvataggio su storage restituisca false e faccia rollback
     */
    @Test
    public void testErroreSalvataggioSuStorage() {
        simulaErroreSalvataggio = true;
        Assertions.assertFalse(gestore.inserisciDocente(giovanniEsposito));
        Assertions.assertTrue(gestore.getElencoDocenti().isEmpty());
    }
}