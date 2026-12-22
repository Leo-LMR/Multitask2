package multitask2.model.games;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.github.forax.zen.KeyboardEvent.Key;

import multitask2.controller.Input;
import multitask2.model.Game;

public final class Fly implements Game {
  private static final double POSITION_JOUEUR = 0.15;
  private static final double TAILLE_JOUEUR = 0.04;
  private static final double VITESSE_JOUEUR = 0.6;

  private static final double LARGEUR_ROD = 0.02;
  private static final double VITESSE_RODS = 0.4;
  private static final double LONGUEUR_ROD = 0.3;

  private static final double REDUCTION_DELAI = 0.2;
  private static final double DELAI_INITIAL = 2.5;
  private static final double DELAI_MINIMAL = 0.5;

  public record Rod(double x, double yHaut, double yBas) {
    private Rod move(double dt) {
      var dx = dt * VITESSE_RODS;
      return new Rod(x - dx, yHaut, yBas);
    }
  }

  private record Joueur(double y) {
    private Joueur monte(double dt) {
      var dy = dt * VITESSE_JOUEUR;
      return new Joueur(y - dy);
    }
    private Joueur descend(double dt) {
      var dy = dt * VITESSE_JOUEUR;
      return new Joueur(y + dy);
    }
  }

  @Override
  public boolean update(double dt, Input input, double difficulty) {
    Game.checkInput(dt, input, difficulty);
    // TODO
    return true;
  }

}


