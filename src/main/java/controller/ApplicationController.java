package controller;

import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class ApplicationController {
    @FXML
    public Button restartButton;
    @FXML
    private Label lblCoups;
    private String textLabelNbCoups;
    private int nbCoups;
    Color[] colors = {Color.RED, Color.DARKBLUE, Color.PINK, Color.ORANGE, Color.YELLOW, Color.LIGHTPINK};

    @FXML
    private HBox hboxTours;

    @FXML
    private VBox tower1Vbox, tower2Vbox, tower3Vbox;

    @FXML
    private Rectangle tige1, tige2, tige3;

    private VBox[] towers;
    private Rectangle[] tiges;

    private Rectangle selectedRectangle;
    private double startSceneX, startSceneY;
    private boolean isAnimating = false;

    @FXML
    public void initialize() {
        nbCoups = 0;
        towers = new VBox[]{tower1Vbox, tower2Vbox, tower3Vbox};
        tiges = new Rectangle[]{tige1, tige2, tige3};
        if (textLabelNbCoups == null) {
            textLabelNbCoups = lblCoups.getText();
        }
        lblCoups.setText(textLabelNbCoups + "0");
        for (int i = 0; i < colors.length; i++) {
            Rectangle rectangle = new Rectangle(30 * (colors.length - i), 20, colors[i]);
            rectangle.setStroke(Color.BLACK);

            rectangle.setOnMousePressed(this::handleMousePressed);
            rectangle.setOnMouseDragged(this::handleMouseDragged);
            rectangle.setOnMouseReleased(this::handleMouseReleased);

            tower1Vbox.getChildren().add(0, rectangle);
        }
    }

    private void afficherPopupVictoire() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Félicitations !");
        alert.setContentText("Vous avez gagné!");

        alert.initOwner(hboxTours.getScene().getWindow());

        alert.showAndWait();
        tower1Vbox.getChildren().clear();
        tower2Vbox.getChildren().clear();
        tower3Vbox.getChildren().clear();
        initialize();
    }

    private void nouveauCoupEffectue() {
        nbCoups++;
        lblCoups.setText(textLabelNbCoups + nbCoups);
    }

    private void handleMousePressed(MouseEvent event) {
        if (isAnimating) return;

        Rectangle rectangle = (Rectangle) event.getSource();
        VBox tower = (VBox) rectangle.getParent();

        if (tower.getChildren().indexOf(rectangle) == 0) {
            selectedRectangle = rectangle;
            startSceneX = event.getSceneX();
            startSceneY = event.getSceneY();

            tower.getParent().setViewOrder(-1.0);
        }
        event.consume();
    }

    private void handleMouseDragged(MouseEvent event) {
        if (selectedRectangle == null || isAnimating) return;

        selectedRectangle.setTranslateX(event.getSceneX() - startSceneX);
        selectedRectangle.setTranslateY(event.getSceneY() - startSceneY);
        event.consume();
    }

    private void handleMouseReleased(MouseEvent event) {
        if (selectedRectangle == null || isAnimating) return;

        Rectangle disk = selectedRectangle;
        selectedRectangle = null;

        VBox sourceTower = (VBox) disk.getParent();
        VBox targetTower = getIntersectingTower(disk);

        if (targetTower != null && targetTower != sourceTower && isMoveValid(disk, targetTower)) {
            nouveauCoupEffectue();
            animateDropOnTarget(disk, sourceTower, targetTower);
            if (tower1Vbox.getChildren().isEmpty()) {
                afficherPopupVictoire();
            }
        } else {
            animateReturnToOrigin(disk);
        }
        event.consume();
    }

    /**
     * Vérifie si les limites du disque touchent l'une des trois tiges
     */
    private VBox getIntersectingTower(Rectangle disk) {
        Bounds diskBounds = disk.localToScene(disk.getBoundsInLocal());
        for (int i = 0; i < tiges.length; i++) {
            Bounds rodBounds = tiges[i].localToScene(tiges[i].getBoundsInLocal());
            if (diskBounds.intersects(rodBounds)) {
                return towers[i];
            }
        }
        return null;
    }

    /**
     * Vérifie que le disque déplacé est plus petit que le premier de la tour
     */
    private boolean isMoveValid(Rectangle disk, VBox targetTower) {
        if (targetTower.getChildren().isEmpty()) {
            return true;
        }
        Rectangle topDisk = (Rectangle) targetTower.getChildren().get(0);
        return disk.getWidth() < topDisk.getWidth();
    }

    /**
     * Ramène le disque à sa tour d'origine
     */
    private void animateReturnToOrigin(Rectangle disk) {
        isAnimating = true;
        TranslateTransition transition = new TranslateTransition(Duration.millis(250), disk);
        transition.setToX(0);
        transition.setToY(0);
        transition.setOnFinished(e -> {
            disk.getParent().getParent().setViewOrder(0.0);
            isAnimating = false;
        });
        transition.play();
    }

    /**
     * Animation du disque lorsqu'il est déposé
     */
    private void animateDropOnTarget(Rectangle disk, VBox sourceTower, VBox targetTower) {
        isAnimating = true;

        Bounds releaseBounds = disk.localToScene(disk.getBoundsInLocal());

        sourceTower.getChildren().remove(disk);
        targetTower.getChildren().add(0, disk);
        disk.setTranslateX(0);
        disk.setTranslateY(0);

        targetTower.getParent().applyCss();
        targetTower.getParent().layout();

        Bounds finalBounds = disk.localToScene(disk.getBoundsInLocal());

        double deltaX = releaseBounds.getMinX() - finalBounds.getMinX();
        double deltaY = releaseBounds.getMinY() - finalBounds.getMinY();
        disk.setTranslateX(deltaX);
        disk.setTranslateY(deltaY);

        TranslateTransition centerHorizontally = new TranslateTransition(Duration.millis(120), disk);
        centerHorizontally.setToX(0);

        TranslateTransition dropVertically = new TranslateTransition(Duration.millis(200), disk);
        dropVertically.setToY(0);
        dropVertically.setOnFinished(e -> {
            sourceTower.getParent().setViewOrder(0.0);
            isAnimating = false;
        });

        centerHorizontally.setOnFinished(e -> dropVertically.play());
        centerHorizontally.play();
    }

    public void openWindow() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/application.fxml"));
        Parent root = loader.load();
        Stage stage = new Stage();

        stage.setTitle("Tour de Hanoï");
        stage.setMinWidth(600);
        stage.setMinHeight(400);
        stage.setScene(new Scene(root));
        stage.show();
    }

    public void handleRestartButtonClicked() {
        tower1Vbox.getChildren().clear();
        tower2Vbox.getChildren().clear();
        tower3Vbox.getChildren().clear();
        initialize();
    }
}