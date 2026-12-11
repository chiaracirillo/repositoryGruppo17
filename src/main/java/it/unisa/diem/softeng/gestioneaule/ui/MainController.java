package it.unisa.diem.softeng.gestioneaule.ui;

import it.unisa.diem.softeng.gestioneaule.model.Aula;
import it.unisa.diem.softeng.gestioneaule.model.Docente;
import it.unisa.diem.softeng.gestioneaule.model.Prenotazione;
import it.unisa.diem.softeng.gestioneaule.model.TipoAttivita;
import it.unisa.diem.softeng.gestioneaule.service.GestoreAule;
import it.unisa.diem.softeng.gestioneaule.service.GestoreDocenti;
import it.unisa.diem.softeng.gestioneaule.service.GestorePrenotazioni;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
/**
 * 
 * author @chiar
 * 
 */

/**
 * @brief Controller principale dell'interfaccia grafica JavaFX per la gestione
 *        di aule, docenti e prenotazioni.
 */
public class MainController {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");

    //Componenti Aule 
    @FXML private TableView<Aula> tabellaAule;
    @FXML private TextField ricercaAule;
    @FXML private ComboBox<String> filtroCapienzaAule;
    @FXML private TableColumn<Aula, String> colonnaCodiceAule;
    @FXML private TableColumn<Aula, String> colonnaNomeAule;
    @FXML private TableColumn<Aula, String> colonnaEdificioAule;
    @FXML private TableColumn<Aula, Integer> colonnaPianoAule;
    @FXML private TableColumn<Aula, Integer> colonnaCapienzaAule;

    //Componenti Docenti
    @FXML private TextField ricercaDocenti;
    @FXML private TableView<Docente> tabellaDocenti;
    @FXML private TableColumn<Docente, String> colonnaCognomeDocenti;
    @FXML private TableColumn<Docente, String> colonnaNomeDocenti;
    @FXML private TableColumn<Docente, String> colonnaEmailDocenti;

    //Componenti Prenotazioni
    @FXML private ComboBox<Aula> filtroAulaPrenotazioni;
    @FXML private ComboBox<Docente> filtroDocentePrenotazioni;
    @FXML private TableView<Prenotazione> tabellaPrenotazioni;
    @FXML private TableColumn<Prenotazione, String> colonnaDataPrenotazioni;
    @FXML private TableColumn<Prenotazione, String> colonnaOrarioPrenotazioni;
    @FXML private TableColumn<Prenotazione, String> colonnaAulaPrenotazioni;
    @FXML private TableColumn<Prenotazione, String> colonnaDocentePrenotazioni;
    @FXML private TableColumn<Prenotazione, String> colonnaTipoPrenotazioni;
    @FXML private TableColumn<Prenotazione, String> colonnaDenominazionePrenotazioni;

    //Gestori
    private GestoreAule gestoreAule;
    private GestoreDocenti gestoreDocenti;
    private GestorePrenotazioni gestorePrenotazioni;
    private boolean aggiornamentoFiltriInCorso = false;
    /**
     * @brief Configura colonne, filtri e listener grafici al caricamento dell'FXML.
     */
    @FXML
    public void initialize() {
        // Tabella Aule
        colonnaCodiceAule.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colonnaNomeAule.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colonnaEdificioAule.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colonnaPianoAule.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colonnaCapienzaAule.setCellValueFactory(new PropertyValueFactory<>("capienza"));

        filtroCapienzaAule.setEditable(true);
        filtroCapienzaAule.getItems().setAll("20", "50", "100", "150", "200");
        ricercaAule.textProperty().addListener((obs, vecchio, nuovo) -> aggiornaTabellaAule());
        filtroCapienzaAule.valueProperty().addListener((obs, vecchio, nuovo) -> aggiornaTabellaAule());
        filtroCapienzaAule.getEditor().textProperty().addListener((obs, vecchio, nuovo) -> aggiornaTabellaAule());

        // Tabella Docenti
        colonnaCognomeDocenti.setCellValueFactory(new PropertyValueFactory<>("cognome"));
        colonnaNomeDocenti.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colonnaEmailDocenti.setCellValueFactory(new PropertyValueFactory<>("email"));
        ricercaDocenti.textProperty().addListener((obs, vecchio, nuovo) -> aggiornaTabellaDocenti());

        // Tabella Prenotazioni
        colonnaDataPrenotazioni.setCellValueFactory(cellData -> {
            Prenotazione p = cellData.getValue();
            String testo = (p != null && p.getInizio() != null) ? p.getInizio().toLocalDate().format(FORMATO_DATA) : "";
            return new SimpleStringProperty(testo);
        });
        colonnaOrarioPrenotazioni.setCellValueFactory(cellData -> {
            Prenotazione p = cellData.getValue();
            String testo = (p != null && p.getInizio() != null && p.getFine() != null)
                    ? p.getInizio().toLocalTime().format(FORMATO_ORA) + " - "
                      + p.getFine().toLocalTime().format(FORMATO_ORA)
                    : "";
            return new SimpleStringProperty(testo);
        });
        colonnaAulaPrenotazioni.setCellValueFactory(cellData -> {
            Prenotazione p = cellData.getValue();
            String testo = (p != null && p.getAula() != null)
                    ? formattaAula(p.getAula()) : "";
            return new SimpleStringProperty(testo);
        });
        colonnaDocentePrenotazioni.setCellValueFactory(cellData -> {
            Prenotazione p = cellData.getValue();
            String testo = (p != null && p.getDocenteResponsabile() != null)
                    ? p.getDocenteResponsabile().getCognome() + " " + p.getDocenteResponsabile().getNome()
                    : "";
            return new SimpleStringProperty(testo);
        });
        colonnaTipoPrenotazioni.setCellValueFactory(cellData -> {
            Prenotazione p = cellData.getValue();
            if (p == null || p.getTipoAttivita() == null) {
                return new SimpleStringProperty("");
            }
            String testo = p.getTipoAttivita().name();
            if (p.isRicorrenzaSettimanale()) {
                testo += " (Ricorrente)";
            }
            return new SimpleStringProperty(testo);
        });
        colonnaDenominazionePrenotazioni.setCellValueFactory(
                new PropertyValueFactory<>("denominazioneAttivita"));

        configuraComboAula(filtroAulaPrenotazioni, "Tutte");
        configuraComboDocente(filtroDocentePrenotazioni, "Tutti");

        filtroAulaPrenotazioni.valueProperty().addListener((obs, vecchio, nuovo) -> {
            if (!aggiornamentoFiltriInCorso) {
                aggiornaTabellaPrenotazioni();
            }
        });
        filtroDocentePrenotazioni.valueProperty().addListener((obs, vecchio, nuovo) -> {
            if (!aggiornamentoFiltriInCorso) {
                aggiornaTabellaPrenotazioni();
            }
        });
    }

