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
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * @brief Implementazione della persistenza dell'archivio su file locali di testo strutturati.
 *
 * Gestisce lettura e scrittura dei dati di aule, docenti e prenotazioni
 * senza dipendere da database esterni, preservando l'integrità dei riferimenti.
 *
 * @author ariannaapicella
 */
public class ArchivioFileStorage implements ArchivioStorage {

    private final String percorsoFileAule;
    private final String percorsoFileDocenti;
    private final String percorsoFilePrenotazioni;
    private static final String separatore = ";";
    private static final String REGEX_EMAIL = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    /**
     * @brief Costruttore della classe ArchivioFileStorage.
     * @param percorsoFileAule Percorso del file locale per il salvataggio delle aule.
     * @param percorsoFileDocenti Percorso del file locale per il salvataggio dei docenti.
     * @param percorsoFilePrenotazioni Percorso del file locale per il salvataggio delle prenotazioni.
     * @pre I percorsi forniti non sono nulli né vuoti.
     * @post L'istanza è inizializzata con i percorsi dei file di archivio.
     * @throws IllegalArgumentException Se uno dei percorsi forniti è nullo o vuoto.
     */
    public ArchivioFileStorage(String percorsoFileAule, String percorsoFileDocenti, String percorsoFilePrenotazioni) {
        if (percorsoFileAule == null || percorsoFileAule.trim().isEmpty()
                || percorsoFileDocenti == null || percorsoFileDocenti.trim().isEmpty()
                || percorsoFilePrenotazioni == null || percorsoFilePrenotazioni.trim().isEmpty()) {
            throw new IllegalArgumentException("I percorsi dei file di archivio non possono essere nulli o vuoti.");
        }
        this.percorsoFileAule = percorsoFileAule;
        this.percorsoFileDocenti = percorsoFileDocenti;
        this.percorsoFilePrenotazioni = percorsoFilePrenotazioni;
    }

    /**
     * @brief Crea le cartelle padre del file se non esistono ancora.
     * @param path Percorso del file di destinazione.
     * @throws IOException In caso di errore nella creazione delle cartelle.
     */
    private void preparaCartellaPadre(Path path) throws IOException {
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
    }

    /**
     * @brief Codifica i caratteri speciali (;, a capo, %) per preservare il formato CSV.
     * @param testo Stringa originale da salvare.
     * @return Stringa codificata sicura per la scrittura su singola riga.
     */
    private String escape(String testo) {
        if (testo == null) {
            return "";
        }
        return testo.replace("%", "%25")
                .replace(";", "%3B")
                .replace("\r", "%0D")
                .replace("\n", "%0A");
    }

    /**
     * @brief Decodifica i caratteri speciali precedentemente codificati con escape().
     * @param testo Stringa letta dal file CSV.
     * @return Stringa originale ripristinata.
     */
    private String unescape(String testo) {
        if (testo == null) {
            return "";
        }
        return testo.replace("%0A", "\n")
                .replace("%0D", "\r")
                .replace("%3B", ";")
                .replace("%25", "%");
    }

