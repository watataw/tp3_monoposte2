package model;

public class Deplacement {

    private int sourceTower;
    private int targetTower;


    public Deplacement(int sourceTower, int targetTower) {
        this.sourceTower = sourceTower;
        this.targetTower = targetTower;
    }


    public int getSourceTower() {
        return sourceTower;
    }


    public int getTargetTower() {
        return targetTower;
    }


}
