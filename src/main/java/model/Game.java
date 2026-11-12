package model;

import java.util.ArrayList;

public class Game {
    final int NUM_TOWERS = 3;
    ArrayList<Tower> towers;

    public Game() {
        towers = new ArrayList<>();
        createGame();
    }

    public void addTower(Tower tower) {
        towers.add(tower);
    }

    public ArrayList<Tower> getTowers() {
        return towers;
    }

    public void createGame() {
        for (int i = 0; i < NUM_TOWERS; i++) {
            towers.add(new Tower());
        }
    }
}
