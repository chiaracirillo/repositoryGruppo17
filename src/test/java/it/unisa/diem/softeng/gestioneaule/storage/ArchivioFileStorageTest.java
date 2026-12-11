/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.storage;

import it.unisa.diem.softeng.gestioneaule.model.Aula;
import it.unisa.diem.softeng.gestioneaule.model.Docente;
import it.unisa.diem.softeng.gestioneaule.model.Prenotazione;
import it.unisa.diem.softeng.gestioneaule.model.TipoAttivita;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * @brief Test unitari per la classe ArchivioFileStorage.
 * @author ariannaapicella
 */
public class ArchivioFileStorageTest {

    @TempDir
    Path tempDir;

    private ArchivioFileStorage storage;
    private Path fileAule;
    private Path fileDocenti;
    private Path filePrenotazioni;

    /**
     * @brief Inizializza i file temporanei e lo storage prima di ogni test.
     */
    @BeforeEach
    public void setUp() {
        fileAule = tempDir.resolve("aule.csv");
        fileDocenti = tempDir.resolve("docenti.csv");
        filePrenotazioni = tempDir.resolve("prenotazioni.csv");
        storage = new ArchivioFileStorage(
                fileAule.toString(),
                fileDocenti.toString(),
                filePrenotazioni.toString());
    }

    /**
     * @brief Verifica il salvataggio e il successivo caricamento delle aule su file.
     */
    @Test
    public void testSalvaECaricaAule() throws IOException {
        Aula a1 = new Aula("A1", "Aula Magna; Ala Est", "Edificio F", 1, 200);
        Aula a2 = new Aula("B2", "Lab Info", "Edificio E", 0, 50);
        storage.salvaAule(Arrays.asList(a1, a2));

        List<Aula> caricate = storage.caricaAule();

        Assertions.assertEquals(2, caricate.size());
        Assertions.assertEquals("A1", caricate.get(0).getCodice());
        Assertions.assertEquals("Aula Magna; Ala Est", caricate.get(0).getNome());
        Assertions.assertEquals(200, caricate.get(0).getCapienza());
        Assertions.assertEquals("B2", caricate.get(1).getCodice());
    }

    /**
     * @brief Verifica il salvataggio e il successivo caricamento dei docenti su file.
     */
    @Test
    public void testSalvaECaricaDocenti() throws IOException {
        Docente d1 = new Docente("m.rossi@unisa.it", "Marco", "Rossi");
        Docente d2 = new Docente("l.bianchi@unisa.it", "Laura", "Bianchi");
        storage.salvaDocenti(Arrays.asList(d1, d2));

        List<Docente> caricati = storage.caricaDocenti();

        Assertions.assertEquals(2, caricati.size());
        Assertions.assertEquals("m.rossi@unisa.it", caricati.get(0).getEmail());
        Assertions.assertEquals("Marco", caricati.get(0).getNome());
        Assertions.assertEquals("Rossi", caricati.get(0).getCognome());
        Assertions.assertEquals("l.bianchi@unisa.it", caricati.get(1).getEmail());
    }

    /**
     * @brief Verifica salvataggio, caricamento e ricostruzione riferimenti per prenotazioni singole e ricorrenti.
     */
    @Test
    public void testSalvaECaricaPrenotazioni() throws IOException {
        Aula aula = new Aula("A1", "Aula Magna", "Edificio F", 1, 200);
        Docente docente = new Docente("m.rossi@unisa.it", "Marco", "Rossi");
        storage.salvaAule(Collections.singletonList(aula));
        storage.salvaDocenti(Collections.singletonList(docente));

        Prenotazione singola = new Prenotazione(
                aula,
                docente,
                TipoAttivita.ESAME,
                "Ingegneria; Appello\nInvernale",
                LocalDateTime.of(2027, 1, 18, 9, 0),
                LocalDateTime.of(2027, 1, 18, 11, 0),
                false,
                null,
                null);

        Prenotazione ricorrente = new Prenotazione(
                aula,
                docente,
                TipoAttivita.LEZIONE,
                "Analisi 2",
                LocalDateTime.of(2027, 1, 20, 14, 0),
                LocalDateTime.of(2027, 1, 20, 16, 0),
                true,
                LocalDate.of(2027, 2, 24),
                "SERIE-01");

        storage.salvaPrenotazioni(Arrays.asList(singola, ricorrente));
        List<Prenotazione> caricate = storage.caricaPrenotazioni();

        Assertions.assertEquals(2, caricate.size());

        Prenotazione p1 = caricate.get(0);
        Assertions.assertEquals("A1", p1.getAula().getCodice());
        Assertions.assertEquals("m.rossi@unisa.it", p1.getDocenteResponsabile().getEmail());
        Assertions.assertEquals(TipoAttivita.ESAME, p1.getTipoAttivita());
        Assertions.assertEquals("Ingegneria; Appello\nInvernale", p1.getDenominazioneAttivita());
        Assertions.assertFalse(p1.isRicorrenzaSettimanale());
        Assertions.assertNull(p1.getTermineRicorrenza());
        Assertions.assertNull(p1.getIdSerie());

        Prenotazione p2 = caricate.get(1);
        Assertions.assertTrue(p2.isRicorrenzaSettimanale());
        Assertions.assertEquals(LocalDate.of(2027, 2, 24), p2.getTermineRicorrenza());
        Assertions.assertEquals("SERIE-01", p2.getIdSerie());
    }

