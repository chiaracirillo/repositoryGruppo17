/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.model;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 *
 * @author chris
 */

/**
 * @brief Contiene i test unitari della classe Aula.
 *
 * Verifica la creazione delle aule, il funzionamento dei getter
 * e dei setter e il rispetto delle precondizioni sui dati.
 */
public class AulaTest {
    
     /**
     * @brief Verifica la creazione di un'aula con dati validi.
     * @pre Il codice, il nome e l'edificio sono presenti
     *      e la capienza è maggiore di zero.
     * @post Il codice restituito dal getter coincide
     *       con quello fornito al costruttore.
     */
     @Test
    public void testCreazioneAula() {
        Aula aula = new Aula("A101", "Aula Magna", "Edificio A", 1, 50);

        assertEquals("A101", aula.getCodice());
    }
    
     /**
     * @brief Verifica la modifica del nome di un'aula.
     * @pre Esiste un'aula valida e il nuovo nome non è nullo né vuoto.
     * @post Il getter del nome restituisce il nuovo valore assegnato.
     */
@Test
public void testModificaNome() {
    Aula aula = new Aula("A101", "Aula Magna", "Edificio A", 1, 50);

    aula.setNome("Aula Informatica");

    assertEquals("Aula Informatica", aula.getNome());
}

 /**
     * @brief Verifica il corretto funzionamento dei getter di Aula.
     * @pre È stata creata un'aula con dati validi.
     * @post I getter restituiscono il nome, l'edificio,
     *       il piano e la capienza assegnati al costruttore.
     */
@Test
public void testGetter() {
    Aula aula = new Aula("A101", "Aula Magna", "Edificio A", 1, 50);

    assertEquals("Aula Magna", aula.getNome());
    assertEquals("Edificio A", aula.getEdificio());
    assertEquals(1, aula.getPiano());
    assertEquals(50, aula.getCapienza());
}

 /**
     * @brief Verifica la modifica della capienza di un'aula.
     * @pre Esiste un'aula valida e la nuova capienza è positiva.
     * @post Il getter della capienza restituisce il nuovo valore.
     */
@Test
public void testModificaCapienza() {
    Aula aula = new Aula("A101", "Aula Magna", "Edificio A", 1, 50);

    aula.setCapienza(80);

    assertEquals(80, aula.getCapienza());
}

 /**
     * @brief Verifica la modifica dell'edificio di un'aula.
     * @pre Esiste un'aula valida e il nuovo edificio
     *      non è nullo né vuoto.
     * @post Il getter dell'edificio restituisce il nuovo valore.
     */
@Test
public void testModificaEdificio() {
    Aula aula = new Aula("A101", "Aula Magna", "Edificio A", 1, 50);

    aula.setEdificio("Edificio B");

    assertEquals("Edificio B", aula.getEdificio());
}

/**
     * @brief Verifica la modifica del piano di un'aula.
     * @pre Esiste un'aula valida.
     * @post Il getter del piano restituisce il nuovo valore assegnato.
     */
@Test
public void testModificaPiano() {
    Aula aula = new Aula("A101", "Aula Magna", "Edificio A", 1, 50);

    aula.setPiano(2);

    assertEquals(2, aula.getPiano());
}

 /**
     * @brief Verifica che la capienza minima positiva sia accettata.
     * @pre Viene richiesta la creazione di un'aula
     *      con capienza uguale a 1.
     * @post L'aula viene creata e il getter restituisce
     *       una capienza pari a 1.
     */
@Test
public void testCapienzaMinimaValida() {
    Aula aula = new Aula("A102", "Aula Piccola", "Edificio B", 0, 1);

    assertEquals(1, aula.getCapienza());
}

 /**
     * @brief Verifica il rifiuto di una capienza uguale a zero.
     * @pre Si tenta di creare un'aula con capienza pari a 0.
     * @post Il costruttore lancia IllegalArgumentException.
     */
@Test
public void testCapienzaZero(){
    assertThrows(IllegalArgumentException.class, () -> {
        new Aula("A103", "Aula Piccola", "Edificio B", 1, 0);
    });
}

 /**
     * @brief Verifica il rifiuto di una capienza negativa.
     * @pre Si tenta di creare un'aula con capienza pari a -10.
     * @post Il costruttore lancia IllegalArgumentException.
     */
@Test
public void testcapienzaNegativa(){
    assertThrows(IllegalArgumentException.class, () -> {
        new Aula("A104", "Aula Studio", "Edificio C", 1, -10);
    });
}

 /**
     * @brief Verifica il rifiuto di un codice identificativo nullo.
     * @pre Si tenta di creare un'aula con codice null.
     * @post Il costruttore lancia NullPointerException.
     */
@Test
public void testCodiceNull() {
    assertThrows(NullPointerException.class, () -> {
        new Aula(null, "Aula Magna", "Edificio A", 1, 50);
    });
}

