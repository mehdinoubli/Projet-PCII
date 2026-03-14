package com.example.main;

import com.example.control.Descendre;
import com.example.control.ReactionClic;
import com.example.control.Redessine;
import com.example.model.Parcours;
import com.example.model.Position;
import com.example.view.Affichage;
import com.example.view.EcranAccueil;
import java.awt.CardLayout;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.JFrame;
import javax.swing.JPanel;

/** La classe principale de ce projet */
public class Main {

    /** La méthode de lancement du programme */
    public static void main(String[] args) {
    JFrame maFenetre = new JFrame("Exercice 1");

    /* Gestion des écrans (CardLayout) - Créé en premier pour être passé à l'affichage */
    CardLayout cardLayout = new CardLayout();
    JPanel container = new JPanel(cardLayout);

    /* Modèle */
    Position p = new Position();

    /* Parcours */
    Parcours parc = new Parcours(p);
    p.setParcours(parc); // Connexion pour les collisions

    /* Affichage - On lui passe l'action pour revenir à l'accueil */
    Affichage a = new Affichage(p, parc, () -> cardLayout.show(container, "ACCUEIL"));
    p.setAffichage(a); // Connexion pour l'animation

    /* Écran d'accueil */
    EcranAccueil accueil = new EcranAccueil(() -> cardLayout.show(container, "JEU"));
    
    container.add(accueil, "ACCUEIL");
    container.add(a, "JEU");
    maFenetre.add(container);

    /* Rafraîchissement de l'affichage (via le thread de l'UI Swing) */
    // Un Timer Swing est la meilleure façon de faire des tâches répétitives pour l'UI
    new javax.swing.Timer(Redessine.DELAY, new Redessine(a)).start();

    /* Moteur physique (exécuté dans un thread séparé) */
    // Un ExecutorService est la façon moderne de gérer les threads pour les tâches de fond
    ScheduledExecutorService physicsExecutor = Executors.newSingleThreadScheduledExecutor();
    physicsExecutor.scheduleAtFixedRate(new Descendre(p), 0, Descendre.DELAY, TimeUnit.MILLISECONDS);

    /* Controleur */
    // Le contrôleur est créé et passé à la vue (l'affichage) pour écouter les clics.
    a.addMouseListener(new ReactionClic(p));

    /* finaliser */
    maFenetre.pack();
    maFenetre.setVisible(true);
    }
}