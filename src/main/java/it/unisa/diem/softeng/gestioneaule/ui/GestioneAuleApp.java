/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.ui;

import javafx.scene.image.Image;
import it.unisa.diem.softeng.gestioneaule.service.GestoreAule;
import it.unisa.diem.softeng.gestioneaule.service.GestoreDocenti;
import it.unisa.diem.softeng.gestioneaule.service.GestorePrenotazioni;
import it.unisa.diem.softeng.gestioneaule.storage.ArchivioStorage;
import it.unisa.diem.softeng.gestioneaule.storage.ArchivioFileStorage;
import java.io.IOException;
import java.nio.file.Paths;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * @brief Avvia l'interfaccia grafica e collega i gestori dell'applicazione.
 * @author chiar
 */
public class GestioneAuleApp extends Application {

    /**
     * @brief Inizializza archivio, gestori e schermata principale.
     * @param finestra finestra principale dell'applicazione
     * @throws IOException se il file FXML non può essere caricato
     */
    @Override
    public void start(Stage finestra) throws IOException {
        String cartellaDati = Paths.get(System.getProperty("user.home"),".gestioneaule").toString();

        ArchivioStorage storage = new ArchivioFileStorage(Paths.get(cartellaDati, "aule.csv").toString(), Paths.get(cartellaDati, "docenti.csv").toString(), Paths.get(cartellaDati, "prenotazioni.csv").toString());

        GestoreAule gestoreAule;
        GestoreDocenti gestoreDocenti;
        GestorePrenotazioni gestorePrenotazioni;
        try {
            gestorePrenotazioni = new GestorePrenotazioni(storage);
            gestoreAule = new GestoreAule(storage, gestorePrenotazioni);
            gestoreDocenti = new GestoreDocenti(storage, gestorePrenotazioni);
        } catch (IllegalStateException ex) {
            Alert avviso = new Alert(Alert.AlertType.ERROR);
            avviso.setTitle("Errore di caricamento archivio");
            avviso.setHeaderText("Impossibile avviare Gestione Aule");
            avviso.setContentText(ex.getMessage()
                    + "\nControlla i file nella cartella " + cartellaDati + ".");
            avviso.showAndWait();
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/gestioneaule.fxml"));
        Parent schermata = loader.load();

        MainController controller = loader.getController();
        controller.initGestori(gestoreAule, gestoreDocenti, gestorePrenotazioni);

        finestra.setTitle("Gestione Aule");
        finestra.getIcons().add(new Image(getClass().getResourceAsStream("/logo_unisa.jpg")));
        finestra.setScene(new Scene(schermata));
        finestra.show();
    }

    /**
     * @brief Avvia l'applicazione JavaFX.
     * @param args argomenti da riga di comando
     */
    public static void main(String[] args) {
        launch(args);
    }
}