    /**
     * @brief Collega i gestori applicativi al controller e popola le tabelle iniziali.
     * @param gestoreAule Gestore delle aule.
     * @param gestoreDocenti Gestore dei docenti.
     * @param gestorePrenotazioni Gestore delle prenotazioni.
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
        aggiornaFiltriPrenotazioni();
        aggiornaTabellaPrenotazioni();
    }


    // RICERCA E FILTRI - AULE

    private void aggiornaTabellaAule() {
        if (gestoreAule == null || tabellaAule == null) {
            return;
        }

        List<Aula> tutte = gestoreAule.getElencoAule();
        String ricerca = ricercaAule.getText() == null ? "" : ricercaAule.getText().trim().toLowerCase();
        String testoCapienza = filtroCapienzaAule.getEditor().getText() == null
                ? "" : filtroCapienzaAule.getEditor().getText().trim();

        Integer capienzaMinima = null;
        if (!testoCapienza.isEmpty() && !testoCapienza.equalsIgnoreCase("tutte")) {
            try {
                int valore = Integer.parseInt(testoCapienza);
                if (valore <= 0) {
                    tabellaAule.setItems(FXCollections.observableArrayList());
                    tabellaAule.setPlaceholder(new Label(
                            "Inserisci un numero intero positivo per la capienza minima."));
                    return;
                }
                capienzaMinima = valore;
            } catch (NumberFormatException ex) {
                tabellaAule.setItems(FXCollections.observableArrayList());
                tabellaAule.setPlaceholder(new Label(
                        "Valore di capienza non valido: inserisci un numero intero positivo."));
                return;
            }
        }

        List<Aula> risultato = new ArrayList<>();
        for (Aula aula : tutte) {
            boolean testoValido = ricerca.isEmpty()
                    || (aula.getNome() != null && aula.getNome().toLowerCase().contains(ricerca))
                    || (aula.getCodice() != null && aula.getCodice().toLowerCase().contains(ricerca));
            boolean capienzaValida = capienzaMinima == null || aula.getCapienza() >= capienzaMinima;

            if (testoValido && capienzaValida) {
                risultato.add(aula);
            }
        }

        tabellaAule.setItems(FXCollections.observableArrayList(risultato));
        if (tutte.isEmpty()) {
            tabellaAule.setPlaceholder(new Label("Nessuna aula presente in archivio."));
        } else {
            tabellaAule.setPlaceholder(new Label("Nessuna aula corrisponde ai criteri di ricerca."));
        }
    }

    /**
     * @brief Azzera i filtri della sezione Aule.
     */
    @FXML
    private void handleAzzeraFiltriAule() {
        ricercaAule.clear();
        filtroCapienzaAule.setValue(null);
        filtroCapienzaAule.getEditor().clear();
        aggiornaTabellaAule();
    }


    // RICERCA E FILTRI - DOCENTI


    private void aggiornaTabellaDocenti() {
        if (gestoreDocenti == null || tabellaDocenti == null) {
            return;
        }

        List<Docente> tutti = gestoreDocenti.getElencoDocenti();
        String ricerca = ricercaDocenti.getText() == null ? "" : ricercaDocenti.getText().trim().toLowerCase();

        List<Docente> risultato = new ArrayList<>();
        for (Docente docente : tutti) {
            boolean corrisponde = ricerca.isEmpty()
                    || (docente.getCognome() != null && docente.getCognome().toLowerCase().contains(ricerca))
                    || (docente.getEmail() != null && docente.getEmail().toLowerCase().contains(ricerca));
            if (corrisponde) {
                risultato.add(docente);
            }
        }

        tabellaDocenti.setItems(FXCollections.observableArrayList(risultato));
        if (tutti.isEmpty()) {
            tabellaDocenti.setPlaceholder(new Label("Nessun docente presente in archivio."));
        } else {
            tabellaDocenti.setPlaceholder(new Label("Nessun docente corrisponde ai criteri di ricerca."));
        }
    }

    /**
     * @brief Azzera il campo di ricerca della sezione Docenti.
     */
    @FXML
    private void handleAzzeraFiltriDocenti() {
        ricercaDocenti.clear();
        aggiornaTabellaDocenti();
    }


    // GESTIONE AULE (INSERISCI, MODIFICA, ELIMINA)


