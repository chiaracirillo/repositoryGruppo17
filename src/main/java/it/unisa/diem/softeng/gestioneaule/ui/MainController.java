package it.unisa.diem.softeng.gestioneaule.ui;

import it.unisa.diem.softeng.gestioneaule.model.Aula;
import it.unisa.diem.softeng.gestioneaule.model.Docente;
import it.unisa.diem.softeng.gestioneaule.model.Prenotazione;

import it.unisa.diem.softeng.gestioneaule.service.GestoreAule;
import it.unisa.diem.softeng.gestioneaule.service.GestoreDocenti;
import it.unisa.diem.softeng.gestioneaule.service.GestorePrenotazioni;

import java.util.ArrayList;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

/**
 * @brief Controller principale per la gestione
 *        dell'interfaccia grafica (GUI).
 */
public class MainController {

    // ========================================
    // COMPONENTI GRAFICI - AULE
    // ========================================

    @FXML
    private TableView<Aula> tabellaAule;

    @FXML
    private TextField ricercaAule;

    @FXML
    private ComboBox<Integer> filtroCapienzaAule;

    @FXML
    private TableColumn<Aula, String> colonnaCodiceAule;

    @FXML
    private TableColumn<Aula, String> colonnaNomeAule;

    @FXML
    private TableColumn<Aula, String> colonnaEdificioAule;

    @FXML
    private TableColumn<Aula, Integer> colonnaPianoAule;

    @FXML
    private TableColumn<Aula, Integer> colonnaCapienzaAule;


    // ========================================
    // COMPONENTI GRAFICI - DOCENTI
    // ========================================

    @FXML
    private TextField ricercaDocenti;

    @FXML
    private TableView<Docente> tabellaDocenti;

    @FXML
    private TableColumn<Docente, String> colonnaCognomeDocenti;

    @FXML
    private TableColumn<Docente, String> colonnaNomeDocenti;

    @FXML
    private TableColumn<Docente, String> colonnaEmailDocenti;


    // ========================================
    // GESTORI
    // ========================================

    private GestoreAule gestoreAule;
    private GestoreDocenti gestoreDocenti;
    private GestorePrenotazioni gestorePrenotazioni;


    // ========================================
    // INIZIALIZZAZIONE
    // ========================================

    /**
     * @brief Configura le colonne e i filtri
     *        quando viene caricata la schermata.
     *
     * @post I componenti grafici sono configurati.
     */
    @FXML
    public void initialize() {

        // Colonne della tabella Aule

        colonnaCodiceAule.setCellValueFactory(
            new PropertyValueFactory<>("codice")
        );

        colonnaNomeAule.setCellValueFactory(
            new PropertyValueFactory<>("nome")
        );

        colonnaEdificioAule.setCellValueFactory(
            new PropertyValueFactory<>("edificio")
        );

        colonnaPianoAule.setCellValueFactory(
            new PropertyValueFactory<>("piano")
        );

        colonnaCapienzaAule.setCellValueFactory(
            new PropertyValueFactory<>("capienza")
        );

        // Colonne della tabella Docenti

        colonnaCognomeDocenti.setCellValueFactory(
            new PropertyValueFactory<>("cognome")
        );

        colonnaNomeDocenti.setCellValueFactory(
            new PropertyValueFactory<>("nome")
        );

        colonnaEmailDocenti.setCellValueFactory(
            new PropertyValueFactory<>("email")
        );

        // Valori proposti per la capienza minima

        filtroCapienzaAule.getItems().setAll(
            20, 50, 100, 150, 200
        );

        // Ricerca Aule in tempo reale

        ricercaAule.textProperty().addListener(
            (obs, vecchio, nuovo) -> aggiornaTabellaAule()
        );

        // Filtro Capienza in tempo reale

        filtroCapienzaAule.valueProperty().addListener(
            (obs, vecchio, nuovo) -> aggiornaTabellaAule()
        );

        // Ricerca Docenti in tempo reale

        ricercaDocenti.textProperty().addListener(
            (obs, vecchio, nuovo) -> aggiornaTabellaDocenti()
        );

        // I gestori non vengono utilizzati qui:
        // saranno ricevuti successivamente.
    }


