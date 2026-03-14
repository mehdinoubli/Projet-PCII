package com.example.control;

import com.example.model.Position;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

/** Le contrôleur sur les clics dans l'affichage */
public class ReactionClic implements MouseListener {
    private final Position position;

    /** Constructeur */
    public ReactionClic(Position p) {
        this.position = p;
    }

    /** Détecte le clic de souris et demande au modèle (Position) d'effectuer un saut. */
    @Override
    public void mouseClicked(MouseEvent arg0) {
        position.jump();
       // monAffichage.repaint(); en réalité, on ne veut pas redessiner l'interface à l'intèrieur d'un controleur
    }

    @Override
    public void mouseEntered(MouseEvent arg0) { }

    @Override
    public void mouseExited(MouseEvent arg0) { }

    @Override
    public void mousePressed(MouseEvent arg0) { }

    @Override
    public void mouseReleased(MouseEvent arg0) { }
}