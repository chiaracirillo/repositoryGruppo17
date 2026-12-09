/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.model;


import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
/**
 *
 * @author chiar
 */
/**
 * 
 * @brief Test unitari per la classe Prenotazione.
 */
public class PrenotazioneTest{
     /**
     * @brief Verifica che il costruttore inizializzi correttamente tutti i campi della prenotazione.
     */
    @Test
    public void testCostruttoreMemorizzaTuttiIDati(){
        Aula aula = new Aula("A1", "Aula Magna", "Edificio A", 1, 100);
        Docente docente = new Docente("rossi@unisa.it", "Mario", "Rossi");
        LocalDateTime inizio = LocalDateTime.of(2026, 12, 14, 9, 0);
        LocalDateTime fine = LocalDateTime.of(2026, 12, 14, 11, 0);
        LocalDate termine = LocalDate.of(2027, 1, 31);
        Prenotazione prenotazione = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software", inizio, fine, true, termine, "SER-1");
        assertSame(aula, prenotazione.getAula());
        assertSame(docente, prenotazione.getDocenteResponsabile());
        assertEquals(TipoAttivita.LEZIONE, prenotazione.getTipoAttivita());
        assertEquals("Ingegneria del Software", prenotazione.getDenominazioneAttivita());
        assertEquals(inizio, prenotazione.getInizio());
        assertEquals(fine, prenotazione.getFine());
        assertTrue(prenotazione.isRicorrenzaSettimanale());
        assertEquals(termine, prenotazione.getTermineRicorrenza());
        assertEquals("SER-1", prenotazione.getIdSerie());
    }
     /**
     * @brief Verifica che una prenotazione singola possa avere termine ricorrenza e idSerie null.
     */

    @Test
    public void testPrenotazioneSingolaPuoNonAvereIdSerie(){
        Aula aula = new Aula("A1", "Aula Magna", "Edificio A", 1, 100);
        Docente docente = new Docente("rossi@unisa.it", "Mario", "Rossi");
        Prenotazione prenotazione = new Prenotazione(aula, docente, TipoAttivita.ESAME, "Esame di prova", LocalDateTime.of(2026, 12, 14, 9, 0), LocalDateTime.of(2026, 12, 14, 11, 0), false, null, null);
        assertFalse(prenotazione.isRicorrenzaSettimanale());
        assertNull(prenotazione.getTermineRicorrenza());
        assertNull(prenotazione.getIdSerie());
    }
}