    // ========================================
    // COLLEGAMENTO AI GESTORI
    // ========================================

    /**
     * @brief Riceve i tre gestori dall'applicazione
     *        e carica le tabelle disponibili.
     *
     * @param gestoreAule Gestore delle aule.
     * @param gestoreDocenti Gestore dei docenti.
     * @param gestorePrenotazioni Gestore prenotazioni.
     *
     * @post I gestori ricevuti sono memorizzati.
     */
    public void initGestori(
            GestoreAule gestoreAule,
            GestoreDocenti gestoreDocenti,
            GestorePrenotazioni gestorePrenotazioni) {

        this.gestoreAule = gestoreAule;
        this.gestoreDocenti = gestoreDocenti;
        this.gestorePrenotazioni = gestorePrenotazioni;

        aggiornaTabellaAule();
        aggiornaTabellaDocenti();
    }


    /**
     * @brief Collega separatamente il gestore Aule.
     * @param gestoreAule Gestore da collegare.
     */
    public void setGestoreAule(GestoreAule gestoreAule) {

        this.gestoreAule = gestoreAule;
        aggiornaTabellaAule();
    }


    // ========================================
    // RICERCA E FILTRI - AULE
    // ========================================

    /**
     * @brief Aggiorna la tabella delle aule
     *        applicando ricerca e capienza minima.
     *
     * @post La tabella mostra le aule corrispondenti
     *       ai filtri selezionati.
     */
    private void aggiornaTabellaAule() {

        if (gestoreAule == null || tabellaAule == null) {
            return;
        }

        String ricerca = ricercaAule.getText()
                .trim().toLowerCase();

        Integer capienzaMinima =
                filtroCapienzaAule.getValue();

        List<Aula> risultato = new ArrayList<>();

        for (Aula aula : gestoreAule.getElencoAule()) {

            boolean testoValido = ricerca.isEmpty()
                    || (aula.getNome() != null
                        && aula.getNome().toLowerCase()
                            .contains(ricerca))
                    || (aula.getCodice() != null
                        && aula.getCodice().toLowerCase()
                            .contains(ricerca));

            boolean capienzaValida =
                    capienzaMinima == null
                    || aula.getCapienza() >= capienzaMinima;

            if (testoValido && capienzaValida) {
                risultato.add(aula);
            }
        }

        tabellaAule.setItems(
            FXCollections.observableArrayList(risultato)
        );
    }


    /**
     * @brief Cancella la ricerca e il filtro
     *        capienza delle aule.
     */
    @FXML
    private void handleAzzeraFiltriAule() {

        ricercaAule.clear();
        filtroCapienzaAule.setValue(null);
        aggiornaTabellaAule();
    }


    // ========================================
    // RICERCA E FILTRI - DOCENTI
    // ========================================

    /**
     * @brief Aggiorna la tabella Docenti
     *        applicando la ricerca testuale.
     *
     * @post La tabella mostra i docenti
     *       corrispondenti alla ricerca.
     */
    private void aggiornaTabellaDocenti() {

        if (gestoreDocenti == null || tabellaDocenti == null) {
            return;
        }

        String ricerca = ricercaDocenti.getText()
                .trim().toLowerCase();

        List<Docente> risultato = new ArrayList<>();

        for (Docente docente : gestoreDocenti.getElencoDocenti()) {

            boolean corrisponde = ricerca.isEmpty()
                    || (docente.getCognome() != null
                        && docente.getCognome().toLowerCase()
                            .contains(ricerca))
                    || (docente.getEmail() != null
                        && docente.getEmail().toLowerCase()
                            .contains(ricerca));

            if (corrisponde) {
                risultato.add(docente);
            }
        }

        tabellaDocenti.setItems(
            FXCollections.observableArrayList(risultato)
        );
    }


    /**
     * @brief Cancella la ricerca dei docenti.
     */
    @FXML
    private void handleAzzeraFiltriDocenti() {

        ricercaDocenti.clear();
        aggiornaTabellaDocenti();
    }


    // ========================================
    // INSERISCI AULA
    // ========================================