    /**
     * @brief Verifica che il caricamento da file inesistenti restituisca liste vuote senza eccezioni.
     */
    @Test
    public void testCaricamentoFileAssentiRestituisceListeVuote() throws IOException {
        Assertions.assertTrue(storage.caricaAule().isEmpty());
        Assertions.assertTrue(storage.caricaDocenti().isEmpty());
        Assertions.assertTrue(storage.caricaPrenotazioni().isEmpty());
    }

    /**
     * @brief Verifica il lancio di IOException in caso di file aule corrotto.
     */
    @Test
    public void testCaricaAuleFileCorrottoLanciaIOException() throws IOException {
        Files.write(fileAule, Collections.singletonList("RIGA;INCOMPLETA"), StandardCharsets.UTF_8);
        Assertions.assertThrows(IOException.class, () -> storage.caricaAule());
    }

    /**
     * @brief Verifica il rifiuto di un file aule con capienza minore o uguale a zero.
     */
    @Test
    public void testCaricaAuleCapienzaNonValidaLanciaIOException() throws IOException {
        Files.write(fileAule, Collections.singletonList("A1;Aula Magna;Edificio F;1;0"), StandardCharsets.UTF_8);
        Assertions.assertThrows(IOException.class, () -> storage.caricaAule());
    }

    /**
     * @brief Verifica il rifiuto di un file docenti con email malformata.
     */
    @Test
    public void testCaricaDocentiEmailNonValidaLanciaIOException() throws IOException {
        Files.write(fileDocenti, Collections.singletonList("email_non_valida;Marco;Rossi"), StandardCharsets.UTF_8);
        Assertions.assertThrows(IOException.class, () -> storage.caricaDocenti());
    }

    /**
     * @brief Verifica il rifiuto di un file prenotazioni con campo booleano non valido.
     */
    @Test
    public void testCaricaPrenotazioniBooleanoNonValidoLanciaIOException() throws IOException {
        storage.salvaAule(Collections.singletonList(new Aula("A1", "Aula Magna", "Edificio F", 1, 200)));
        storage.salvaDocenti(Collections.singletonList(new Docente("m.rossi@unisa.it", "Marco", "Rossi")));
        String riga = "A1;m.rossi@unisa.it;LEZIONE;Analisi;2027-01-18T09:00;2027-01-18T11:00;forse;;";
        Files.write(filePrenotazioni, Collections.singletonList(riga), StandardCharsets.UTF_8);

        Assertions.assertThrows(IOException.class, () -> storage.caricaPrenotazioni());
    }

    /**
     * @brief Verifica il rifiuto di un file prenotazioni con orario di inizio non precedente alla fine.
     */
    @Test
    public void testCaricaPrenotazioniOrariNonValidiLanciaIOException() throws IOException {
        storage.salvaAule(Collections.singletonList(new Aula("A1", "Aula Magna", "Edificio F", 1, 200)));
        storage.salvaDocenti(Collections.singletonList(new Docente("m.rossi@unisa.it", "Marco", "Rossi")));
        String riga = "A1;m.rossi@unisa.it;LEZIONE;Analisi;2027-01-18T11:00;2027-01-18T09:00;false;;";
        Files.write(filePrenotazioni, Collections.singletonList(riga), StandardCharsets.UTF_8);

        Assertions.assertThrows(IOException.class, () -> storage.caricaPrenotazioni());
    }

    /**
     * @brief Verifica il rifiuto di un file prenotazioni con riferimento a un'aula inesistente.
     */
    @Test
    public void testCaricaPrenotazioniRiferimentoInesistenteLanciaIOException() throws IOException {
        storage.salvaDocenti(Collections.singletonList(new Docente("m.rossi@unisa.it", "Marco", "Rossi")));
        String riga = "Z99;m.rossi@unisa.it;LEZIONE;Analisi;2027-01-18T09:00;2027-01-18T11:00;false;;";
        Files.write(filePrenotazioni, Collections.singletonList(riga), StandardCharsets.UTF_8);

        Assertions.assertThrows(IOException.class, () -> storage.caricaPrenotazioni());
    }
}