package model;

import javafx.scene.Node;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import java.util.*;


public class SolutionBFS {
    public static final int NB_TOWERS = 3;
    private Noeud racine;
    private final List<Deplacement> solutionDeplacements = new ArrayList<>();

    /**
     * Crées l'objet SolutionBFS et executes l'algorithme
     * @param state du jeu (rectangles dans les tours)
     * @param targetTowerIndex l'index de la tour qui doit être complété (gauche: 0, centre : 1, droite : 2)
     * @param nbRectangles correspond à color.length
     */
    public SolutionBFS(GameState state, int targetTowerIndex, int nbRectangles) {
        List<List<Integer>> initialTours = new ArrayList<>();
        for (VBox vbox : state.getTowers()) {
            List<Integer> disques = new ArrayList<>();
            for (Node node : vbox.getChildren()) {
                disques.add((int) ((Rectangle) node).getWidth());
            }
            initialTours.add(disques);
        }

        Etat etatInitial = new Etat(initialTours);
        this.racine = new Noeud(etatInitial, null, null);

        Noeud noeudGagnant = executerBFS(targetTowerIndex, nbRectangles);

        if (noeudGagnant != null) {
            trouverListeDeplacement(noeudGagnant, solutionDeplacements);
        }
    }

    /**
     * Execute l'algorithme bfs pour trouver la suite de deplacements la plus efficace
     */
    private Noeud executerBFS(int targetTowerIndex, int nbRectangles) {
        Queue<Noeud> file = new LinkedList<>();
        Set<Etat> etatsVisites = new HashSet<>();

        file.add(racine);
        etatsVisites.add(racine.getEtat());

        while (!file.isEmpty()) {
            Noeud courant = file.poll();
            Etat etatCourant = courant.getEtat();

            if (etatCourant.getTours().get(targetTowerIndex).size() == nbRectangles) {
                return courant;
            }

            for (int i = 0; i < NB_TOWERS; i++) {
                if (!etatCourant.getTours().get(i).isEmpty()) {
                    int disqueADeplacer = etatCourant.getTours().get(i).getFirst();

                    for (int j = 0; j < NB_TOWERS; j++) {
                        if (i != j) {
                            List<Integer> tourCible = etatCourant.getTours().get(j);
                            if (tourCible.isEmpty() || disqueADeplacer < tourCible.getFirst()) {
                                Etat prochainEtat = etatCourant.appliquerDeplacement(i, j);

                                if (!etatsVisites.contains(prochainEtat)) {
                                    etatsVisites.add(prochainEtat);
                                    Noeud enfant = new Noeud(prochainEtat, courant, new Deplacement(i, j));
                                    courant.ajouterEnfant(enfant);
                                    file.add(enfant);
                                }
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    /**
     * Construit la solution de la liste de déplacements
     */
    private void trouverListeDeplacement(Noeud noeud, List<Deplacement> listeDeplacements) {
        if (noeud == null || noeud.getParent() == null) {
            return;
        }
        trouverListeDeplacement(noeud.getParent(), listeDeplacements);
        listeDeplacements.add(noeud.getDeplacement());
    }
    public List<Deplacement> getSolutionDeplacements() {
        return solutionDeplacements;
    }
}