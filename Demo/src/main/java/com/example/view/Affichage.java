package com.example.view;

import com.example.model.Bonus;
import com.example.model.Parcours;
import com.example.model.Position;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JPanel;

/** 
 * La classe pour dessiner 
 */
public class Affichage extends JPanel {

    /** Largeur de l'ovale dans la vue (en pixels, fixe) */
    public static final int LARGEUR = 40;
    
    /** Ratios de mise à l'échelle */
    public static final int RATIO_X = 2;
    public static final int RATIO_Y = 6;
    public static final int POSITION_X = Position.BEFORE * RATIO_X - LARGEUR / 2;

    /* Le modèle :position courante de l'oval */
    private Position maposition;

    /* Le modèle : le parcours (la ligne brisée) */
    private Parcours parcours;

    /* Variables pour l'animation visuelle (accessibles par le Thread AnimationCapture) */
    private float animAlpha = 0f;
    private int animYOffset = 0;

    /* Valeur du score affichée lors de l'animation */
    private int animPoints = 0;

    /* Boutons de fin de partie */
    private JButton btnRejouer;
    private JButton btnAccueil;

    /** Le constructeur définit la dimension de la fenêtre */
    public Affichage(Position p, Parcours parc, Runnable actionAccueil) {
      maposition = p;
      parcours = parc;
      setLayout(null); // Positionnement absolu pour les boutons
      
      // Calcul de la taille initiale de la fenêtre (avec des ratios par défaut arbitraires)
      int largeurFenetre = (Position.BEFORE + Position.AFTER) * RATIO_X;
      int hauteurFenetre = (Position.HAUTEUR_MAX - Position.HAUTEUR_MIN) * RATIO_Y;
      
      setPreferredSize(new Dimension(largeurFenetre, hauteurFenetre));

      // Bouton Rejouer
      btnRejouer = new JButton("Rejouer");
      btnRejouer.setBounds(150, 220, 200, 40);
      btnRejouer.setVisible(false);
      btnRejouer.addActionListener(e -> maposition.reset());
      add(btnRejouer);

      // Bouton Accueil
      btnAccueil = new JButton("Accueil");
      btnAccueil.setBounds(150, 270, 200, 40);
      btnAccueil.setVisible(false);
      btnAccueil.addActionListener(e -> {
          maposition.reset();
          actionAccueil.run();
      });
      add(btnAccueil);
    }

    /**
     * Récupère la valeur alpha (transparence) actuelle de l'animation.
     * @return La valeur alpha entre 0.0 et 1.0.
     */
    public float getAnimAlpha() {
        return animAlpha;
    }

    /**
     * Définit la valeur alpha (transparence) de l'animation.
     * @param animAlpha La nouvelle valeur alpha.
     */
    public void setAnimAlpha(float animAlpha) {
        this.animAlpha = animAlpha;
    }

    /**
     * Récupère le décalage vertical actuel de l'animation.
     * @return Le décalage en pixels.
     */
    public int getAnimYOffset() {
        return animYOffset;
    }

    /**
     * Définit le décalage vertical de l'animation.
     * @param animYOffset Le nouveau décalage en pixels.
     */
    public void setAnimYOffset(int animYOffset) {
        this.animYOffset = animYOffset;
    }

    /** 
     * Convertit une coordonnée X du monde virtuel (modèle) en pixel sur l'écran (vue).
     * On multiplie simplement par le ratio de zoom horizontal.
     */
    private int xToView(double xModel) {
        return (int) (xModel * RATIO_X);
    }

    /** 
     * Convertit une coordonnée Y du monde virtuel (modèle) en pixel sur l'écran (vue).
     * Attention : en informatique, le 0 est en haut, alors que dans notre modèle physique, le 0 est en bas.
     * Il faut donc inverser l'axe Y (HAUTEUR_MAX - y).
     */
    private int yToView(double yModel) {
        return (int) ((Position.HAUTEUR_MAX - yModel) * RATIO_Y);
    }

    /** 
     * Dessine la ligne électrique du parcours.
     * On trace d'abord le câble noir, puis on ajoute un effet d'arcs électriques par-dessus.
     * @param g Le contexte graphique 2D.
     */
    private void drawParcours(Graphics2D g) {
        ArrayList<Point> points = parcours.getPoints();
        int[] xPoints = new int[points.size()];
        int[] yPoints = new int[points.size()];

        for (int i = 0; i < points.size(); i++) {
            Point pt = points.get(i);
            // Transformation : le point est déjà décalé par Parcours (x - avancement)
            // On ajoute BEFORE pour le placer correctement dans la vue (Ovale à BEFORE)
            xPoints[i] = xToView(pt.x + Position.BEFORE);
            yPoints[i] = yToView(pt.y);
        }
        
        // 1. Fil principal (Noir)
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(3)); // Ligne plus épaisse (3 pixels)
        g.drawPolyline(xPoints, yPoints, points.size());
        
        // 2. Effet électrique (Arcs électriques autour du fil)
        g.setStroke(new BasicStroke(1));
        for (int i = 0; i < points.size() - 1; i++) {
            drawElectricSegment(g, xPoints[i], yPoints[i], xPoints[i+1], yPoints[i+1]);
        }
        
