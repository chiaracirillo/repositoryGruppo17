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
 * @brief Unit test per la classe GestoreAule con JUnit 5
 *
 * @author giusi
 */
public class GestoreAuleTest {
    private ArchivioStorage storageInMemoria;
    private GestoreAule gestore;
    private Aula aula1;
    private Aula aula2;

    /**
     * @brief inizializza uno storage fittizio in memoria e un nuovo GestoreAule prima di ogni test
     */
    @BeforeEach
    public void setUp() {
        storageInMemoria = new ArchivioStorage() {
            private List<Aula> auleSalvate = new ArrayList<>();

            @Override
            public void salvaAule(List<Aula> aule) throws IOException {
                this.auleSalvate = new ArrayList<>(aule);
            }

            @Override
            public List<Aula> caricaAule() throws IOException {
                return new ArrayList<>(auleSalvate);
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
            }

            @Override
            public List<Prenotazione> caricaPrenotazioni() throws IOException {
                return new ArrayList<>();
            }
        };

        gestore = new GestoreAule(storageInMemoria);
        aula1 = new Aula("A1", "Aula P1", "Edificio F2", 1, 120);
        aula2 = new Aula("A2", "Aula P2", "Edificio F3", 2, 80);
    }

    /**
     * @brief verifica che inserisciAula aggiunga un'aula valida e rifiuti duplicati o dati nulli
     */
    @Test
    public void testInserisciAula() {
        Assertions.assertTrue(gestore.inserisciAula(aula1));
        Assertions.assertEquals(1, gestore.getElencoAule().size());

        // Duplicato (anche con codice case-insensitive)
        Aula duplicata = new Aula("a1", "Altra", "F2", 1, 50);
        Assertions.assertFalse(gestore.inserisciAula(duplicata));
        Assertions.assertFalse(gestore.inserisciAula(null));
    }

    /**
     * @brief verifica che modificaAula aggiorni un'aula esistente e gestisca codici inesistenti o conflitti
     */
    @Test
    public void testModificaAula() {
        gestore.inserisciAula(aula1);
        gestore.inserisciAula(aula2);

        Aula modificata = new Aula("A1", "Aula P1 Ristrutturata", "Edificio F2", 1, 150);
        Assertions.assertTrue(gestore.modificaAula("A1", modificata));
        Assertions.assertEquals("Aula P1 Ristrutturata", gestore.getElencoAule().get(0).getNome());
        Assertions.assertEquals(150, gestore.getElencoAule().get(0).getCapienza());

        // Codice inesistente
        Assertions.assertFalse(gestore.modificaAula("INESISTENTE", modificata));

        // Nuovo codice già usato da aula2
        Aula conflittoCodice = new Aula("A2", "Conflitto", "F2", 1, 60);
        Assertions.assertFalse(gestore.modificaAula("A1", conflittoCodice));
    }

    /**
     * @brief verifica che eliminaAula rimuova un'aula esistente e restituisca false se assente
     */
    @Test
    public void testEliminaAula() {
        gestore.inserisciAula(aula1);
        Assertions.assertTrue(gestore.eliminaAula("A1"));
        Assertions.assertTrue(gestore.getElencoAule().isEmpty());
        Assertions.assertFalse(gestore.eliminaAula("A1"));
    }

    /**
     * @brief verifica che getElencoAule restituisca una copia senza esporre la lista interna
     */
    @Test
    public void testGetElencoAule() {
        gestore.inserisciAula(aula1);
        List<Aula> elenco = gestore.getElencoAule();
        elenco.clear();
        Assertions.assertEquals(1, gestore.getElencoAule().size());
    }
}