    /**
     * @brief Apre il modulo per inserire una nuova aula.
     *
     * @post Se i dati sono validi e l'inserimento
     *       riesce, la tabella viene aggiornata.
     */
    @FXML
    private void handleInserisciAula() {

        Dialog<ButtonType> finestra = new Dialog<>();

        finestra.setTitle("Inserisci Aula");
        finestra.setHeaderText(
            "Inserisci i dati della nuova aula"
        );

        // Campi da compilare

        TextField campoCodice = new TextField();
        TextField campoNome = new TextField();
        TextField campoEdificio = new TextField();
        TextField campoPiano = new TextField();
        TextField campoCapienza = new TextField();

        // Organizzazione della finestra

        GridPane griglia = new GridPane();

        griglia.setHgap(10);
        griglia.setVgap(10);
        griglia.setPadding(new Insets(15));

        griglia.addRow(
            0, new Label("Codice:"), campoCodice
        );

        griglia.addRow(
            1, new Label("Nome:"), campoNome
        );

        griglia.addRow(
            2, new Label("Edificio:"), campoEdificio
        );

        griglia.addRow(
            3, new Label("Piano:"), campoPiano
        );

        griglia.addRow(
            4, new Label("Capienza:"), campoCapienza
        );

        finestra.getDialogPane().setContent(griglia);

        // Pulsanti

        ButtonType tipoSalva = new ButtonType(
            "Salva",
            ButtonBar.ButtonData.OK_DONE
        );

        ButtonType tipoAnnulla = new ButtonType(
            "Annulla",
            ButtonBar.ButtonData.CANCEL_CLOSE
        );

        finestra.getDialogPane()
                .getButtonTypes()
                .addAll(tipoSalva, tipoAnnulla);

        Button pulsanteSalva = (Button) finestra
                .getDialogPane()
                .lookupButton(tipoSalva);

        // Controlli prima del salvataggio

        pulsanteSalva.addEventFilter(
            ActionEvent.ACTION,
            evento -> {

                String codice =
                    campoCodice.getText().trim();

                String nome =
                    campoNome.getText().trim();

                String edificio =
                    campoEdificio.getText().trim();

                // Campi obbligatori

                if (codice.isEmpty()
                        || nome.isEmpty()
                        || edificio.isEmpty()
                        || campoPiano.getText().trim().isEmpty()
                        || campoCapienza.getText().trim().isEmpty()) {

                    mostraAvvisoAula(
                        "Compila tutti i campi."
                    );

                    evento.consume();
                    return;
                }

                // Conversione dei numeri

                int piano;
                int capienza;

                try {

                    piano = Integer.parseInt(
                        campoPiano.getText().trim()
                    );

                    capienza = Integer.parseInt(
                        campoCapienza.getText().trim()
                    );

                } catch (NumberFormatException ex) {

                    mostraAvvisoAula(
                        "Piano e capienza devono essere numeri interi."
                    );

                    evento.consume();
                    return;
                }

                // Controllo capienza

                if (capienza <= 0) {

                    mostraAvvisoAula(
                        "La capienza deve essere maggiore di zero."
                    );

                    evento.consume();
                    return;
                }

                // Controllo gestore

                if (gestoreAule == null) {

                    mostraAvvisoAula(
                        "Il gestore delle aule non è ancora collegato. "
                        + "L'aula non è stata salvata."
                    );

                    evento.consume();
                    return;
                }

                // Inserimento dell'aula

                try {

                    Aula nuovaAula = new Aula(
                        codice,
                        nome,
                        edificio,
                        piano,
                        capienza
                    );

                    boolean inserita =
                        gestoreAule.inserisciAula(nuovaAula);

                    if (!inserita) {

                        mostraAvvisoAula(
                            "Inserimento non riuscito. "
                            + "Verifica che il codice non sia già presente "
                            + "e che l'archivio sia disponibile."
                        );

                        evento.consume();
                        return;
                    }

                    aggiornaTabellaAule();

                } catch (IllegalArgumentException ex) {

                    mostraAvvisoAula(
                        "Dati non validi: " + ex.getMessage()
                    );

                    evento.consume();
                }
            }
        );

        finestra.showAndWait();
    }


