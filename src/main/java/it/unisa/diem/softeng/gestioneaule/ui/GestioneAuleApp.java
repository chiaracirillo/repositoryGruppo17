/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.ui;

/**
 *
 * @author chiar
 */

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class GestioneAuleApp extends Application {

    @Override
    public void start(Stage finestra) throws IOException {
        Parent schermata = FXMLLoader.load(
                getClass().getResource("/gestioneaule.fxml"));

        finestra.setTitle("Gestione Aule");
        finestra.setScene(new Scene(schermata));
        finestra.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
