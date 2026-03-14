package com.example.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Random;

public class Parcours {

    /** Générateur aléatoire */
    private static final Random GENERATEUR = new Random();

    /** Écart minimum et maximum en X entre deux points */
    public static final int X_MIN = 40;
    public static final int X_MAX = 80;

    /** La liste des points du parcours */
    private ArrayList<Point> points;

    /** La liste des bonus à attraper */
    private ArrayList<Bonus> bonuses;

    /** Le modèle pour connaître l'avancement */
    private Position position;

    /** Constructeur */
    public Parcours(Position p) {
        this.position = p;
        genererPoints();
    }

    /** Initialise la liste des points */
    private void genererPoints() {
        points = new ArrayList<>();
        bonuses = new ArrayList<>();

        // Point 1 : début du jeu (x=0), correspond au bord gauche de la fenêtre (avant l'horizon BEFORE)
        points.add(new Point(0, 0));

        // Point 2 : fin de la zone de départ (plat jusqu'à l'ovale)
        // L'ovale est situé à Position.BEFORE. On assure que le début est plat (y=0)
        int xCourant = Position.BEFORE;
        points.add(new Point(xCourant, 0));

        // On ajoute une section plate de 600 pixels pour laisser du temps au joueur
        xCourant += 100;
        points.add(new Point(xCourant, 0));

        // Le reste sera généré dynamiquement
    }

    /** Réinitialise le parcours */
    public void reset() {
        genererPoints();
    }

    /** 
     * Gère la génération infinie du terrain (Algorithme de fenêtre glissante).
     * 1. Nettoyage : On supprime les points qui sont sortis de l'écran à gauche pour ne pas saturer la mémoire.
     * 2. Extension : On ajoute de nouveaux points à droite tant que l'horizon visible n'est pas couvert.
     */
    public synchronized void updatePoints() {
        int avancement = position.getAvancement();
        
        // Calcul des horizons (limites de la vue)
        int horizonGauche = avancement - Position.BEFORE;
        int horizonDroit = avancement + Position.AFTER;

        // 1. Suppression : Si le 2ème point est sorti de l'horizon gauche, le 1er point est inutile
        while (points.size() > 1 && points.get(1).x < horizonGauche) {
            points.remove(0);
        }
        // Suppression des bonus obsolètes
        while (!bonuses.isEmpty() && bonuses.get(0).getX() < horizonGauche) {
            bonuses.remove(0);
        }

        // 2. Ajout : Si le dernier point est rentré dans l'horizon droit, il faut prolonger la ligne
        Point dernier = points.get(points.size() - 1);
        while (dernier.x < horizonDroit) {
            // Calcul de l'écart en X aléatoire
            int dx = X_MIN + GENERATEUR.nextInt(X_MAX - X_MIN + 1);
            int newX = dernier.x + dx;

            // Calcul de la hauteur Y RELATIVE (pente douce)
            // Max pente = 15 / 40 = 0.375 (inférieur à la capacité de montée 0.42)
            int deltaY = -15 + GENERATEUR.nextInt(31); // Variation entre -15 et +15
            int newY = dernier.y + deltaY;

            // On reste dans les bornes du modèle (HAUTEUR_MIN / HAUTEUR_MAX)
            // On augmente la marge (15) pour que la ligne ne soit jamais atteignable si on reste collé au sol ou au plafond
            if (newY < Position.HAUTEUR_MIN + 15) newY = Position.HAUTEUR_MIN + 15;
            if (newY > Position.HAUTEUR_MAX - 15) newY = Position.HAUTEUR_MAX - 15;

            points.add(new Point(newX, newY));

            // Génération aléatoire d'un bonus (60% de chance) - Plus fréquent
            if (GENERATEUR.nextInt(100) < 60) {
                // Placer le bonus à une hauteur variable (+/- 8px) pour qu'il soit atteignable sans perdre
                int offset = -8 + GENERATEUR.nextInt(17); 
                bonuses.add(new Bonus(newX, newY + offset));
            }

            dernier = points.get(points.size() - 1);
        }
    }

    /** 
     * Vérifie si le joueur touche un bonus. Si oui, le bonus est désactivé et on retourne les points gagnés.
     * @param hauteurOvale La hauteur Y actuelle de l'ovale.
     * @param hauteurOvaleModel La hauteur totale de l'ovale (constante).
     * @return Le nombre de points gagnés lors de cet appel.
     */
    public synchronized int verifierCollisions(double hauteurOvale, int hauteurOvaleModel) {
        int scoreGagne = 0;
        int avancement = position.getAvancement();

        for (Bonus b : bonuses) {
            if (b.isActif()) {
                // L'ovale est à 'avancement' en X
                int distHorizontal = b.getX() - avancement;
                
                // Collision : Le bonus doit être à l'intérieur du cerceau (ovale)
                double centreOvaleY = hauteurOvale + hauteurOvaleModel / 2.0;
                double demiHauteur = hauteurOvaleModel / 2.0;

                if (Math.abs(distHorizontal) < 15 && Math.abs(b.getY() - centreOvaleY) <= demiHauteur) {
                    b.setActif(false); // Désactive le VRAI bonus
                    
                    // Calcul du score
                    int points = Math.max(1, 30 - (avancement - Position.BEFORE) / 500);
                    scoreGagne += points;
                }
            }
        }
        return scoreGagne;
    }

    /** 
     * Retourne la liste des points du parcours, décalés pour l'affichage.
     * @return Une liste de points ajustés selon l'avancement.
     */
    public synchronized ArrayList<Point> getPoints() {
        ArrayList<Point> pointsDecales = new ArrayList<>();
        int av = position.getAvancement();
        for (Point pt : points) {
            // On décale chaque point de -avancement
            pointsDecales.add(new Point(pt.x - av, pt.y));
        }
        return pointsDecales;
    }

    /** 
     * Retourne la liste des bonus, décalés pour l'affichage.
     * @return Une liste de bonus ajustés selon l'avancement.
     */
    public synchronized ArrayList<Bonus> getBonuses() {
        ArrayList<Bonus> bonusesDecales = new ArrayList<>();
        int av = position.getAvancement();
        for (Bonus b : bonuses) {
            // On décale chaque bonus de -avancement
            Bonus bDecale = new Bonus(b.getX() - av, b.getY());
            bDecale.setActif(b.isActif()); // On copie l'état (actif ou non) du vrai bonus
            bonusesDecales.add(bDecale);
        }
        return bonusesDecales;
    }

    /** 
     * Calcule la hauteur exacte de la ligne électrique à une position X donnée.
     * Comme la ligne est définie par des points espacés, on utilise une interpolation linéaire (produit en croix)
     * pour trouver la hauteur d'un point situé entre deux sommets.
     * @return La hauteur Y correspondante sur la ligne.
     */
    public synchronized double getYAt(int x) {
        // Trouver le segment [p1, p2] qui contient x
        for (int i = 0; i < points.size() - 1; i++) {
            Point p1 = points.get(i);
            Point p2 = points.get(i + 1);
            
            if (x >= p1.x && x <= p2.x) {
                // Interpolation linéaire
                // y = y1 + (x - x1) * (y2 - y1) / (x2 - x1)
                double pente = (double)(p2.y - p1.y) / (p2.x - p1.x);
                return p1.y + (x - p1.x) * pente;
            }
        }
        // Si on ne trouve pas (ne devrait pas arriver avec la génération infinie), on renvoie 0
        return 0;
    }

    /** Méthode main pour tester la génération */
    public static void main(String[] args) {
        Parcours p = new Parcours(new Position());
        System.out.println("Parcours généré (" + p.getPoints().size() + " points)");
    }
}