    /**
     * @brief Apre il modulo di inserimento di una nuova aula.
     */
    @FXML
    private void handleInserisciAula() {
        Dialog<ButtonType> finestra = new Dialog<>();
        finestra.setTitle("Inserisci Aula");
        finestra.setHeaderText("Inserisci i dati della nuova aula");

        TextField campoCodice = new TextField();
        TextField campoNome = new TextField();
        TextField campoEdificio = new TextField();
        TextField campoPiano = new TextField();
        TextField campoCapienza = new TextField();

        GridPane griglia = creaGrigliaModulo();
        griglia.addRow(0, new Label("Codice:"), campoCodice);
        griglia.addRow(1, new Label("Nome:"), campoNome);
        griglia.addRow(2, new Label("Edificio:"), campoEdificio);
        griglia.addRow(3, new Label("Piano:"), campoPiano);
        griglia.addRow(4, new Label("Capienza:"), campoCapienza);
        finestra.getDialogPane().setContent(griglia);

        ButtonType tipoSalva = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        ButtonType tipoAnnulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        finestra.getDialogPane().getButtonTypes().addAll(tipoSalva, tipoAnnulla);

        Button pulsanteSalva = (Button) finestra.getDialogPane().lookupButton(tipoSalva);
        pulsanteSalva.addEventFilter(ActionEvent.ACTION, evento -> {
            String codice = campoCodice.getText().trim();
            String nome = campoNome.getText().trim();
            String edificio = campoEdificio.getText().trim();

            if (codice.isEmpty() || nome.isEmpty() || edificio.isEmpty()
                    || campoPiano.getText().trim().isEmpty()
                    || campoCapienza.getText().trim().isEmpty()) {
                mostraAvvisoAula("Compila tutti i campi obbligatori.");
                evento.consume();
                return;
            }

            int piano;
            int capienza;
            try {
                piano = Integer.parseInt(campoPiano.getText().trim());
                capienza = Integer.parseInt(campoCapienza.getText().trim());
            } catch (NumberFormatException ex) {
                mostraAvvisoAula("Piano e capienza devono essere numeri interi.");
                evento.consume();
                return;
            }

            if (capienza <= 0) {
                mostraAvvisoAula("La capienza deve essere maggiore di zero.");
                evento.consume();
                return;
            }

            if (gestoreAule == null) {
                mostraAvvisoAula("Il gestore delle aule non è collegato.");
                evento.consume();
                return;
            }

            try {
                Aula nuovaAula = new Aula(codice, nome, edificio, piano, capienza);
                if (!gestoreAule.inserisciAula(nuovaAula)) {
                    mostraAvvisoAula("Inserimento non riuscito. Verifica che il codice non sia già presente e che l'archivio sia disponibile.");
                    evento.consume();
                    return;
                }
                aggiornaTabellaAule();
                aggiornaFiltriPrenotazioni();
                mostraConferma("Gestione Aule", "Aula " + codice + " inserita correttamente.");
            } catch (IllegalArgumentException ex) {
                mostraAvvisoAula("Dati non validi: " + ex.getMessage());
                evento.consume();
            }
        });

        finestra.showAndWait();
    }

    /**
     * @brief Apre il modulo di modifica per l'aula selezionata.
     */
    @FXML
    private void handleModificaAula() {
        Aula selezionata = tabellaAule.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraAvvisoAula("Seleziona prima un'aula dalla tabella.");
            return;
        }

        Dialog<ButtonType> finestra = new Dialog<>();
        finestra.setTitle("Modifica Aula");
        finestra.setHeaderText("Modifica i dati dell'aula selezionata");

        TextField campoCodice = new TextField(selezionata.getCodice());
        campoCodice.setDisable(true);
        TextField campoNome = new TextField(selezionata.getNome());
        TextField campoEdificio = new TextField(selezionata.getEdificio());
        TextField campoPiano = new TextField(String.valueOf(selezionata.getPiano()));
        TextField campoCapienza = new TextField(String.valueOf(selezionata.getCapienza()));

        GridPane griglia = creaGrigliaModulo();
        griglia.addRow(0, new Label("Codice:"), campoCodice);
        griglia.addRow(1, new Label("Nome:"), campoNome);
        griglia.addRow(2, new Label("Edificio:"), campoEdificio);
        griglia.addRow(3, new Label("Piano:"), campoPiano);
        griglia.addRow(4, new Label("Capienza:"), campoCapienza);
        finestra.getDialogPane().setContent(griglia);

        ButtonType salva = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        ButtonType annulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        finestra.getDialogPane().getButtonTypes().addAll(salva, annulla);

        Button pulsanteSalva = (Button) finestra.getDialogPane().lookupButton(salva);
        pulsanteSalva.addEventFilter(ActionEvent.ACTION, evento -> {
            String nome = campoNome.getText().trim();
            String edificio = campoEdificio.getText().trim();

            if (nome.isEmpty() || edificio.isEmpty()
                    || campoPiano.getText().trim().isEmpty()
                    || campoCapienza.getText().trim().isEmpty()) {
                mostraAvvisoAula("Compila tutti i campi obbligatori.");
                evento.consume();
                return;
            }

            int piano;
            int capienza;
            try {
                piano = Integer.parseInt(campoPiano.getText().trim());
                capienza = Integer.parseInt(campoCapienza.getText().trim());
            } catch (NumberFormatException ex) {
                mostraAvvisoAula("Piano e capienza devono essere numeri interi.");
                evento.consume();
                return;
            }

            if (capienza <= 0) {
                mostraAvvisoAula("La capienza deve essere maggiore di zero.");
                evento.consume();
                return;
            }

            if (gestoreAule == null) {
                mostraAvvisoAula("Gestore delle aule non collegato.");
                evento.consume();
                return;
            }

            try {
                Aula aggiornata = new Aula(selezionata.getCodice(), nome, edificio, piano, capienza);
                if (!gestoreAule.modificaAula(selezionata.getCodice(), aggiornata)) {
                    mostraAvvisoAula("Modifica non riuscita. Verifica i dati e la disponibilità dell'archivio.");
                    evento.consume();
                    return;
                }
                aggiornaTabellaAule();
                aggiornaFiltriPrenotazioni();
                aggiornaTabellaPrenotazioni();
                mostraConferma("Gestione Aule", "Aula " + selezionata.getCodice() + " aggiornata correttamente.");
            } catch (IllegalArgumentException ex) {
                mostraAvvisoAula("Dati non validi: " + ex.getMessage());
                evento.consume();
            }
        });

