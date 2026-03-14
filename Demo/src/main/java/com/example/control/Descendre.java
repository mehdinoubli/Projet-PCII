package com.example.control;

import com.example.model.Position;

/** Thread qui fait redescendre l'ovale tout seul */
public class Descendre implements Runnable {

    /** Une descente toutes les 50ms */
    public static final int DELAY = 50;
  
    /* Le modèle */
    private final Position position;
  
    /** Constructeur */
    public Descendre(Position p) {
      this.position = p;
    }
  
    /** Applique la physique (gravité, mouvement) au modèle. */
    @Override
    public void run() {
      position.move(); // descend si possible
    }
  }