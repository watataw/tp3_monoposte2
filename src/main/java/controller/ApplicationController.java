package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.io.IOException;

public class ApplicationController {

    /**
     * Couleurs des rectangles en ordre du plus gros au plus petit
     */
    Color[] colors = {Color.RED, Color.DARKBLUE, Color.PINK, Color.ORANGE, Color.YELLOW, Color.LIGHTPINK};
    @FXML
    private HBox hboxTours;

    @FXML
    VBox tower1Vbox;

    @FXML
    VBox tower2Vbox;

    @FXML
    VBox tower3Vbox;

    private Rectangle selectedRectangle;

    @FXML
    public void initialize() {
        for (int i = 0; i < colors.length; i++) {
            Rectangle rectangle = new Rectangle(40 * (colors.length - i), 20, colors[i]);
            rectangle.setOnDragDetected(this::handleDragDetected);
            tower1Vbox.getChildren().add(0, rectangle);
        }
    }

    public void handleDragDetected(MouseEvent event) {
        Rectangle rectangle = (Rectangle) event.getSource();
        VBox tower = (VBox) rectangle.getParent();

        if (tower.getChildren().indexOf(rectangle) == 0) {
            selectedRectangle = rectangle;
            rectangle.startFullDrag();
            Dragboard dragboard = rectangle.startDragAndDrop(TransferMode.MOVE);
            dragboard.setDragView(rectangle.snapshot(null, null));
        }
    }
    public void handleDragDropped(MouseEvent event) {
        if (selectedRectangle == null) return;

        VBox towerDestination = (VBox) event.getSource();
        VBox tower = (VBox) selectedRectangle.getParent();

        if (tower != towerDestination) {
            boolean isValid = true;

            if (!towerDestination.getChildren().isEmpty()) {
                Rectangle secondRectangle = (Rectangle) towerDestination.getChildren().get(0);
                if (selectedRectangle.getWidth() > secondRectangle.getWidth()) {
                    isValid = false;
                }
            }

            if (isValid) {
                tower.getChildren().remove(selectedRectangle);
                towerDestination.getChildren().add(0, selectedRectangle);
            }
        }

        selectedRectangle = null;
    }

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
