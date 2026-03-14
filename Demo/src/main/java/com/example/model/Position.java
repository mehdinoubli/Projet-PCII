package com.example.model;

import com.example.view.Affichage;

/* Le modèle du jeu : la position de l'ovale */
public class Position {

    /* Constantes du modèle (Monde virtuel) */
    public static final int HAUTEUR_OVALE = 10;
    public static final int HAUTEUR_MIN = -20;
    public static final int HAUTEUR_MAX = 50;
    public static final int BEFORE = 200;
    public static final int AFTER = 50;
    
    /* Impulsion du saut (vitesse vers le haut) */
    public static final double IMPULSION = 0.5;

    /* la hauteur de l'ovale (bas de l'ovale) */
    private double hauteur = -HAUTEUR_OVALE / 2.0;
    
    /* La position horizontale courante dans le monde (commence à BEFORE) */
    private double avancement = BEFORE;

    /* La vitesse verticale (positive = vers le haut dans le modèle, attention à la gravité) */
    private double vitesse = 0;

    /* Indique si la partie est finie */
    private boolean perdu = false;

    /* Référence vers le parcours pour les collisions */
    private Parcours parcours;

    /* Indique si la partie a commencé */
    private boolean started = false;

    /* Score du joueur */
    private int score = 0;

    /* Meilleur score de la session */
    private static int highScore = 0;

    /* Lien vers l'affichage pour déclencher l'animation (optionnel dans le modèle pur, mais pratique ici) */
    private Affichage affichage;

    /**
     * Retourne la hauteur actuelle de l'ovale.
     * @return La hauteur Y.
     */
    public double getHauteur() {
        return hauteur;
    }

    /**
     * Retourne l'avancement horizontal du joueur.
     * @return La position X absolue.
     */
    public int getAvancement() {
        return (int) avancement;
    }

    /**
     * Retourne le score actuel de la partie.
     * @return Le score.
     */
    public int getScore() {
        return score;
    }

    /**
     * Retourne le meilleur score de la session.
     * @return Le high score.
     */
    public static int getHighScore() {
        return highScore;
    }

    /**
     * Indique si la partie est perdue.
     * @return true si game over, false sinon.
     */
    public boolean isPerdu() {
        return perdu;
    }

    /**
     * Réinitialise toutes les variables pour commencer une nouvelle partie.
     */
    public void reset() {
        hauteur = -HAUTEUR_OVALE / 2.0;
        avancement = BEFORE;
        vitesse = 0;
        perdu = false;
        started = false;
        score = 0;
        if (parcours != null) parcours.reset();
        if (affichage != null) affichage.cacherGameOver();
    }

    /**
     * Définit le parcours associé à cette position.
     * @param p Le parcours.
     */
    public void setParcours(Parcours p) {
        this.parcours = p;
    }

    /**
     * Définit l'affichage pour les callbacks d'animation.
     * @param a L'affichage.
     */
    public void setAffichage(Affichage a) {
        this.affichage = a;
    }

    /**
     * Donne une impulsion vers le haut à l'ovale (saut).
     * Lance la partie si ce n'est pas déjà fait.
     */
    public void jump() {
        if (perdu) return; // On ne peut plus sauter si la partie est finie
        if (!started) {
            started = true; // Le premier clic lance la partie sans sauter (chute directe)
        } else {
            vitesse = IMPULSION; // Les clics suivants font sauter
        }
    }

    /**
     * Cœur du moteur physique du jeu.
     * Cette méthode est appelée en boucle et gère :
     * - L'avancement horizontal (scrolling).
     * - La gravité (chute de l'ovale).
     * - Les collisions avec le sol, le plafond et la ligne électrique.
     * - La récupération des bonus.
     */
    public void move() {
        if (!started || perdu) return; // Le jeu est figé tant qu'il n'a pas commencé ou si perdu

        // La vitesse horizontale augmente progressivement avec le score
        double horizontalSpeed = 1.0 + (score / 500.0);

        // Faire avancer la ligne (l'ovale avance vers la droite dans le monde)
        avancement += horizontalSpeed;
        if (parcours != null) {
            parcours.updatePoints();
        }

        // Appliquer la gravité (accélération vers le bas, donc négative)
        vitesse -= 0.05;
        
        // Mettre à jour la position selon la vitesse
        hauteur += vitesse;

        // Gestion des collisions (Sol = HAUTEUR_MIN)
        if (hauteur < HAUTEUR_MIN) {
            hauteur = HAUTEUR_MIN;
            vitesse = 0;
        }
        
        // Plafond (HAUTEUR_MAX) - attention, hauteur est le bas de l'ovale
        if (hauteur + HAUTEUR_OVALE > HAUTEUR_MAX) {
            hauteur = HAUTEUR_MAX - HAUTEUR_OVALE;
            vitesse = 0;
        }

        // Vérification collision avec la ligne brisée
        // On récupère la hauteur de la ligne à la position actuelle de l'ovale
        // L'ovale est situé à 'avancement' dans le monde
        double yLigne = (parcours != null) ? parcours.getYAt(getAvancement()) : 0;

        // On perd si la ligne n'est pas à l'intérieur de l'ovale
        if (hauteur > yLigne || (hauteur + HAUTEUR_OVALE) < yLigne) {
            perdu = true;
            if (score > highScore) highScore = score; // Mise à jour du meilleur score
            System.out.println("La partie est finie !");
            if (affichage != null) affichage.afficherGameOver();
        }

        // Gestion des collisions avec les Bonus
        if (parcours != null) {
            int points = parcours.verifierCollisions(hauteur, HAUTEUR_OVALE);
            if (points > 0) {
                score += points;
                if (affichage != null) affichage.declencherAnimation(points);
            }
        }
    }
}