    /**
     * @brief Salva l'elenco delle aule sul file locale configurato.
     * @param aule Lista delle aule da scrivere su file.
     * @pre aule != null
     * @post Il file delle aule contiene lo stato aggiornato della lista.
     * @throws IOException In caso di errore di scrittura sul file system.
     */
    @Override
    public void salvaAule(List<Aula> aule) throws IOException {
        if (aule == null) {
            throw new IllegalArgumentException("La lista delle aule non può essere null.");
        }

        Path path = Paths.get(percorsoFileAule);
        preparaCartellaPadre(path);

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (Aula a : aule) {
                writer.write(escape(a.getCodice()) + separatore
                        + escape(a.getNome()) + separatore
                        + escape(a.getEdificio()) + separatore
                        + a.getPiano() + separatore
                        + a.getCapienza());
                writer.newLine();
            }
        }
    }

    /**
     * @brief Legge l'elenco delle aule dal file locale configurato.
     * @return Lista delle aule caricate, oppure lista vuota se il file non esiste.
     * @pre Il percorso del file aule è valido.
     * @post Restituisce la lista delle aule senza chiudere l'applicazione in caso di archivio assente.
     * @throws IOException In caso di file corrotto, malformato o non leggibile.
     */
    @Override
    public List<Aula> caricaAule() throws IOException {
        List<Aula> aule = new ArrayList<>();
        Path path = Paths.get(percorsoFileAule);
        if (!Files.exists(path)) {
            return aule;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String riga;
            while ((riga = reader.readLine()) != null) {
                if (riga.trim().isEmpty()) {
                    continue;
                }
                String[] campi = riga.split(separatore, -1);
                if (campi.length != 5) {
                    throw new IOException("Riga non valida nel file aule: " + riga);
                }
                try {
                    int piano = Integer.parseInt(campi[3].trim());
                    int capienza = Integer.parseInt(campi[4].trim());
                    aule.add(new Aula(unescape(campi[0]), unescape(campi[1]), unescape(campi[2]), piano, capienza));
                } catch (IllegalArgumentException | NullPointerException e) {
                    throw new IOException("Dati aula non validi nel file aule: " + riga, e);
                }
            }
        }
        return aule;
    }

    /**
     * @brief Salva l'elenco dei docenti sul file locale configurato.
     * @param docenti Lista dei docenti da scrivere su file.
     * @pre docenti != null
     * @post Il file dei docenti contiene lo stato aggiornato della lista.
     * @throws IOException In caso di errore di scrittura sul file system.
     */
    @Override
    public void salvaDocenti(List<Docente> docenti) throws IOException {
        if (docenti == null) {
            throw new IllegalArgumentException("La lista dei docenti non può essere null.");
        }

        Path path = Paths.get(percorsoFileDocenti);
        preparaCartellaPadre(path);

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (Docente d : docenti) {
                writer.write(escape(d.getEmail()) + separatore
                        + escape(d.getNome()) + separatore
                        + escape(d.getCognome()));
                writer.newLine();
            }
        }
    }

    /**
     * @brief Legge l'elenco dei docenti dal file locale configurato.
     * @return Lista dei docenti caricati, oppure lista vuota se il file non esiste.
     * @pre Il percorso del file docenti è valido.
     * @post Restituisce la lista dei docenti senza chiudere l'applicazione in caso di archivio assente.
     * @throws IOException In caso di file corrotto, malformato o non leggibile.
     */
    @Override
    public List<Docente> caricaDocenti() throws IOException {
        List<Docente> docenti = new ArrayList<>();
        Path path = Paths.get(percorsoFileDocenti);
        if (!Files.exists(path)) {
            return docenti;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String riga;
            while ((riga = reader.readLine()) != null) {
                if (riga.trim().isEmpty()) {
                    continue;
                }
                String[] campi = riga.split(separatore, -1);
                if (campi.length != 3) {
                    throw new IOException("Riga non valida nel file docenti: " + riga);
                }
                String email = unescape(campi[0]);
                String nome = unescape(campi[1]);
                String cognome = unescape(campi[2]);
                if (email.trim().isEmpty() || !email.trim().matches(REGEX_EMAIL)
                        || nome.trim().isEmpty() || cognome.trim().isEmpty()) {
                    throw new IOException("Dati docente non validi nel file docenti: " + riga);
                }
                docenti.add(new Docente(email, nome, cognome));
            }
        }
        return docenti;
    }

    /**
     * @brief Salva l'elenco delle prenotazioni sul file locale configurato.
     * @param prenotazioni Lista delle prenotazioni da scrivere su file.
     * @pre prenotazioni != null
     * @post Il file delle prenotazioni conserva dati e riferimenti ad aule e docenti.
     * @throws IOException In caso di errore di scrittura sul file system.
     */
    @Override
    public void salvaPrenotazioni(List<Prenotazione> prenotazioni) throws IOException {
        if (prenotazioni == null) {
            throw new IllegalArgumentException("La lista delle prenotazioni non può essere null.");
        }

        Path path = Paths.get(percorsoFilePrenotazioni);
        preparaCartellaPadre(path);

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (Prenotazione p : prenotazioni) {
                String termine = (p.getTermineRicorrenza() != null) ? p.getTermineRicorrenza().toString() : "";
                String idSerie = (p.getIdSerie() != null) ? escape(p.getIdSerie()) : "";

                writer.write(escape(p.getAula().getCodice()) + separatore
                        + escape(p.getDocenteResponsabile().getEmail()) + separatore
                        + p.getTipoAttivita().name() + separatore
                        + escape(p.getDenominazioneAttivita()) + separatore
                        + p.getInizio().toString() + separatore
                        + p.getFine().toString() + separatore
                        + p.isRicorrenzaSettimanale() + separatore
                        + termine + separatore
                        + idSerie);
                writer.newLine();
            }
        }
    }

    /**
     * @brief Legge l'elenco delle prenotazioni dal file locale configurato.
     * @return Lista delle prenotazioni caricate, oppure lista vuota se il file non esiste.
     * @pre Il percorso del file prenotazioni è valido.
     * @post Restituisce la lista delle prenotazioni senza chiudere l'applicazione in caso di archivio assente.
     * @throws IOException In caso di file corrotto, malformato o non leggibile.
     */
    @Override
    public List<Prenotazione> caricaPrenotazioni() throws IOException {
        List<Prenotazione> prenotazioni = new ArrayList<>();
        Path path = Paths.get(percorsoFilePrenotazioni);
        if (!Files.exists(path)) {
            return prenotazioni;
        }

        Map<String, Aula> mappaAule = new HashMap<>();
        for (Aula a : caricaAule()) {
            mappaAule.put(a.getCodice().trim().toLowerCase(Locale.ROOT), a);
        }

        Map<String, Docente> mappaDocenti = new HashMap<>();
        for (Docente d : caricaDocenti()) {
            mappaDocenti.put(d.getEmail().trim().toLowerCase(Locale.ROOT), d);
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String riga;
            while ((riga = reader.readLine()) != null) {
                if (riga.trim().isEmpty()) {
                    continue;
                }
                String[] campi = riga.split(separatore, -1);
                if (campi.length != 9) {
                    throw new IOException("Riga non valida nel file prenotazioni: " + riga);
                }

                String codiceAula = unescape(campi[0]);
                String emailDocente = unescape(campi[1]);
                Aula aula = mappaAule.get(codiceAula.trim().toLowerCase(Locale.ROOT));
                Docente docente = mappaDocenti.get(emailDocente.trim().toLowerCase(Locale.ROOT));

                if (aula == null) {
                    throw new IOException("Riferimento ad aula inesistente nel file prenotazioni: " + codiceAula);
                }
                if (docente == null) {
                    throw new IOException("Riferimento a docente inesistente nel file prenotazioni: " + emailDocente);
                }

                try {
                    TipoAttivita tipo = TipoAttivita.valueOf(campi[2].trim());
                    String denominazione = unescape(campi[3]);
                    if (denominazione.trim().isEmpty()) {
                        throw new IOException("Denominazione attività mancante nel file prenotazioni: " + riga);
                    }
                    LocalDateTime inizio = LocalDateTime.parse(campi[4].trim());
                    LocalDateTime fine = LocalDateTime.parse(campi[5].trim());
                    if (!inizio.toLocalDate().equals(fine.toLocalDate()) || !inizio.isBefore(fine)) {
                        throw new IOException("Intervallo orario non valido nel file prenotazioni: " + riga);
                    }

                    String flagRicorrente = campi[6].trim();
                    if (!"true".equalsIgnoreCase(flagRicorrente) && !"false".equalsIgnoreCase(flagRicorrente)) {
                        throw new IOException("Valore booleano non valido nel file prenotazioni: " + riga);
                    }
                    boolean ricorrente = Boolean.parseBoolean(flagRicorrente);

                    LocalDate termine = campi[7].trim().isEmpty() ? null : LocalDate.parse(campi[7].trim());
                    String idSerie = campi[8].trim().isEmpty() ? null : unescape(campi[8]);

                    if (ricorrente) {
                        if (termine == null || idSerie == null || termine.isBefore(inizio.toLocalDate())) {
                            throw new IOException("Dati ricorrenza incompleti o non validi nel file prenotazioni: " + riga);
                        }
                    } else if (termine != null || idSerie != null) {
                        throw new IOException("Campi ricorrenza presenti per una prenotazione singola: " + riga);
                    }

                    prenotazioni.add(new Prenotazione(
                            aula, docente, tipo, denominazione, inizio, fine, ricorrente, termine, idSerie));
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    throw new IOException("Formato dati non valido nel file prenotazioni: " + riga, e);
                }
            }
        }
        return prenotazioni;
    }
}