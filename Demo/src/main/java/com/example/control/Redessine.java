package com.example.control;

import com.example.view.Affichage;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** La tâche responsable du rafraîchissement de l'affichage */
public class Redessine implements ActionListener {

  /** Fréquence de rafraissement = 1/20e (50ms) */
  public static final int DELAY = 50;

  /* l'affichage */
  private final Affichage monAffichage;

  /** Constructeur */
  public Redessine(Affichage a) {
    monAffichage = a;
  }

  /** Demande à l'interface de se redessiner. Appelé par le Timer. */
  @Override
  public void actionPerformed(ActionEvent e) {
    monAffichage.revalidate();
    monAffichage.repaint();
  }
}