        g.setStroke(new BasicStroke(1)); // Remettre l'épaisseur par défaut
    }

    /** 
     * Simule un arc électrique en dessinant une ligne brisée aléatoire entre deux points.
     * L'aléatoire est recalculé à chaque image, ce qui crée l'effet visuel de "crépitement".
     */
    private void drawElectricSegment(Graphics2D g, int x1, int y1, int x2, int y2) {
        int steps = 5; // Nombre de sous-segments pour l'éclair
        double dx = (x2 - x1) / (double)steps;
        double dy = (y2 - y1) / (double)steps;
        
        int prevX = x1;
        int prevY = y1;
        
        // Couleur électrique (Cyan/Bleu électrique)
        g.setColor(new Color(0, 255, 255)); 
        
        for (int j = 1; j < steps; j++) {
            int jitterX = (int)(Math.random() * 10 - 5); // Tremblement aléatoire
            int jitterY = (int)(Math.random() * 10 - 5);
            
            int curX = (int)(x1 + dx * j) + jitterX;
            int curY = (int)(y1 + dy * j) + jitterY;
            
            g.drawLine(prevX, prevY, curX, curY);
            prevX = curX;
            prevY = curY;
        }
        g.drawLine(prevX, prevY, x2, y2);
    }

    /** 
     * Calcule la position X d'un élément de décor pour le faire boucler (scrolling infini).
     * Le modulo (%) permet de remettre l'élément à droite quand il sort à gauche.
     * Le paramètre 'speedDivisor' permet de créer l'effet de parallaxe (profondeur) en faisant bouger le fond moins vite.
     */
    private int wrapX(int startX, int avancement, int speedDivisor, int cycle) {
        int x = (startX - avancement / speedDivisor) % cycle;
        if (x < -150) x += cycle;
        return x;
    }

    /** 
     * Dessine un nuage à la position donnée.
     * @param g Le contexte graphique.
     * @param x La position X.
     * @param y La position Y.
     */
    private void drawCloud(Graphics2D g, int x, int y) {
        g.setColor(new Color(255, 255, 255, 200)); // Blanc semi-transparent
        g.fillOval(x, y, 70, 40);
        g.fillOval(x + 25, y - 15, 70, 50);
        g.fillOval(x + 50, y, 70, 40);
    }

    /** 
     * Dessine une pièce (Coin) style Mario à la position donnée.
     * @param g Le contexte graphique.
     * @param x La position X.
     * @param y La position Y.
     */
    private void drawCoin(Graphics2D g, int x, int y) {
        // Contour (Marron/Doré foncé)
        g.setColor(new Color(184, 134, 11));
        g.fillOval(x, y, 18, 22);
        
        // Corps de la pièce (Jaune Or)
        g.setColor(new Color(255, 223, 0));
        g.fillOval(x + 2, y + 2, 14, 18);
        
        // Reflet vertical (Jaune très clair) pour l'effet de brillance
        g.setColor(new Color(255, 255, 200));
        g.fillOval(x + 6, y + 4, 3, 14);
    }

    /** 
     * Dessine l'Anneau Rouge (Red Ring) représentant le joueur.
     * @param g Le contexte graphique.
     * @param x La position X.
     * @param y La position Y.
     * @param w La largeur.
     * @param h La hauteur.
     */
    private void drawRedRing(Graphics2D g, int x, int y, int w, int h) {
        java.awt.Stroke oldStroke = g.getStroke();
        
        // Anneau épais rouge
        g.setColor(new Color(220, 20, 60)); // Rouge cramoisi
        g.setStroke(new BasicStroke(5));
        g.drawOval(x, y, w, h);
        
        // Reflet interne plus clair (effet 3D)
        g.setColor(new Color(255, 100, 100));
        g.setStroke(new BasicStroke(2));
        g.drawOval(x + 1, y + 1, w - 2, h - 2);
        
        g.setStroke(oldStroke);
    }

    /** 
     * Dessine le décor complet (Ciel, Sol, Collines, Nuages).
     * @param g Le contexte graphique.
     */
    private void drawDecor(Graphics2D g) {
        // Ciel (Bleu NES Mario)
        g.setColor(new Color(92, 148, 252));
        g.fillRect(0, 0, getWidth(), getHeight());

        int av = maposition.getAvancement();
        int width = getWidth();
        int height = getHeight();

        // Collines (Parallaxe lente)
        int cycleHill = 1000;
        int xHill = wrapX(200, av, 10, cycleHill);
        g.setColor(new Color(0, 168, 0)); // Vert colline
        g.fillArc(xHill, height - 90, 100, 100, 0, 180);
        g.setColor(new Color(0, 100, 0)); // Contour
        g.setStroke(new BasicStroke(2));
        g.drawArc(xHill, height - 90, 100, 100, 0, 180);
        g.setStroke(new BasicStroke(1));

        // Nuages (Parallaxe)
        int cycle = width + 150;
        if (cycle < 150) cycle = 800; // Sécurité

        drawCloud(g, wrapX(100, av, 5, cycle), 50);
        drawCloud(g, wrapX(400, av, 8, cycle), 120);
        drawCloud(g, wrapX(700, av, 3, cycle), 40);

        // Sol (Blocs marrons style NES)
        int groundHeight = 40;
        int yGround = height - groundHeight;
        
        g.setColor(new Color(200, 76, 12)); // Marron brique
        g.fillRect(0, yGround, width, groundHeight);
        
        // Détails du sol (Lignes noires pour faire des blocs)
        g.setColor(Color.BLACK);
        g.drawLine(0, yGround, width, yGround); // Ligne du haut
        
        // Lignes verticales qui défilent pour simuler le mouvement
        int blockSize = 40;
        int startX = -(av % blockSize);
        for (int x = startX; x < width; x += blockSize) {
            g.drawLine(x, yGround, x, height);
            g.drawLine(x, yGround + 20, x + blockSize, yGround + 20); // Ligne horizontale milieu
        }
    }

    /** 
     * Affiche le message "Clique pour commencer" au début du niveau.
     * Ce message est ancré dans le monde virtuel et défile avec lui quand le joueur avance.
     * @param g Le contexte graphique.
     */
    private void drawTutorialMessage(Graphics2D g) {
        int avancement = maposition.getAvancement();
        // Position du message dans le monde : à la position de départ
        int xWorld = Position.BEFORE; 
        
        // Calcul de la position écran relative au défilement
        int xView = xToView(xWorld - avancement + Position.BEFORE);
        int yView = yToView(15); // Un peu au-dessus de la ligne

        // On ne dessine que si c'est encore visible
        if (xView > -300 && xView < getWidth()) {
            g.setColor(Color.WHITE);
            g.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 20));
            g.drawString("Clique pour commencer", xView - 100, yView);
        }
    }

    /** Méthode principale de dessin, appelée automatiquement par Java pour rafraîchir l'écran. */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Activation de l'anti-aliasing pour un rendu plus lisse (moins pixelisé)
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Arrière-plan et décor
        // GradientPaint supprimé au profit du décor Mario
        
        // Dessin du décor (Soleil, Nuages)
        drawDecor(g2d);

        // Message de tutoriel (défile avec le monde)
        drawTutorialMessage(g2d);

        // Calcul dynamique de la position de l'ovale
        // Formule : position_y = (H_MAX - hauteur - HAUTEUR_OVALE) * RATIO_Y
        int yOval = (int) ((Position.HAUTEUR_MAX - maposition.getHauteur() - Position.HAUTEUR_OVALE) * RATIO_Y);
        int hOval = Position.HAUTEUR_OVALE * RATIO_Y; // Hauteur visuelle de l'ovale

        drawRedRing(g2d, POSITION_X, yOval, LARGEUR, hOval);
        
        // Dessin du parcours
        drawParcours(g2d);

        // Dessin des bonus
        for (Bonus b : parcours.getBonuses()) {
            if (b.isActif()) { // On ne dessine que les bonus non attrapés
                // Le bonus est une pièce (Coin)
                int bx = xToView(b.getX() + Position.BEFORE) - 10;
                int by = yToView(b.getY()) - 10;
                drawCoin(g2d, bx, by);
            }
        }
        g.setColor(Color.BLACK); // Remettre la couleur par défaut

        // Affichage du Score
        g.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 18));
        g.drawString("Score: " + maposition.getScore(), 15, 25);

        // Affichage de l'animation "+1" si active
        if (animAlpha > 0) {
            Color c = g.getColor();
            // Créer une couleur avec transparence
            g.setColor(new Color(0, 200, 0, (int)(animAlpha * 255)));
            // Le texte apparaît au centre (BEFORE) et monte
            g.drawString("+" + animPoints, xToView(Position.BEFORE), yToView(maposition.getHauteur()) + animYOffset - 20);
            g.setColor(c);
        }

        // Affichage de l'écran Game Over
        if (maposition.isPerdu()) {
            g.setColor(new Color(0, 0, 0, 150)); // Fond semi-transparent
            g.fillRect(0, 0, getWidth(), getHeight());
            
            g.setColor(Color.WHITE);
            g.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 30));
            g.drawString("GAME OVER", 150, 150);
            g.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 20));
            g.drawString("Score Final: " + maposition.getScore(), 180, 190);
        }
    }
    
    /** 
     * Lance l'animation visuelle de gain de points.
     * @param points Le nombre de points à afficher.
     */
    public void declencherAnimation(int points) {
        this.animPoints = points;
        new AnimationCapture(this).start();
    }

    /**
     * Affiche l'écran de Game Over avec les boutons.
     */
    public void afficherGameOver() {
        btnRejouer.setVisible(true);
        btnAccueil.setVisible(true);
        repaint();
    }

    /**
     * Cache l'écran de Game Over et les boutons.
     */
    public void cacherGameOver() {
        btnRejouer.setVisible(false);
        btnAccueil.setVisible(false);
        repaint();
    }
}