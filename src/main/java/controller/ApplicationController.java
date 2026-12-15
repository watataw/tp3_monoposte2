package controller;

import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.concurrent.Service;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Deplacement;
import model.GameState;
import model.SolutionBFS;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class ApplicationController {
    public static final int TEMPS_MS_ANIMATION = 250;
    @FXML
    public Button restartButton;
    @FXML
    public ComboBox choixComboBox;
    @FXML
    public Button solveButton;
    @FXML
    private Label lblCoups;
    private String textLabelNbCoups;
    private int nbCoups;
    Color[] colors = {Color.RED, Color.DARKBLUE, Color.PINK, Color.ORANGE, Color.YELLOW, Color.LIGHTPINK};

    @FXML
    private HBox hboxTours;

    @FXML
    private Label timerLabel;

    private Service<Void> chronometreService;
    private int tempsEcouleSecondes = 0;

    @FXML
    private VBox tower1Vbox, tower2Vbox, tower3Vbox;

    @FXML
    private Rectangle tige1, tige2, tige3;

    private VBox[] towers;
    private Rectangle[] tiges;

    private Rectangle selectedRectangle;
    private double startSceneX, startSceneY;
    private boolean isAnimating = false;
    private boolean currentlySolving;

    /**
     * Initialises le controlleur/jeu
     * Crées les tours, le UI et part le chronometre
     */
    @FXML
    public void initialize() {
        nbCoups = 0;
        towers = new VBox[]{tower1Vbox, tower2Vbox, tower3Vbox};
        tiges = new Rectangle[]{tige1, tige2, tige3};
        if (textLabelNbCoups == null) {
            textLabelNbCoups = lblCoups.getText();
        }
        choixComboBox.getItems().addAll("Tige du centre", "Tige de droite", "Tige de gauche");
        choixComboBox.getSelectionModel().selectFirst();
        lblCoups.setText(textLabelNbCoups + "0");
        ajouterRectanglesDepart();

        initialiserChronometre();
    }

    /**
     * Ajoute les rectangles dans les tours au debut du jeu
     */
    private void ajouterRectanglesDepart() {
        for (int i = 0; i < colors.length; i++) {
            Rectangle rectangle = new Rectangle(30 * (colors.length - i), 20, colors[i]);
            rectangle.setStroke(Color.BLACK);

            rectangle.setOnMousePressed(this::handleMousePressedOnRectangle);
            rectangle.setOnMouseDragged(this::handleMouseDragged);
            rectangle.setOnMouseReleased(this::handleMouseReleased);

            tower1Vbox.getChildren().addFirst(rectangle);
        }
    }

    /**
     * Crée le service du chronometre et le part
     */
    private void initialiserChronometre() {
        chronometreService = new Service<>() {
            @Override
            protected Task<Void> createTask() {
                return new Task<>() {
                    @Override
                    protected Void call() throws Exception {
                        while (!isCancelled()) {
                            int minutes = tempsEcouleSecondes / 60;
                            int secondes = tempsEcouleSecondes % 60;

                            String tempsFormate = String.format("%02d:%02d", minutes, secondes);

                            Platform.runLater(() -> {
                                timerLabel.setText(tempsFormate);
                            });

                            Thread.sleep(1000);
                            tempsEcouleSecondes++;
                        }
                        return null;
                    }
                };
            }
        };
        chronometreService.start();
    }

    /**
     * Affiche l'alerte de victoire avec le nombre de coups effectués
     */
    private void afficherPopupVictoire() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Félicitations !");
        alert.setContentText("Vous avez gagné en " + nbCoups + " coups!");
        alert.initOwner(hboxTours.getScene().getWindow());
        alert.showAndWait();
        restartGame();
    }

    /**
     * Simple methode qui rajoute un coup effectué et le modifie dans le UI
     */
    private void nouveauCoupEffectue() {
        nbCoups++;
        lblCoups.setText(textLabelNbCoups + nbCoups);
    }

    /**
     * event handler qui s'active lorsqu'on clic sur un rectangle
     * enregistre les coordonées de la souris et quel rectangle a ete selectionné
     */
    private void handleMousePressedOnRectangle(MouseEvent event) {
        if (isAnimating) return;

        Rectangle rectangle = (Rectangle) event.getSource();
        VBox tower = (VBox) rectangle.getParent();

        if (tower.getChildren().indexOf(rectangle) == 0) {
            selectedRectangle = rectangle;
            startSceneX = event.getSceneX();
            startSceneY = event.getSceneY();

            tower.getParent().setViewOrder(-1.0);
        }
    }

    /**
     * Bouge le rectamgle par rapport à la position du curseur
     */
    private void handleMouseDragged(MouseEvent event) {
        if (selectedRectangle == null || isAnimating) return;

        selectedRectangle.setTranslateX(event.getSceneX() - startSceneX);
        selectedRectangle.setTranslateY(event.getSceneY() - startSceneY);
    }

    /**
     * Surcharge de la methode dropontarget pour ne pas utiliser le onFinished
     */
    private void animateDropOnTower(Rectangle disk, VBox sourceTower, VBox targetTower) {
        animateDropOnTower(disk, sourceTower, targetTower, null);
    }

    /**
     * Déplaces le rectangle sur la nouvelle tige et verifie si on a gagné la partie
     */
    private void handleMouseReleased(MouseEvent event) {
        if (!(selectedRectangle == null || isAnimating)) {
            VBox departTower = (VBox) selectedRectangle.getParent();
            VBox targetTower = getIntersectingTower(selectedRectangle);

            if (targetTower != null && targetTower != departTower && isMoveValid(selectedRectangle, targetTower)) {
                nouveauCoupEffectue();
                animateDropOnTower(selectedRectangle, departTower, targetTower);
                if (tower1Vbox.getChildren().isEmpty()) {
                    //Condition de victoire
                    afficherPopupVictoire();
                }
            } else {
                animateWrongMove(selectedRectangle);
            }
            selectedRectangle = null;
        }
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
        } else {
            return disk.getWidth() < ((Rectangle) targetTower.getChildren().getFirst()).getWidth();
        }
    }

    /**
     * Ramène le disque à sa tour d'origine
     */
    private void animateWrongMove(Rectangle disk) {
        isAnimating = true;
        TranslateTransition transition = new TranslateTransition(Duration.millis(TEMPS_MS_ANIMATION), disk);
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
    private void animateDropOnTower(Rectangle disk, VBox departTower, VBox targetTower, Runnable onFinished) {
        isAnimating = true;

        double targetX = targetTower.getParent().getLayoutX() - departTower.getParent().getLayoutX();

        int nbDisquesCible = targetTower.getChildren().size();
        double hauteurTour = targetTower.getHeight();
        double targetY = (hauteurTour - (nbDisquesCible + 1) * disk.getHeight()) - disk.getLayoutY();

        TranslateTransition transition = new TranslateTransition(Duration.millis(TEMPS_MS_ANIMATION), disk);
        transition.setToX(targetX);

        transition.setToY(targetY);

        transition.setOnFinished(e -> {
            disk.setTranslateX(0);
            disk.setTranslateY(0);
            departTower.getChildren().remove(disk);
            targetTower.getChildren().addFirst(disk);

            departTower.getParent().setViewOrder(0.0);
            isAnimating = false;
            if (onFinished != null) {
                onFinished.run();
            }
        });

        transition.play();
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

    /**
     * Redémarre le jeu et le met à son mode de départ (cleared)
     */
    private void restartGame() {
        tower1Vbox.getChildren().clear();
        tower2Vbox.getChildren().clear();
        tower3Vbox.getChildren().clear();
        ajouterRectanglesDepart();

        nbCoups = 0;
        lblCoups.setText(textLabelNbCoups + "0");

        chronometreService.cancel();
        tempsEcouleSecondes = 0;
        chronometreService.reset();
        chronometreService.start();
    }

    /**
     * event handler pour lorsqu'on clic sur le bouton restart, restart le jeu
     */
    public void handleRestartButtonClicked() {
        if (!currentlySolving) {
            restartGame();
        }
    }

    /**
     *Fonction qui résous le jeu lorsqu'il est à son état de départ (rien de bougé)
     * avec les animations
     */
    public void resoudreDepart() {
        String choix = choixComboBox.getValue().toString();

        if (choix.equals("Tige de gauche")) {
            afficherPopupVictoire();
            return;
        }

        currentlySolving = true;
        int nbDisques = tower1Vbox.getChildren().size();
        VBox destination = choix.equals("Tige du centre") ? tower2Vbox : tower3Vbox;
        VBox auxiliaire = choix.equals("Tige du centre") ? tower3Vbox : tower2Vbox;

        Task<Void> solveTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                hanoiRecursif(nbDisques, tower1Vbox, destination, auxiliaire);
                return null;
            }
        };

        solveTask.setOnSucceeded(e -> {
            currentlySolving = false;
            afficherPopupVictoire();
        });

        Thread t = new Thread(solveTask);
        t.setDaemon(true);
        t.start();
    }

    /**
     * Fonction récursive qui déplaces les rectangles lorsqu'on veut résoudre le jeu
     */
    private void hanoiRecursif(int n, VBox departTower, VBox finalTower, VBox auxTower) throws InterruptedException {
        if (n <= 0) return;

        hanoiRecursif(n - 1, departTower, auxTower, finalTower);
        processCoup(departTower, finalTower);
        hanoiRecursif(n - 1, auxTower, finalTower, departTower);
    }

    /**
     * event handler qui résous le jeu lorsqu'on clic sur le bouton résondre
     * vérifie quel algorithme on doit utiliser selon l'état du jeu
     */
    public void handleSolveButtonClicked() {
        if (currentlySolving) return;

        if (tower1Vbox.getChildren().size() == colors.length) {
            resoudreDepart();
        } else {
            resoudreBFS();
        }
    }

    /**
     * Fonction qui résous le jeu avec l'algorithme BFS selon la tige sélectionné dans le choixcombo
     */
    private void resoudreBFS() {
        currentlySolving = true;

        int targetIndex;
        String valueChoixCombo = choixComboBox.getValue().toString();
        if (valueChoixCombo.equals("Tige de gauche")) {
            targetIndex = 0;
        } else if (valueChoixCombo.equals("Tige du centre")) {
            targetIndex = 1;
        } else {
            targetIndex = 2;
        }


        GameState currentState = new GameState(tower1Vbox, tower2Vbox, tower3Vbox);
        SolutionBFS bfs = new SolutionBFS(currentState, targetIndex, colors.length);
        List<Deplacement> deplacements = bfs.getSolutionDeplacements();

        Task<Void> solveTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                for (Deplacement deplacement : deplacements) {
                    VBox departTower = towers[deplacement.getSourceTower()];
                    VBox finalTower = towers[deplacement.getTargetTower()];

                    processCoup(departTower, finalTower);
                }
                return null;
            }
        };

        solveTask.setOnSucceeded(e -> {
            currentlySolving = false;
            afficherPopupVictoire();
        });

        Thread t = new Thread(solveTask);
        t.setDaemon(true);
        t.start();
    }

    /**
     * Fonction qui s'occupe de déplacer un rectangle avec les animations et la logique du jeu
     */
    private void processCoup(VBox departTower, VBox finalTower) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            Rectangle disque = (Rectangle) departTower.getChildren().getFirst();
            departTower.getParent().setViewOrder(-1.0);
            nouveauCoupEffectue();
            animateDropOnTower(disque, departTower, finalTower, latch::countDown);
        });
        latch.await();
    }
}