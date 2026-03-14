package com.example.model;

/** Représente un objet à attraper (une pièce) avec sa position et son état. */
public class Bonus {
    private int x;
    private int y;
    private boolean actif;

    /**
     * Constructeur d'un bonus.
     * @param x Position X.
     * @param y Position Y.
     */
    public Bonus(int x, int y) {
        this.x = x;
        this.y = y;
        this.actif = true;
    }
    
    
    
    /**
     * Retourne la position X du bonus.
     * @return X.
     */
    public int getX() {
        return x;
    }

    /**
     * Retourne la position Y du bonus.
     * @return Y.
     */
    public int getY() {
        return y;
    }

    /**
     * Indique si le bonus est actif (non attrapé).
     * @return true si actif.
     */
    public boolean isActif() {
        return actif;
    }

    /**
     * Définit l'état d'activité du bonus.
     * @param actif true pour activer, false pour désactiver.
     */
    public void setActif(boolean actif) {
        this.actif = actif;
    }
}