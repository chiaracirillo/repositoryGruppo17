/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.model;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @brief unit test per la classe Docente con JUnit 5
 *
 * @author giusi
 */
public class DocenteTest {

    private Docente docente;

    /**
     * @brief Inizializza un oggetto Docente di prova prima di ogni test.
     */
    @BeforeEach
    public void setUp() {
        docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
    }

    /**
     * @brief Verifica che il costruttore inizializzi correttamente email, nome e cognome.
     */
    @Test
    public void testCostruttoreEGetter() {
        Assertions.assertEquals("m.rossi@unisa.it", docente.getEmail());
        Assertions.assertEquals("Mario", docente.getNome());
        Assertions.assertEquals("Rossi", docente.getCognome());
    }

    /**
     * @brief Verifica che setNome aggiorni correttamente il nome del docente.
     */
    @Test
    public void testSetNome() {
        docente.setNome("Luigi");
        Assertions.assertEquals("Luigi", docente.getNome());
        Assertions.assertEquals("Rossi", docente.getCognome());
        Assertions.assertEquals("m.rossi@unisa.it", docente.getEmail());
    }

    /**
     * @brief Verifica che setCognome aggiorni correttamente il cognome del docente.
     */
    @Test
    public void testSetCognome() {
        docente.setCognome("Verdi");
        Assertions.assertEquals("Verdi", docente.getCognome());
        Assertions.assertEquals("Mario", docente.getNome());
        Assertions.assertEquals("m.rossi@unisa.it", docente.getEmail());
    }

    /**
     * @brief Verifica che setEmail aggiorni correttamente l'email istituzionale del docente.
     */
    @Test
    public void testSetEmail() {
        docente.setEmail("l.verdi@unisa.it");
        Assertions.assertEquals("l.verdi@unisa.it", docente.getEmail());
        Assertions.assertEquals("Mario", docente.getNome());
        Assertions.assertEquals("Rossi", docente.getCognome());
    }
}