        finestra.showAndWait();
    }

    /**
     * @brief Elimina l'aula selezionata previa conferma e assenza di prenotazioni associate.
     */
    @FXML
    private void handleEliminaAula() {
        Aula selezionata = tabellaAule.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraAvvisoAula("Seleziona prima un'aula dalla tabella.");
            return;
        }
        if (gestoreAule == null || gestorePrenotazioni == null) {
            mostraAvvisoAula("I gestori non sono ancora collegati.");
            return;
        }

        if (!gestorePrenotazioni.getPrenotazioniPerAula(selezionata).isEmpty()) {
            mostraAvvisoAula("Non puoi eliminare quest'aula perché ha prenotazioni associate (anche passate).");
            return;
        }

        if (!richiediConferma("Elimina Aula", "Vuoi eliminare definitivamente l'aula " + selezionata.getCodice() + "?")) {
            return;
        }

        if (gestoreAule.eliminaAula(selezionata.getCodice())) {
            aggiornaTabellaAule();
            aggiornaFiltriPrenotazioni();
            mostraConferma("Gestione Aule", "Aula " + selezionata.getCodice() + " eliminata correttamente.");
        } else {
            mostraAvvisoAula("Eliminazione non riuscita. Verifica i dati e l'archivio.");
        }
    }

    // GESTIONE DOCENTI (INSERISCI, MODIFICA, ELIMINA)


    /**
     * @brief Apre il modulo di inserimento di un nuovo docente.
     */
    @FXML
    private void handleInserisciDocente() {
        Dialog<ButtonType> finestra = new Dialog<>();
        finestra.setTitle("Inserisci Docente");
        finestra.setHeaderText("Inserisci i dati del nuovo docente");

        TextField campoNome = new TextField();
        TextField campoCognome = new TextField();
        TextField campoEmail = new TextField();

        GridPane griglia = creaGrigliaModulo();
        griglia.addRow(0, new Label("Nome:"), campoNome);
        griglia.addRow(1, new Label("Cognome:"), campoCognome);
        griglia.addRow(2, new Label("E-mail istituzionale:"), campoEmail);
        finestra.getDialogPane().setContent(griglia);

        ButtonType salva = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        ButtonType annulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        finestra.getDialogPane().getButtonTypes().addAll(salva, annulla);

        Button pulsanteSalva = (Button) finestra.getDialogPane().lookupButton(salva);
        pulsanteSalva.addEventFilter(ActionEvent.ACTION, evento -> {
            String nome = campoNome.getText().trim();
            String cognome = campoCognome.getText().trim();
            String email = campoEmail.getText().trim();

            if (nome.isEmpty() || cognome.isEmpty() || email.isEmpty()) {
                mostraAvvisoDocente("Compila tutti i campi obbligatori del docente.");
                evento.consume();
                return;
            }
            if (gestoreDocenti == null) {
                mostraAvvisoDocente("Il gestore dei docenti non è collegato.");
                evento.consume();
                return;
            }

            try {
                Docente nuovoDocente = new Docente(email, nome, cognome);
                if (!gestoreDocenti.inserisciDocente(nuovoDocente)) {
                    mostraAvvisoDocente("Inserimento non riuscito. Controlla il formato dell'e-mail e che non sia già registrata.");
                    evento.consume();
                    return;
                }
                aggiornaTabellaDocenti();
                aggiornaFiltriPrenotazioni();
                mostraConferma("Gestione Docenti", "Docente " + nome + " " + cognome + " inserito correttamente.");
            } catch (IllegalArgumentException ex) {
                mostraAvvisoDocente("Dati non validi: " + ex.getMessage());
                evento.consume();
            }
        });

        finestra.showAndWait();
    }

    /**
     * @brief Apre il modulo di modifica per il docente selezionato.
     */
    @FXML
    private void handleModificaDocente() {
        Docente selezionato = tabellaDocenti.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            mostraAvvisoDocente("Seleziona prima un docente dalla tabella.");
            return;
        }
        if (gestoreDocenti == null || gestorePrenotazioni == null) {
            mostraAvvisoDocente("I gestori non sono ancora collegati.");
            return;
        }

        // Protezione temporanea: sarà rimossa dopo l'aggiornamento di GestoreDocenti
        // che propagherà automaticamente i riferimenti alle prenotazioni associate.
        if (!gestorePrenotazioni.getPrenotazioniPerDocente(selezionato).isEmpty()) {
            mostraAvvisoDocente(
                    "Il docente ha prenotazioni associate. "
                    + "La modifica sarà disponibile dopo l'aggiornamento dei collegamenti nel servizio.");
            return;
        }

        Dialog<ButtonType> finestra = new Dialog<>();
        finestra.setTitle("Modifica Docente");
        finestra.setHeaderText("Modifica i dati del docente selezionato");

        TextField campoNome = new TextField(selezionato.getNome());
        TextField campoCognome = new TextField(selezionato.getCognome());
        TextField campoEmail = new TextField(selezionato.getEmail());

        GridPane griglia = creaGrigliaModulo();
        griglia.addRow(0, new Label("Nome:"), campoNome);
        griglia.addRow(1, new Label("Cognome:"), campoCognome);
        griglia.addRow(2, new Label("E-mail istituzionale:"), campoEmail);
        finestra.getDialogPane().setContent(griglia);

        ButtonType salva = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        ButtonType annulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        finestra.getDialogPane().getButtonTypes().addAll(salva, annulla);

        Button pulsanteSalva = (Button) finestra.getDialogPane().lookupButton(salva);
        pulsanteSalva.addEventFilter(ActionEvent.ACTION, evento -> {
            String nome = campoNome.getText().trim();
            String cognome = campoCognome.getText().trim();
            String email = campoEmail.getText().trim();

            if (nome.isEmpty() || cognome.isEmpty() || email.isEmpty()) {
                mostraAvvisoDocente("Compila tutti i campi obbligatori.");
                evento.consume();
                return;
            }

            Docente aggiornato = new Docente(email, nome, cognome);
            if (!gestoreDocenti.modificaDocente(selezionato.getEmail(), aggiornato)) {
                mostraAvvisoDocente("Modifica non riuscita. Controlla il formato e l'univocità dell'e-mail.");
                evento.consume();
                return;
            }
            aggiornaTabellaDocenti();
            aggiornaFiltriPrenotazioni();
            aggiornaTabellaPrenotazioni();
            mostraConferma("Gestione Docenti", "Dati del docente aggiornati correttamente.");
        });

        finestra.showAndWait();
    }

    /**
     * @brief Elimina il docente selezionato previa conferma e assenza di prenotazioni associate.
     */
    @FXML
    private void handleEliminaDocente() {
        Docente selezionato = tabellaDocenti.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            mostraAvvisoDocente("Seleziona prima un docente dalla tabella.");
            return;
        }
        if (gestoreDocenti == null || gestorePrenotazioni == null) {
            mostraAvvisoDocente("I gestori non sono ancora collegati.");
            return;
        }

        if (!gestorePrenotazioni.getPrenotazioniPerDocente(selezionato).isEmpty()) {
            mostraAvvisoDocente("Impossibile eliminare il docente: esistono prenotazioni associate (anche passate).");
            return;
        }

        if (!richiediConferma("Elimina Docente",
                "Vuoi eliminare definitivamente il docente " + selezionato.getNome() + " " + selezionato.getCognome() + "?")) {
            return;
        }

        if (gestoreDocenti.eliminaDocente(selezionato.getEmail())) {
            aggiornaTabellaDocenti();
            aggiornaFiltriPrenotazioni();
            mostraConferma("Gestione Docenti", "Docente eliminato correttamente.");
        } else {
            mostraAvvisoDocente("Eliminazione non riuscita.");
        }
    }


    // GESTIONE PRENOTAZIONI
  

    /**
     * @brief Aggiorna i menu a tendina di filtro Aula e Docente nella scheda Prenotazioni.
     */
    private void aggiornaFiltriPrenotazioni() {
        if (filtroAulaPrenotazioni == null || filtroDocentePrenotazioni == null) {
            return;
        }

        aggiornamentoFiltriInCorso = true;
        try {
            Aula aulaSelezionata = filtroAulaPrenotazioni.getValue();
            Docente docenteSelezionato = filtroDocentePrenotazioni.getValue();

            List<Aula> opzioniAule = new ArrayList<>();
            opzioniAule.add(null);
            if (gestoreAule != null) {
                opzioniAule.addAll(gestoreAule.getElencoAule());
            }
            filtroAulaPrenotazioni.setItems(FXCollections.observableArrayList(opzioniAule));
            filtroAulaPrenotazioni.setValue(trovaAulaEquivalente(opzioniAule, aulaSelezionata));

            List<Docente> opzioniDocenti = new ArrayList<>();
            opzioniDocenti.add(null);
            if (gestoreDocenti != null) {
                opzioniDocenti.addAll(gestoreDocenti.getElencoDocenti());
            }
            filtroDocentePrenotazioni.setItems(FXCollections.observableArrayList(opzioniDocenti));
            filtroDocentePrenotazioni.setValue(trovaDocenteEquivalente(opzioniDocenti, docenteSelezionato));
        } finally {
            aggiornamentoFiltriInCorso = false;
        }
    }

    /**
     * @brief Aggiorna la tabella delle prenotazioni in ordine cronologico applicando i filtri selezionati.
     */
    private void aggiornaTabellaPrenotazioni() {
        if (gestorePrenotazioni == null || tabellaPrenotazioni == null) {
            return;
        }

        Aula aulaFiltro = filtroAulaPrenotazioni.getValue();
        Docente docenteFiltro = filtroDocentePrenotazioni.getValue();

        List<Prenotazione> tutte = gestorePrenotazioni.getTutteLePrenotazioni();
        List<Prenotazione> filtrate;

        if (aulaFiltro != null && docenteFiltro != null) {
            filtrate = new ArrayList<>();
            for (Prenotazione p : gestorePrenotazioni.getPrenotazioniPerAula(aulaFiltro)) {
                if (p.getDocenteResponsabile() != null
                        && p.getDocenteResponsabile().getEmail().equalsIgnoreCase(docenteFiltro.getEmail())) {
                    filtrate.add(p);
                }
            }
        } else if (aulaFiltro != null) {
            filtrate = gestorePrenotazioni.getPrenotazioniPerAula(aulaFiltro);
        } else if (docenteFiltro != null) {
            filtrate = gestorePrenotazioni.getPrenotazioniPerDocente(docenteFiltro);
        } else {
            filtrate = tutte;
        }

        tabellaPrenotazioni.setItems(FXCollections.observableArrayList(filtrate));
        if (tutte.isEmpty()) {
            tabellaPrenotazioni.setPlaceholder(new Label("Nessuna prenotazione registrata in archivio."));
        } else {
            tabellaPrenotazioni.setPlaceholder(new Label("Nessuna prenotazione corrisponde ai filtri selezionati."));
        }
    }

    /**
     * @brief Azzera i filtri della sezione Prenotazioni.
     */
    @FXML
    private void handleAzzeraFiltriPrenotazioni() {
        aggiornamentoFiltriInCorso = true;
        try {
            filtroAulaPrenotazioni.setValue(null);
            filtroDocentePrenotazioni.setValue(null);
        } finally {
            aggiornamentoFiltriInCorso = false;
        }
        aggiornaTabellaPrenotazioni();
    }

    /**
     * @brief Apre la finestra per verificare le aule libere in una data e fascia oraria.
     */
    @FXML
    private void handleVerificaDisponibilita() {
        if (gestoreAule == null || gestorePrenotazioni == null) {
            mostraAvvisoPrenotazione("I gestori non sono ancora collegati.");
            return;
        }

        Dialog<ButtonType> finestra = new Dialog<>();
        finestra.setTitle("Verifica Disponibilità Aule");
        finestra.setHeaderText("Indica data e fascia oraria per visualizzare le aule libere");

        DatePicker campoData = new DatePicker(LocalDate.now());
        TextField campoOraInizio = new TextField("09:00");
        campoOraInizio.setPromptText("HH:mm");
        TextField campoOraFine = new TextField("11:00");
        campoOraFine.setPromptText("HH:mm");
        Button btnCerca = new Button("Cerca Aule Libere");

        TableView<Aula> tabellaLibere = new TableView<>();
        tabellaLibere.setPrefHeight(220);
        tabellaLibere.setPrefWidth(520);
        tabellaLibere.setPlaceholder(new Label("Imposta data e orario, poi clicca su 'Cerca Aule Libere'."));

        TableColumn<Aula, String> colCod = new TableColumn<>("Codice");
        colCod.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colCod.setPrefWidth(90);

        TableColumn<Aula, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colNome.setPrefWidth(170);

        TableColumn<Aula, String> colEdificio = new TableColumn<>("Edificio");
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colEdificio.setPrefWidth(150);

        TableColumn<Aula, Integer> colCapienza = new TableColumn<>("Capienza");
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));
        colCapienza.setPrefWidth(95);

        tabellaLibere.getColumns().addAll(colCod, colNome, colEdificio, colCapienza);

        btnCerca.setOnAction(evento -> {
            LocalDate data = campoData.getValue();
            if (data == null) {
                mostraAvvisoPrenotazione("Seleziona una data valida.");
                return;
            }
            LocalTime oraInizio = parseOrario(campoOraInizio.getText());
            LocalTime oraFine = parseOrario(campoOraFine.getText());
            if (oraInizio == null || oraFine == null) {
                mostraAvvisoPrenotazione("Inserisci gli orari nel formato HH:mm (es. 09:00 e 11:30).");
                return;
            }
            if (!oraInizio.isBefore(oraFine)) {
                mostraAvvisoPrenotazione("L'ora di inizio deve precedere l'ora di fine.");
                return;
            }

            List<Aula> tutte = gestoreAule.getElencoAule();
            if (tutte.isEmpty()) {
                tabellaLibere.setItems(FXCollections.observableArrayList());
                tabellaLibere.setPlaceholder(new Label("Nessuna aula registrata in archivio."));
                return;
            }

            List<Aula> libere = gestorePrenotazioni.cercaAuleLibere(tutte, data, oraInizio, oraFine);
            tabellaLibere.setItems(FXCollections.observableArrayList(libere));
            if (libere.isEmpty()) {
                tabellaLibere.setPlaceholder(new Label(
                        "Nessuna aula libera il " + data.format(FORMATO_DATA)
                        + " dalle " + oraInizio.format(FORMATO_ORA)
                        + " alle " + oraFine.format(FORMATO_ORA) + "."));
            }
        });

        GridPane griglia = creaGrigliaModulo();
        griglia.addRow(0, new Label("Data:"), campoData);
        griglia.addRow(1, new Label("Ora inizio (HH:mm):"), campoOraInizio);
        griglia.addRow(2, new Label("Ora fine (HH:mm):"), campoOraFine);
        griglia.add(btnCerca, 1, 3);

        VBox contenitore = new VBox(12, griglia, tabellaLibere);
        contenitore.setPadding(new Insets(10));
        VBox.setVgrow(tabellaLibere, Priority.ALWAYS);

        finestra.getDialogPane().setContent(contenitore);
        finestra.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        finestra.showAndWait();
    }

    /**
     * @brief Apre il modulo per inserire una nuova prenotazione singola o ricorrente settimanale.
     */
    @FXML
    private void handleNuovaPrenotazione() {
        if (gestoreAule == null || gestoreDocenti == null || gestorePrenotazioni == null) {
            mostraAvvisoPrenotazione("I gestori non sono ancora collegati.");
            return;
        }

        List<Aula> aule = gestoreAule.getElencoAule();
        List<Docente> docenti = gestoreDocenti.getElencoDocenti();
        if (aule.isEmpty()) {
            mostraAvvisoPrenotazione("Inserisci almeno un'aula prima di creare una prenotazione.");
            return;
        }
        if (docenti.isEmpty()) {
            mostraAvvisoPrenotazione("Inserisci almeno un docente prima di creare una prenotazione.");
            return;
        }

        Dialog<ButtonType> finestra = new Dialog<>();
        finestra.setTitle("Nuova Prenotazione");
        finestra.setHeaderText("Inserisci i dati della prenotazione");

        ComboBox<Aula> campoAula = new ComboBox<>(FXCollections.observableArrayList(aule));
        configuraComboAula(campoAula, "Seleziona aula...");
        campoAula.setPrefWidth(260);

        ComboBox<Docente> campoDocente = new ComboBox<>(FXCollections.observableArrayList(docenti));
        configuraComboDocente(campoDocente, "Seleziona docente...");
        campoDocente.setPrefWidth(260);

        ComboBox<TipoAttivita> campoTipo = new ComboBox<>(
                FXCollections.observableArrayList(TipoAttivita.values()));
        campoTipo.setValue(TipoAttivita.LEZIONE);
        campoTipo.setPrefWidth(260);

        TextField campoDenominazione = new TextField();
        campoDenominazione.setPromptText("Es. Ingegneria del Software");

        DatePicker campoData = new DatePicker(LocalDate.now());
        TextField campoOraInizio = new TextField();
        campoOraInizio.setPromptText("HH:mm (es. 09:00)");
        TextField campoOraFine = new TextField();
        campoOraFine.setPromptText("HH:mm (es. 11:00)");

        CheckBox checkRicorrente = new CheckBox("Ricorrenza settimanale");
        DatePicker campoFineRicorrenza = new DatePicker();
        campoFineRicorrenza.setDisable(true);
        checkRicorrente.selectedProperty().addListener((obs, vecchio, selezionato) -> {
            campoFineRicorrenza.setDisable(!selezionato);
            if (!selezionato) {
                campoFineRicorrenza.setValue(null);
            }
        });

        GridPane griglia = creaGrigliaModulo();
        griglia.addRow(0, new Label("Aula:"), campoAula);
        griglia.addRow(1, new Label("Docente:"), campoDocente);
        griglia.addRow(2, new Label("Tipo attività:"), campoTipo);
        griglia.addRow(3, new Label("Denominazione:"), campoDenominazione);
        griglia.addRow(4, new Label("Data:"), campoData);
        griglia.addRow(5, new Label("Ora inizio (HH:mm):"), campoOraInizio);
        griglia.addRow(6, new Label("Ora fine (HH:mm):"), campoOraFine);
        griglia.add(checkRicorrente, 1, 7);
        griglia.addRow(8, new Label("Termine ricorrenza:"), campoFineRicorrenza);
        finestra.getDialogPane().setContent(griglia);

        ButtonType salva = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        ButtonType annulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        finestra.getDialogPane().getButtonTypes().addAll(salva, annulla);

        Button pulsanteSalva = (Button) finestra.getDialogPane().lookupButton(salva);
        pulsanteSalva.addEventFilter(ActionEvent.ACTION, evento -> {
            Aula aula = campoAula.getValue();
            Docente docente = campoDocente.getValue();
            TipoAttivita tipo = campoTipo.getValue();
            String denominazione = campoDenominazione.getText().trim();
            LocalDate data = campoData.getValue();

            if (aula == null || docente == null || tipo == null
                    || denominazione.isEmpty() || data == null) {
                mostraAvvisoPrenotazione("Compila tutti i campi obbligatori della prenotazione.");
                evento.consume();
                return;
            }

            LocalTime oraInizio = parseOrario(campoOraInizio.getText());
            LocalTime oraFine = parseOrario(campoOraFine.getText());
            if (oraInizio == null || oraFine == null) {
                mostraAvvisoPrenotazione("Inserisci gli orari nel formato HH:mm (es. 09:00 e 11:00).");
                evento.consume();
                return;
            }
            if (!oraInizio.isBefore(oraFine)) {
                mostraAvvisoPrenotazione("L'ora di inizio deve precedere l'ora di fine.");
                evento.consume();
                return;
            }

            LocalDateTime inizio = LocalDateTime.of(data, oraInizio);
            LocalDateTime fine = LocalDateTime.of(data, oraFine);
            boolean ricorrente = checkRicorrente.isSelected();

            try {
                if (!ricorrente) {
                    Prenotazione nuova = new Prenotazione(
                            aula, docente, tipo, denominazione, inizio, fine, false, null, null);
                    if (!gestorePrenotazioni.aggiungiPrenotazioneSingola(nuova)) {
                        mostraAvvisoPrenotazione(
                                "Conflitto di orario: l'aula o il docente sono già impegnati nella fascia selezionata.");
                        evento.consume();
                        return;
                    }
                    aggiornaTabellaPrenotazioni();
                    mostraConferma("Gestione Prenotazioni", "Prenotazione singola registrata correttamente.");
                } else {
                    LocalDate fineRicorrenza = campoFineRicorrenza.getValue();
                    if (fineRicorrenza == null || !fineRicorrenza.isAfter(data)) {
                        mostraAvvisoPrenotazione(
                                "Per una prenotazione ricorrente indica una data di termine successiva alla data iniziale.");
                        evento.consume();
                        return;
                    }
                    Prenotazione base = new Prenotazione(
                            aula, docente, tipo, denominazione, inizio, fine, true, fineRicorrenza, null);
                    List<Prenotazione> create = gestorePrenotazioni.aggiungiSerieRicorrente(base, fineRicorrenza);
                    if (create.isEmpty()) {
                        mostraAvvisoPrenotazione(
                                "Conflitto rilevato in almeno una delle settimane richieste. "
                                + "Nessuna occorrenza della serie è stata salvata.");
                        evento.consume();
                        return;
                    }
                    aggiornaTabellaPrenotazioni();
                    mostraConferma("Gestione Prenotazioni",
                            "Serie ricorrente registrata correttamente (" + create.size() + " occorrenze create).");
                }
            } catch (IllegalStateException ex) {
                mostraAvvisoPrenotazione("Errore durante il salvataggio nell'archivio: " + ex.getMessage());
                evento.consume();
            } catch (IllegalArgumentException ex) {
                mostraAvvisoPrenotazione("Dati non validi: " + ex.getMessage());
                evento.consume();
            }
        });

        finestra.showAndWait();
    }

    /**
     * @brief Elimina la singola prenotazione selezionata previa conferma.
     */
    @FXML
    private void handleEliminaPrenotazioneSingola() {
        Prenotazione selezionata = tabellaPrenotazioni.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraAvvisoPrenotazione("Seleziona prima una prenotazione dalla tabella.");
            return;
        }
        if (gestorePrenotazioni == null) {
            mostraAvvisoPrenotazione("Il gestore delle prenotazioni non è collegato.");
            return;
        }

        String riepilogo = selezionata.getDenominazioneAttivita()
                + " (" + selezionata.getInizio().toLocalDate().format(FORMATO_DATA)
                + ", " + selezionata.getInizio().toLocalTime().format(FORMATO_ORA)
                + "-" + selezionata.getFine().toLocalTime().format(FORMATO_ORA) + ")";

        if (!richiediConferma("Elimina Prenotazione", "Vuoi eliminare la prenotazione selezionata?\n" + riepilogo)) {
            return;
        }

        try {
            if (gestorePrenotazioni.rimuoviPrenotazioneSingola(selezionata)) {
                aggiornaTabellaPrenotazioni();
                mostraConferma("Gestione Prenotazioni", "Prenotazione eliminata correttamente.");
            } else {
                mostraAvvisoPrenotazione("Impossibile eliminare la prenotazione selezionata.");
            }
        } catch (IllegalStateException ex) {
            mostraAvvisoPrenotazione("Errore durante l'aggiornamento dell'archivio: " + ex.getMessage());
        }
    }

    /**
     * @brief Elimina l'occorrenza selezionata e tutte quelle successive della stessa serie ricorrente.
     */
    @FXML
    private void handleEliminaSerieFutura() {
        Prenotazione selezionata = tabellaPrenotazioni.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraAvvisoPrenotazione("Seleziona prima una prenotazione ricorrente dalla tabella.");
            return;
        }
        if (gestorePrenotazioni == null) {
            mostraAvvisoPrenotazione("Il gestore delle prenotazioni non è collegato.");
            return;
        }

        if (!selezionata.isRicorrenzaSettimanale()
                || selezionata.getIdSerie() == null
                || selezionata.getIdSerie().trim().isEmpty()) {
            mostraAvvisoPrenotazione(
                    "La prenotazione selezionata non appartiene a una serie ricorrente. "
                    + "Usa 'Elimina Singola' per rimuoverla.");
            return;
        }

        LocalDate dataPartenza = selezionata.getInizio().toLocalDate();
        if (!richiediConferma("Elimina Serie Futura",
                "Vuoi eliminare questa occorrenza (" + dataPartenza.format(FORMATO_DATA)
                + ") e tutte le occorrenze successive della serie '"
                + selezionata.getDenominazioneAttivita() + "'?\n"
                + "Le occorrenze precedenti rimarranno invariate.")) {
            return;
        }

        try {
            int rimosse = gestorePrenotazioni.rimuoviSerieRicorrente(selezionata.getIdSerie(), dataPartenza);
            if (rimosse > 0) {
                aggiornaTabellaPrenotazioni();
                mostraConferma("Gestione Prenotazioni",
                        "Rimosse " + rimosse + " occorrenze dalla serie ricorrente.");
            } else {
                mostraAvvisoPrenotazione("Nessuna occorrenza rimossa per la serie selezionata.");
            }
        } catch (IllegalStateException ex) {
            mostraAvvisoPrenotazione("Errore durante l'aggiornamento dell'archivio: " + ex.getMessage());
        }
    }


    // METODI DI SUPPORTO
 
    private GridPane creaGrigliaModulo() {
        GridPane griglia = new GridPane();
        griglia.setHgap(10);
        griglia.setVgap(10);
        griglia.setPadding(new Insets(15));
        return griglia;
    }

    private LocalTime parseOrario(String testo) {
        if (testo == null || testo.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(testo.trim(), FORMATO_ORA);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private String formattaAula(Aula aula) {
        return aula.getCodice() + " - " + aula.getNome();
    }

    private String formattaDocente(Docente docente) {
        return docente.getCognome() + " " + docente.getNome() + " (" + docente.getEmail() + ")";
    }

    private void configuraComboAula(ComboBox<Aula> combo, String etichettaNull) {
        combo.setCellFactory(listView -> new ListCell<Aula>() {
            @Override
            protected void updateItem(Aula item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else if (item == null) {
                    setText(etichettaNull);
                } else {
                    setText(formattaAula(item));
                }
            }
        });
        combo.setButtonCell(new ListCell<Aula>() {
            @Override
            protected void updateItem(Aula item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(etichettaNull);
                } else {
                    setText(formattaAula(item));
                }
            }
        });
    }

    private void configuraComboDocente(ComboBox<Docente> combo, String etichettaNull) {
        combo.setCellFactory(listView -> new ListCell<Docente>() {
            @Override
            protected void updateItem(Docente item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else if (item == null) {
                    setText(etichettaNull);
                } else {
                    setText(formattaDocente(item));
                }
            }
        });
        combo.setButtonCell(new ListCell<Docente>() {
            @Override
            protected void updateItem(Docente item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(etichettaNull);
                } else {
                    setText(formattaDocente(item));
                }
            }
        });
    }

    private Aula trovaAulaEquivalente(List<Aula> lista, Aula target) {
        if (target == null) {
            return null;
        }
        for (Aula a : lista) {
            if (a != null && a.getCodice().equalsIgnoreCase(target.getCodice())) {
                return a;
            }
        }
        return null;
    }

    private Docente trovaDocenteEquivalente(List<Docente> lista, Docente target) {
        if (target == null) {
            return null;
        }
        for (Docente d : lista) {
            if (d != null && d.getEmail().equalsIgnoreCase(target.getEmail())) {
                return d;
            }
        }
        return null;
    }

    private boolean richiediConferma(String titolo, String messaggio) {
        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION, messaggio, ButtonType.YES, ButtonType.NO);
        conferma.setTitle(titolo);
        conferma.setHeaderText("Conferma operazione");
        return conferma.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private void mostraConferma(String titolo, String messaggio) {
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle(titolo);
        info.setHeaderText(null);
        info.setContentText(messaggio);
        info.showAndWait();
    }

    private void mostraAvvisoAula(String messaggio) {
        mostraAvviso("Gestione Aule", messaggio);
    }

    private void mostraAvvisoDocente(String messaggio) {
        mostraAvviso("Gestione Docenti", messaggio);
    }

    private void mostraAvvisoPrenotazione(String messaggio) {
        mostraAvviso("Gestione Prenotazioni", messaggio);
    }

    private void mostraAvviso(String titolo, String messaggio) {
        Alert avviso = new Alert(Alert.AlertType.WARNING);
        avviso.setTitle(titolo);
        avviso.setHeaderText(null);
        avviso.setContentText(messaggio);
        avviso.showAndWait();
    }
}