    // ========================================
    // MODIFICA AULA
    // ========================================

    /**
     * @brief Permette di modificare i dati
     *        dell'aula selezionata.
     *
     * @post Se la modifica riesce,
     *       la tabella viene aggiornata.
     */
    @FXML
    private void handleModificaAula() {

        Aula selezionata = tabellaAule.getSelectionModel()
                .getSelectedItem();

        if (selezionata == null) {

            mostraAvvisoAula(
                "Seleziona prima un'aula dalla tabella."
            );

            return;
        }

        Dialog<ButtonType> finestra = new Dialog<>();

        finestra.setTitle("Modifica Aula");
        finestra.setHeaderText(
            "Modifica i dati dell'aula selezionata"
        );

        // Il codice non può essere modificato

        TextField campoCodice = new TextField(
            selezionata.getCodice()
        );

        campoCodice.setEditable(false);

        // Campi precompilati

        TextField campoNome = new TextField(
            selezionata.getNome()
        );

        TextField campoEdificio = new TextField(
            selezionata.getEdificio()
        );

        TextField campoPiano = new TextField(
            String.valueOf(selezionata.getPiano())
        );

        TextField campoCapienza = new TextField(
            String.valueOf(selezionata.getCapienza())
        );

        GridPane griglia = new GridPane();

        griglia.setHgap(10);
        griglia.setVgap(10);
        griglia.setPadding(new Insets(15));

        griglia.addRow(
            0, new Label("Codice:"), campoCodice
        );

        griglia.addRow(
            1, new Label("Nome:"), campoNome
        );

        griglia.addRow(
            2, new Label("Edificio:"), campoEdificio
        );

        griglia.addRow(
            3, new Label("Piano:"), campoPiano
        );

        griglia.addRow(
            4, new Label("Capienza:"), campoCapienza
        );

        finestra.getDialogPane().setContent(griglia);

        ButtonType salva = new ButtonType(
            "Salva",
            ButtonBar.ButtonData.OK_DONE
        );

        ButtonType annulla = new ButtonType(
            "Annulla",
            ButtonBar.ButtonData.CANCEL_CLOSE
        );

        finestra.getDialogPane()
                .getButtonTypes()
                .addAll(salva, annulla);

        Button pulsanteSalva = (Button) finestra
                .getDialogPane()
                .lookupButton(salva);

        pulsanteSalva.addEventFilter(
            ActionEvent.ACTION,
            evento -> {

                String nome =
                    campoNome.getText().trim();

                String edificio =
                    campoEdificio.getText().trim();

                if (nome.isEmpty()
                        || edificio.isEmpty()
                        || campoPiano.getText().trim().isEmpty()
                        || campoCapienza.getText().trim().isEmpty()) {

                    mostraAvvisoAula(
                        "Compila tutti i campi."
                    );

                    evento.consume();
                    return;
                }

                int piano;
                int capienza;

                try {

                    piano = Integer.parseInt(
                        campoPiano.getText().trim()
                    );

                    capienza = Integer.parseInt(
                        campoCapienza.getText().trim()
                    );

                } catch (NumberFormatException ex) {

                    mostraAvvisoAula(
                        "Piano e capienza devono essere numeri interi."
                    );

                    evento.consume();
                    return;
                }

                if (capienza <= 0) {

                    mostraAvvisoAula(
                        "La capienza deve essere maggiore di zero."
                    );

                    evento.consume();
                    return;
                }

                if (gestoreAule == null) {

                    mostraAvvisoAula(
                        "Gestore delle aule non ancora collegato."
                    );

                    evento.consume();
                    return;
                }

                try {

                    Aula aggiornata = new Aula(
                        selezionata.getCodice(),
                        nome,
                        edificio,
                        piano,
                        capienza
                    );

                    boolean riuscita =
                        gestoreAule.modificaAula(
                            selezionata.getCodice(),
                            aggiornata
                        );

                    if (!riuscita) {

                        mostraAvvisoAula(
                            "Modifica non riuscita."
                        );

                        evento.consume();
                        return;
                    }

                    aggiornaTabellaAule();

                } catch (IllegalArgumentException ex) {

                    mostraAvvisoAula(
                        "Dati non validi: " + ex.getMessage()
                    );

                    evento.consume();
                }
            }
        );

        finestra.showAndWait();
    }


