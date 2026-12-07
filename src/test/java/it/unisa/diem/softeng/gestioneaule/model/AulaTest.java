/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.model;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 *
 * @author chris
 */
public class AulaTest {
     @Test
    public void testCreazioneAula() {
        Aula aula = new Aula("A101", "Aula Magna", "Edificio A", 1, 50);

        assertEquals("A101", aula.getCodice());
    }
    
@Test
public void testModificaNome() {
    Aula aula = new Aula("A101", "Aula Magna", "Edificio A", 1, 50);

    aula.setNome("Aula Informatica");

    assertEquals("Aula Informatica", aula.getNome());
}

@Test
public void testGetter() {
    Aula aula = new Aula("A101", "Aula Magna", "Edificio A", 1, 50);

    assertEquals("Aula Magna", aula.getNome());
    assertEquals("Edificio A", aula.getEdificio());
    assertEquals(1, aula.getPiano());
    assertEquals(50, aula.getCapienza());
}

@Test
public void testModificaCapienza() {
    Aula aula = new Aula("A101", "Aula Magna", "Edificio A", 1, 50);

    aula.setCapienza(80);

    assertEquals(80, aula.getCapienza());
}


    
}
