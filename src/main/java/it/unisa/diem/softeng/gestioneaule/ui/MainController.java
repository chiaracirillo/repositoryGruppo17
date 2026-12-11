/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.ui; 
import javafx.fxml.FXML;  
import javafx.scene.control.TableView;
import it.unisa.diem.softeng.gestioneaule.model.Aula;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import it.unisa.diem.softeng.gestioneaule.service.GestoreAule;
import javafx.collections.FXCollections;
import it.unisa.diem.softeng.gestioneaule.model.Docente;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.event.ActionEvent;
import it.unisa.diem.softeng.gestioneaule.service.GestoreDocenti;
import it.unisa.diem.softeng.gestioneaule.service.GestorePrenotazioni;



/**
 *
 * @author giusi
 */
// @brief controller principale per la gestione dell'interfaccia grafica (GUI)
public class MainController { 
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

    /**
     * @brief inizializza il controller all'avvio della vista.
     */
    @FXML
    public void initialize() { 
        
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
        
        
        colonnaCognomeDocenti.setCellValueFactory(
        new PropertyValueFactory<>("cognome")
    );

        colonnaNomeDocenti.setCellValueFactory(
        new PropertyValueFactory<>("nome")
    );

        colonnaEmailDocenti.setCellValueFactory(
        new PropertyValueFactory<>("email")
    );

        

    } 
    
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
    
    
private GestoreAule gestoreAule;

private GestoreDocenti gestoreDocenti;

private GestorePrenotazioni gestorePrenotazioni;


/**
 * @brief Riceve i tre gestori dall'applicazione
 *        e carica i dati disponibili nelle tabelle.
 * @param gestoreAule gestore delle aule
 * @param gestoreDocenti gestore dei docenti
 * @param gestorePrenotazioni gestore delle prenotazioni
 */
public void initGestori(
        GestoreAule gestoreAule,
        GestoreDocenti gestoreDocenti,
        GestorePrenotazioni gestorePrenotazioni) {

    this.gestoreAule = gestoreAule;
    this.gestoreDocenti = gestoreDocenti;
    this.gestorePrenotazioni = gestorePrenotazioni;

    // Carica le aule, se il gestore è disponibile.
    if (this.gestoreAule != null) {
        aggiornaTabellaAule();
    }

    // Aggiungeremo qui gli aggiornamenti delle
    // tabelle Docenti e Prenotazioni.
}


/**
 * @brief Aggiorna la tabella con le aule presenti nel gestore.
 * @pre Il gestore e la tabella sono inizializzati.
 * @post La tabella contiene l'elenco corrente delle aule.
 */
private void aggiornaTabellaAule() {
    tabellaAule.setItems(
        FXCollections.observableArrayList(
            gestoreAule.getElencoAule()
        )
    );
}


/**
 * @brief Apre il modulo per inserire una nuova aula.
 * @post Se i dati sono validi e il gestore è disponibile,
 *       l'aula viene inserita e la tabella aggiornata.
 */
@FXML
private void handleInserisciAula() {

    Dialog<Void> finestra = new Dialog<>();
    finestra.setTitle("Inserisci Aula");
    finestra.setHeaderText("Inserisci i dati della nuova aula");

    // Campi che l'operatore deve compilare
    TextField campoCodice = new TextField();
    TextField campoNome = new TextField();
    TextField campoEdificio = new TextField();
    TextField campoPiano = new TextField();
    TextField campoCapienza = new TextField();

    // Griglia che dispone etichette e campi
    GridPane griglia = new GridPane();
    griglia.setHgap(10);
    griglia.setVgap(10);
    griglia.setPadding(new Insets(15));

    griglia.addRow(0, new Label("Codice:"), campoCodice);
    griglia.addRow(1, new Label("Nome:"), campoNome);
    griglia.addRow(2, new Label("Edificio:"), campoEdificio);
    griglia.addRow(3, new Label("Piano:"), campoPiano);
    griglia.addRow(4, new Label("Capienza:"), campoCapienza);

    finestra.getDialogPane().setContent(griglia);

    // Pulsanti della finestra
    ButtonType tipoSalva = new ButtonType(
        "Salva", ButtonBar.ButtonData.OK_DONE
    );

    ButtonType tipoAnnulla = new ButtonType(
        "Annulla", ButtonBar.ButtonData.CANCEL_CLOSE
    );

    finestra.getDialogPane().getButtonTypes()
            .addAll(tipoSalva, tipoAnnulla);

    Button pulsanteSalva = (Button) finestra
            .getDialogPane().lookupButton(tipoSalva);

    // Controlli eseguiti quando si preme Salva
    pulsanteSalva.addEventFilter(ActionEvent.ACTION, evento -> {

        String codice = campoCodice.getText().trim();
        String nome = campoNome.getText().trim();
        String edificio = campoEdificio.getText().trim();

        if (codice.isEmpty() || nome.isEmpty()
                || edificio.isEmpty()) {
            mostraAvvisoAula("Compila tutti i campi.");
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

        // Il collegamento sarà fornito all'avvio dell'app
        if (gestoreAule == null) {
            mostraAvvisoAula(
                "Il gestore delle aule non è ancora collegato. "
                + "L'aula non è stata salvata."
            );
            evento.consume();
            return;
        }

        try {
            Aula nuovaAula = new Aula(
                codice, nome, edificio, piano, capienza
            );

            boolean inserita = gestoreAule.inserisciAula(nuovaAula);

            if (!inserita) {
                mostraAvvisoAula(
                    "Inserimento non riuscito. "
                    + "Controlla il codice dell'aula "
                    + "e il salvataggio dei dati."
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
    });

    finestra.showAndWait();
}

/**
 * @brief Mostra un avviso relativo all'inserimento dell'aula.
 * @param messaggio Testo da visualizzare.
 */
private void mostraAvvisoAula(String messaggio) {
    Alert avviso = new Alert(Alert.AlertType.WARNING);
    avviso.setTitle("Gestione Aule");
    avviso.setHeaderText(null);
    avviso.setContentText(messaggio);
    avviso.showAndWait();
}



    /**
     * @brief gestisce l'azione del pulsante di inserimento.
     */
    @FXML
    private void handleInserisci() { 

    }

    /**
     * @brief gestisce l'azione del pulsante di modifica.
     */
    @FXML
    private void handleModifica() { 
        
    }

    /**
     * @brief gestisce l'azione del pulsante di eliminazione.
     */
    @FXML
    private void handleElimina() { 

    }
}