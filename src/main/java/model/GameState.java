package model;

import javafx.scene.layout.VBox;

import java.util.ArrayList;

public class GameState {
    ArrayList<VBox> towers;


    public GameState(VBox tower1, VBox tower2, VBox tower3) {
        this.towers = new ArrayList<>();
        towers.add(tower1);
        towers.add(tower2);
        towers.add(tower3);
    }

    public ArrayList<VBox> getTowers() {
        return towers;
    }
}
