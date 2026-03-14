package com.example.view;

/** Thread pour animer la capture d'un bonus */
public class AnimationCapture extends Thread {
    
    private Affichage affichage;

    public AnimationCapture(Affichage a) {
        this.affichage = a;
    }

    /** 
     * Exécute l'animation visuelle du score.
     * Le texte monte petit à petit et devient de plus en plus transparent jusqu'à disparaître.
     */
    @Override
    public void run() {
        // Initialisation de l'animation
        affichage.setAnimAlpha(1.0f); // Totalement opaque
        affichage.setAnimYOffset(0);  // Position initiale

        // Boucle d'animation (environ 1 seconde)
        for (int i = 0; i < 20; i++) {
            affichage.setAnimYOffset(affichage.getAnimYOffset() - 2); // Le texte monte
            float newAlpha = affichage.getAnimAlpha() - 0.05f;
            if (newAlpha < 0) newAlpha = 0;
            affichage.setAnimAlpha(newAlpha); // Le texte devient transparent
            
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) { e.printStackTrace(); }
        }
    }
}