    // ========================================
    // ELIMINA AULA
    // ========================================

    /**
     * @brief Elimina l'aula selezionata solo se
     *        non presenta prenotazioni associate.
     *
     * @post Se l'eliminazione riesce,
     *       la tabella viene aggiornata.
     */
    @FXML
    private void handleEliminaAula() {

        Aula selezionata = tabellaAule.getSelectionModel()
                .getSelectedItem();

        if (selezionata == null) {

            mostraAvvisoAula(
                "Seleziona prima un'aula dalla tabella."
            );

            return;
        }

        if (gestoreAule == null
                || gestorePrenotazioni == null) {

            mostraAvvisoAula(
                "I gestori non sono ancora collegati. "
                + "Impossibile eliminare l'aula."
            );

            return;
        }

        // Controllo di tutte le prenotazioni,
        // comprese quelle passate.

        List<Prenotazione> prenotazioni =
            gestorePrenotazioni.getTutteLePrenotazioni();

        if (prenotazioni == null) {

            mostraAvvisoAula(
                "Impossibile verificare le prenotazioni."
            );

            return;
        }

        for (Prenotazione prenotazione : prenotazioni) {

            if (prenotazione.getAula() != null
                    && selezionata.getCodice().equalsIgnoreCase(
                        prenotazione.getAula().getCodice())) {

                mostraAvvisoAula(
                    "Non puoi eliminare quest'aula perché "
                    + "ha prenotazioni associate, anche passate."
                );

                return;
            }
        }

        // Conferma eliminazione

        Alert conferma = new Alert(
            Alert.AlertType.CONFIRMATION,
            "Vuoi eliminare l'aula "
                + selezionata.getCodice() + "?",
            ButtonType.YES,
            ButtonType.NO
        );

        conferma.setTitle("Elimina Aula");
        conferma.setHeaderText("Conferma eliminazione");

        if (conferma.showAndWait()
                .orElse(ButtonType.NO) != ButtonType.YES) {

            return;
        }

        boolean eliminata = gestoreAule.eliminaAula(
            selezionata.getCodice()
        );

        if (eliminata) {

            aggiornaTabellaAule();

        } else {

            mostraAvvisoAula(
                "Eliminazione non riuscita. "
                + "Verifica i dati e l'archivio."
            );
        }
    }


    // ========================================
    // INSERISCI DOCENTE
    // ========================================

    /**
     * @brief Apre il modulo per inserire
     *        un nuovo docente.
     *
     * @post Se l'inserimento riesce,
     *       aggiorna la tabella Docenti.
     */
    @FXML
    private void handleInserisciDocente() {

        Dialog<ButtonType> finestra = new Dialog<>();

        finestra.setTitle("Inserisci Docente");
        finestra.setHeaderText(
            "Inserisci i dati del docente"
        );

        TextField campoNome = new TextField();
        TextField campoCognome = new TextField();
        TextField campoEmail = new TextField();

        GridPane griglia = new GridPane();

        griglia.setHgap(10);
        griglia.setVgap(10);
        griglia.setPadding(new Insets(15));

        griglia.addRow(
            0, new Label("Nome:"), campoNome
        );

        griglia.addRow(
            1, new Label("Cognome:"), campoCognome
        );

        griglia.addRow(
            2, new Label("E-mail istituzionale:"), campoEmail
        );

        finestra.getDialogPane().setContent(griglia);

        ButtonType salva = new ButtonType(
            "Salva",
            ButtonBar.ButtonData.OK_DONE
        );

        ButtonType annulla = new ButtonType(
            "Annulla",
            ButtonBar.ButtonData.CANCEL_CLOSE
        );

        finestra.getDialogPane()
                .getButtonTypes()
                .addAll(salva, annulla);

        Button pulsanteSalva = (Button) finestra
                .getDialogPane()
                .lookupButton(salva);

        pulsanteSalva.addEventFilter(
            ActionEvent.ACTION,
            evento -> {

                String nome =
                    campoNome.getText().trim();

                String cognome =
                    campoCognome.getText().trim();

                String email =
                    campoEmail.getText().trim();

                if (nome.isEmpty()
                        || cognome.isEmpty()
                        || email.isEmpty()) {

                    mostraAvvisoAula(
                        "Compila tutti i campi del docente."
                    );

                    evento.consume();
                    return;
                }

                if (gestoreDocenti == null) {

                    mostraAvvisoAula(
                        "Il gestore dei docenti non è ancora collegato. "
                        + "Il docente non è stato salvato."
                    );

                    evento.consume();
                    return;
                }

                try {

                    Docente nuovoDocente = new Docente(
                        email,
                        nome,
                        cognome
                    );

                    boolean inserito =
                        gestoreDocenti.inserisciDocente(
                            nuovoDocente
                        );

                    if (!inserito) {

                        mostraAvvisoAula(
                            "Inserimento non riuscito. "
                            + "Controlla che l'e-mail non sia già registrata."
                        );

                        evento.consume();
                        return;
                    }

                    aggiornaTabellaDocenti();

                } catch (IllegalArgumentException ex) {

                    mostraAvvisoAula(
                        "Dati non validi: " + ex.getMessage()
                    );

                    evento.consume();
                }
            }
        );

        finestra.showAndWait();
    }


