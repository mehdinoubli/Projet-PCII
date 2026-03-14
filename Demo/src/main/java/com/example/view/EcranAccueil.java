package com.example.view;

import com.example.model.Position;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Écran d'accueil avec animation et score */
public class EcranAccueil extends JPanel {

    private JButton btnJouer;
    private JButton btnQuitter;
    
    // Variables pour l'animation du titre
    private int animY = 0;
    private boolean animMontant = true;
    private Thread threadAnimation;

    /** Constructeur prenant une action pour lancer le jeu */
    public EcranAccueil(final Runnable actionLancement) {
        setLayout(null); // Positionnement absolu pour simplifier le centrage manuel
        // Le fond est géré dans paintComponent

        // Bouton JOUER
        btnJouer = new JButton("LANCER LE JEU");
        btnJouer.setBounds(50, 200, 160, 40);
        btnJouer.setBackground(new Color(50, 200, 50));
        btnJouer.setForeground(Color.WHITE);
        btnJouer.setFont(new Font("Arial", Font.BOLD, 14));
        btnJouer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actionLancement.run();
            }
        });
        add(btnJouer);

        // Bouton QUITTER
        btnQuitter = new JButton("QUITTER");
        btnQuitter.setBounds(50, 250, 160, 40);
        btnQuitter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        add(btnQuitter);

        // Lancement du thread d'animation visuelle
        threadAnimation = new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    // Animation simple : faire monter et descendre le titre
                    if (animMontant) {
                        animY++;
                        if (animY > 20) animMontant = false;
                    } else {
                        animY--;
                        if (animY < -20) animMontant = true;
                    }
                    repaint(); // Redessiner l'écran
                    try { Thread.sleep(30); } catch (InterruptedException e) {}
                }
            }
        });
        threadAnimation.start();
    }

    /** 
     * Dessine le château en arrière-plan en assemblant plusieurs formes géométriques simples (rectangles, arcs).
     * @param g Le contexte graphique.
     * @param x La position X du coin supérieur gauche.
     * @param y La position Y du bas du château.
     */
    private void drawCastle(Graphics g, int x, int y) {
        // Couleurs
        Color brique = new Color(224, 224, 224); // Gris clair
        Color porte = new Color(40, 20, 0); // Marron très foncé

        // Tour centrale
        g.setColor(brique);
        g.fillRect(x + 30, y - 100, 60, 100);
        
        // Tours latérales
        g.fillRect(x, y - 60, 30, 60);
        g.fillRect(x + 90, y - 60, 30, 60);

        // Créneaux (Haut des tours)
        // Gauche
        g.fillRect(x - 5, y - 70, 40, 10);
        // Droite
        g.fillRect(x + 85, y - 70, 40, 10);
        // Centre
        g.fillRect(x + 25, y - 110, 70, 10);

        // Porte (Arche noire)
        g.setColor(porte);
        g.fillArc(x + 45, y - 40, 30, 40, 0, 180);
        g.fillRect(x + 45, y - 20, 30, 20);

        // Fenêtres
        g.setColor(Color.BLACK);
        g.fillRect(x + 10, y - 40, 10, 20); // Gauche
        g.fillRect(x + 100, y - 40, 10, 20); // Droite
        g.fillRect(x + 55, y - 80, 10, 20); // Centre haut

        // Drapeau
        g.setColor(new Color(139, 69, 19)); // Mât marron
        g.fillRect(x + 60, y - 140, 2, 30);
        g.setColor(Color.RED); // Drapeau rouge
        int[] xPoints = {x + 62, x + 90, x + 62};
        int[] yPoints = {y - 140, y - 130, y - 120};
        g.fillPolygon(xPoints, yPoints, 3);
    }

    /** 
     * Dessine la princesse Peach à l'aide de polygones et d'ovales.
     * @param g Le contexte graphique.
     * @param x La position X.
     * @param y La position Y.
     */
    private void drawPrincess(Graphics g, int x, int y) {
        // Robe (Rose)
        g.setColor(new Color(255, 105, 180)); // HotPink
        int[] xDress = {x, x + 20, x + 40};
        int[] yDress = {y, y - 40, y};
        g.fillPolygon(xDress, yDress, 3);
        
        // Corps/Haut (Rose plus foncé)
        g.setColor(new Color(255, 20, 147));
        g.fillRect(x + 15, y - 50, 10, 10);
        
        // Tête (Peau)
        g.setColor(new Color(255, 224, 189));
        g.fillOval(x + 12, y - 65, 16, 16);
        
        // Cheveux (Jaune/Blond)
        g.setColor(new Color(255, 215, 0));
        g.fillArc(x + 10, y - 67, 20, 20, 0, 180);
        // Cheveux longs
        g.fillRect(x + 10, y - 60, 4, 20);
        g.fillRect(x + 26, y - 60, 4, 20);

        // Couronne (Or)
        g.setColor(new Color(255, 223, 0));
        int[] xCrown = {x + 12, x + 16, x + 20, x + 24, x + 28};
        int[] yCrown = {y - 65, y - 70, y - 65, y - 70, y - 65};
        g.fillPolygon(xCrown, yCrown, 5);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Ciel Mario
        g.setColor(new Color(92, 148, 252));
        g.fillRect(0, 0, getWidth(), getHeight());

        // Sol Mario
        g.setColor(new Color(200, 76, 12));
        g.fillRect(0, getHeight() - 40, getWidth(), 40);
        g.setColor(new Color(0, 168, 0)); // Ligne verte
        g.fillRect(0, getHeight() - 45, getWidth(), 5);

        // Château à droite et Princesse
        drawCastle(g, getWidth() - 150, getHeight() - 45);
        drawPrincess(g, getWidth() - 190, getHeight() - 45);

        // Dessin du Titre Animé
        g.setColor(Color.WHITE); // Titre en blanc pour ressortir sur le ciel bleu
        // Ombre du titre
        g.setFont(new Font("Verdana", Font.BOLD, 30));
        g.setColor(Color.BLACK);
        g.drawString("JEU DU FIL", 152, 102 + animY);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Verdana", Font.BOLD, 30));
        g.drawString("JEU DU FIL", 150, 100 + animY);

        // Dessin du Meilleur Score
        g.setColor(Color.WHITE); // Score en blanc pour lisibilité
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Meilleur Score : " + Position.getHighScore(), 160, 380);
    }
}