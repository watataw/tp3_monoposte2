package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;

public class ApplicationController {
    @FXML
    private HBox hboxTours;

    public void openWindow() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/application.fxml"));

        Parent root = loader.load();

        Stage stage = new Stage();

        stage.setTitle("Tour de Hanois");
        stage.setMinWidth(600);
        stage.setMinHeight(400);
        stage.setScene(new Scene(root));
        stage.show();
    }
}