    // ========================================
    // MODIFICA DOCENTE
    // ========================================

    /**
     * @brief Modifica il docente selezionato.
     *
     * @post Se la modifica riesce,
     *       aggiorna la tabella.
     */
    @FXML
    private void handleModificaDocente() {

        Docente selezionato = tabellaDocenti
                .getSelectionModel()
                .getSelectedItem();

        if (selezionato == null) {

            mostraAvvisoDocente(
                "Seleziona prima un docente."
            );

            return;
        }

        if (gestoreDocenti == null
                || gestorePrenotazioni == null) {

            mostraAvvisoDocente(
                "I gestori non sono ancora collegati."
            );

            return;
        }

        // Protezione temporanea:
        // da rivedere quando sarà disponibile
        // l'aggiornamento dei riferimenti.

        if (!gestorePrenotazioni
                .getPrenotazioniPerDocente(selezionato)
                .isEmpty()) {

            mostraAvvisoDocente(
                "Il docente ha prenotazioni associate. "
                + "La modifica sarà disponibile dopo "
                + "l'aggiornamento dei collegamenti nel servizio."
            );

            return;
        }

        Dialog<ButtonType> finestra = new Dialog<>();

        finestra.setTitle("Modifica Docente");
        finestra.setHeaderText(
            "Modifica i dati del docente"
        );

        TextField campoNome = new TextField(
            selezionato.getNome()
        );

        TextField campoCognome = new TextField(
            selezionato.getCognome()
        );

        TextField campoEmail = new TextField(
            selezionato.getEmail()
        );

        GridPane griglia = new GridPane();

        griglia.setHgap(10);
        griglia.setVgap(10);
        griglia.setPadding(new Insets(15));

        griglia.addRow(
            0, new Label("Nome:"), campoNome
        );

        griglia.addRow(
            1, new Label("Cognome:"), campoCognome
        );

        griglia.addRow(
            2, new Label("E-mail istituzionale:"), campoEmail
        );

        finestra.getDialogPane().setContent(griglia);

        ButtonType salva = new ButtonType(
            "Salva",
            ButtonBar.ButtonData.OK_DONE
        );

        ButtonType annulla = new ButtonType(
            "Annulla",
            ButtonBar.ButtonData.CANCEL_CLOSE
        );

        finestra.getDialogPane()
                .getButtonTypes()
                .addAll(salva, annulla);

        Button pulsanteSalva = (Button) finestra
                .getDialogPane()
                .lookupButton(salva);

        pulsanteSalva.addEventFilter(
            ActionEvent.ACTION,
            evento -> {

                String nome =
                    campoNome.getText().trim();

                String cognome =
                    campoCognome.getText().trim();

                String email =
                    campoEmail.getText().trim();

                if (nome.isEmpty()
                        || cognome.isEmpty()
                        || email.isEmpty()) {

                    mostraAvvisoDocente(
                        "Compila tutti i campi."
                    );

                    evento.consume();
                    return;
                }

                Docente aggiornato = new Docente(
                    email,
                    nome,
                    cognome
                );

                boolean riuscita =
                    gestoreDocenti.modificaDocente(
                        selezionato.getEmail(),
                        aggiornato
                    );

                if (!riuscita) {

                    mostraAvvisoDocente(
                        "Modifica non riuscita. "
                        + "Controlla l'e-mail e il salvataggio."
                    );

                    evento.consume();
                    return;
                }

                aggiornaTabellaDocenti();
            }
        );

        finestra.showAndWait();
    }


