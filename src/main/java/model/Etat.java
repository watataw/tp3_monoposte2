package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Etat {
    private final List<List<Integer>> tours;

    public Etat(List<List<Integer>> tours) {
        this.tours = tours;
    }

    public List<List<Integer>> getTours() {
        return tours;
    }

    /**
     * Déplaces le rectangle du top de la tour source vers la tour de destination
     */
    public Etat appliquerDeplacement(int source, int destination) {
        List<List<Integer>> newTours = new ArrayList<>();
        for (List<Integer> tour : this.tours) {
            newTours.add(new ArrayList<>(tour));
        }

        int disque = newTours.get(source).removeFirst();
        newTours.get(destination).addFirst(disque);

        return new Etat(newTours);
    }


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Etat etat = (Etat) o;
        return Objects.equals(tours, etat.tours);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(tours);
    }
}