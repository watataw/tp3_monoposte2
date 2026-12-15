package model;

public class Noeud {
    private final Etat etat;
    private final Noeud parent;
    private final Deplacement deplacement;

    private Noeud gauche;
    private Noeud droite;

    public Noeud(Etat etat, Noeud parent, Deplacement deplacement) {
        this.etat = etat;
        this.parent = parent;
        this.deplacement = deplacement;
        this.gauche = null;
        this.droite = null;
    }

    public void ajouterEnfant(Noeud enfant) {
        if (this.gauche == null) {
            this.gauche = enfant;
        } else if (this.droite == null) {
            this.droite = enfant;
        }
    }

    public Etat getEtat() {
        return etat;
    }

    public Noeud getParent() {
        return parent;
    }

    public Deplacement getDeplacement() {
        return deplacement;
    }

    public Noeud getGauche() {
        return gauche;
    }

    public void setGauche(Noeud gauche) {
        this.gauche = gauche;
    }

    public Noeud getDroite() {
        return droite;
    }

    public void setDroite(Noeud droite) {
        this.droite = droite;
    }
}