    // ========================================
    // ELIMINA DOCENTE
    // ========================================

    /**
     * @brief Elimina il docente selezionato
     *        se non ha prenotazioni associate.
     *
     * @post Se l'eliminazione riesce,
     *       la tabella viene aggiornata.
     */
    @FXML
    private void handleEliminaDocente() {

        Docente selezionato = tabellaDocenti
                .getSelectionModel()
                .getSelectedItem();

        if (selezionato == null) {

            mostraAvvisoDocente(
                "Seleziona prima un docente."
            );

            return;
        }

        if (gestoreDocenti == null
                || gestorePrenotazioni == null) {

            mostraAvvisoDocente(
                "I gestori non sono ancora collegati."
            );

            return;
        }

        // Controllo delle prenotazioni associate,
        // comprese quelle passate.

        if (!gestorePrenotazioni
                .getPrenotazioniPerDocente(selezionato)
                .isEmpty()) {

            mostraAvvisoDocente(
                "Impossibile eliminare il docente: "
                + "esistono prenotazioni associate, anche passate."
            );

            return;
        }

        Alert conferma = new Alert(
            Alert.AlertType.CONFIRMATION,
            "Vuoi eliminare il docente "
                + selezionato.getNome() + " "
                + selezionato.getCognome() + "?",
            ButtonType.YES,
            ButtonType.NO
        );

        conferma.setTitle("Elimina Docente");
        conferma.setHeaderText("Conferma eliminazione");

        if (conferma.showAndWait()
                .orElse(ButtonType.NO) != ButtonType.YES) {

            return;
        }

        boolean eliminato =
            gestoreDocenti.eliminaDocente(
                selezionato.getEmail()
            );

        if (eliminato) {

            aggiornaTabellaDocenti();

        } else {

            mostraAvvisoDocente(
                "Eliminazione non riuscita."
            );
        }
    }


    // ========================================
    // MESSAGGI DI AVVISO
    // ========================================

    /**
     * @brief Mostra un avviso relativo alle aule.
     * @param messaggio Testo da visualizzare.
     */
    private void mostraAvvisoAula(String messaggio) {

        Alert avviso = new Alert(
            Alert.AlertType.WARNING
        );

        avviso.setTitle("Gestione Aule");
        avviso.setHeaderText(null);
        avviso.setContentText(messaggio);
        avviso.showAndWait();
    }


    /**
     * @brief Mostra un avviso relativo ai docenti.
     * @param messaggio Testo da visualizzare.
     */
    private void mostraAvvisoDocente(String messaggio) {

        Alert avviso = new Alert(
            Alert.AlertType.WARNING
        );

        avviso.setTitle("Gestione Docenti");
        avviso.setHeaderText(null);
        avviso.setContentText(messaggio);
        avviso.showAndWait();
    }


    // ========================================
    // METODI GENERICI GIÀ PRESENTI
    // ========================================

    /**
     * @brief Gestisce l'inserimento generico.
     *        Da completare.
     */
    @FXML
    private void handleInserisci() {
    }


    /**
     * @brief Gestisce la modifica generica.
     *        Da completare.
     */
    @FXML
    private void handleModifica() {
    }


    /**
     * @brief Gestisce l'eliminazione generica.
     *        Da completare.
     */
    @FXML
    private void handleElimina() {
    }

}