 /**
     * @brief Verifica il rifiuto di un nome vuoto.
     * @pre Si tenta di creare un'aula con nome uguale alla stringa vuota.
     * @post Il costruttore lancia IllegalArgumentException.
     */
@Test
public void testNomeVuoto() {
    assertThrows(IllegalArgumentException.class, () -> {
        new Aula("A105", "", "Edificio A", 1, 50);
    });
}

/**
     * @brief Verifica il rifiuto di un codice identificativo vuoto.
     * @pre Si tenta di creare un'aula con codice uguale alla stringa vuota.
     * @post Il costruttore lancia IllegalArgumentException.
     */
@Test
public void testCodiceVuoto() {
    assertThrows(IllegalArgumentException.class, () -> {
        new Aula("", "Aula Magna", "Edificio A", 1, 50);
    });
}

 /**
     * @brief Verifica il rifiuto di un edificio nullo.
     * @pre Si tenta di creare un'aula con edificio null.
     * @post Il costruttore lancia NullPointerException.
     */
@Test
public void testEdificioNull() {
    assertThrows(NullPointerException.class, () -> {
        new Aula("A106", "Aula Magna", null, 1, 50);
    });
}

 /**
     * @brief Verifica il rifiuto di un edificio vuoto.
     * @pre Si tenta di creare un'aula con edificio uguale
     *      alla stringa vuota.
     * @post Il costruttore lancia IllegalArgumentException.
     */
@Test
public void testEdificioVuoto() {
    assertThrows(IllegalArgumentException.class, () -> {
        new Aula("A107", "Aula Magna", "", 1, 50);
    });
}

 /**
     * @brief Verifica il rifiuto di un nome nullo.
     * @pre Si tenta di creare un'aula con nome null.
     * @post Il costruttore lancia NullPointerException.
     */
@Test
public void testNomeNull() {
    assertThrows(NullPointerException.class, () -> {
        new Aula("A108", null, "Edificio A", 1, 50);
    });
}

 /**
     * @brief Verifica il rifiuto di una capienza nulla nel setter.
     * @pre Esiste un'aula valida con capienza positiva. Si tenta di impostare la capienza a 0.
     * @post Il metodo setCapienza lancia IllegalArgumentException.
     */
@Test
public void testSetCapienzaZero() {
    Aula aula = new Aula("A109", "Aula Magna", "Edificio A", 1, 50);

    assertThrows(IllegalArgumentException.class, () -> {
        aula.setCapienza(0);
    });
}

 /**
     * @brief Verifica il rifiuto di una capienza negativa nel setter.
     * @pre Esiste un'aula valida con capienza positiva. Si tenta di impostare la capienza a -10.
     * @post Il metodo setCapienza lancia IllegalArgumentException.
     */
@Test
public void testSetCapienzaNegativa() {
    Aula aula = new Aula("A110", "Aula Magna", "Edificio A", 1, 50);

    assertThrows(IllegalArgumentException.class, () -> {
        aula.setCapienza(-10);
    });
}

 /**
     * @brief Verifica il rifiuto di un nome vuoto nel setter.
     * @pre Esiste un'aula valida. Si tenta di assegnare una stringa vuota come nome.
     * @post Il metodo setNome lancia IllegalArgumentException.
     */
@Test
public void testSetNomeVuoto() {
    Aula aula = new Aula("A111", "Aula Magna", "Edificio A", 1, 50);

    assertThrows(IllegalArgumentException.class, () -> {
        aula.setNome("");
    });
}

/**
     * @brief Verifica il rifiuto di un nome nullo nel setter.
     * @pre Esiste un'aula valida. Si tenta di assegnare null come nome.
     * @post Il metodo setNome lancia NullPointerException.
     */
@Test
public void testSetNomeNull() {
    Aula aula = new Aula("A112", "Aula Magna", "Edificio A", 1, 50);

    assertThrows(NullPointerException.class, () -> {
        aula.setNome(null);
    });
}

/**
     * @brief Verifica il rifiuto di un edificio vuoto nel setter.
     * @pre Esiste un'aula valida. Si tenta di assegnare una stringa vuota come edificio.
     * @post Il metodo setEdificio lancia IllegalArgumentException.
     */
@Test
public void testSetEdificioVuoto() {
    Aula aula = new Aula("A113", "Aula Magna", "Edificio A", 1, 50);

    assertThrows(IllegalArgumentException.class, () -> {
        aula.setEdificio("");
    });
}

 /**
     * @brief Verifica il rifiuto di un edificio nullo nel setter.
     * @pre Esiste un'aula valida. Si tenta di assegnare null come edificio.
     * @post Il metodo setEdificio lancia NullPointerException.
     */
@Test
public void testSetEdificioNull() {
    Aula aula = new Aula("A114", "Aula Magna", "Edificio A", 1, 50);

    assertThrows(NullPointerException.class, () -> {
        aula.setEdificio(null);
    });
}
  
}
