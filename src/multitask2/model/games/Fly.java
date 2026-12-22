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
      return new Joueur(Math.max(0, y - dy));
    }
    private Joueur descend(double dt) {
      var dy = dt * VITESSE_JOUEUR;
      return new Joueur(Math.min(1 - TAILLE_JOUEUR, y + dy));
    }
  }
  
  private Joueur joueur;
  private final List<Rod> rods;
  private final Random random;
  private double tempsAvantProchaineRod;
  /** Largeur du terrain, en hauteurs (donc le ratio largeur / hauteur). */
  private double largeurTerrain;

  public Fly() {
    joueur = new Joueur(0);
    rods = new ArrayList<>();
    random = new Random();
    tempsAvantProchaineRod = 1;
    largeurTerrain = 1;
  }
  
  @Override
  public boolean update(double dt, Input input, double difficulty) {
    Game.checkInput(dt, input, difficulty);
    
    readInput(input, dt);
    rods.replaceAll(rod -> rod.move(dt));
    rods.removeIf(rod -> rod.x() + LARGEUR_ROD < 0);
    spawnRod(dt, difficulty);
    return true;
  }
  
  private void spawnRod(double dt, double difficulty) {
    tempsAvantProchaineRod -= dt;
    if (tempsAvantProchaineRod <= 0) {
      var yHaut = random.nextDouble(0, 1 - LONGUEUR_ROD);
      rods.add(new Rod(largeurTerrain, yHaut, yHaut + LONGUEUR_ROD));
      tempsAvantProchaineRod = delayBetweenRods(difficulty);
    }
  }
  
  /** Appelée par la vue à chaque image. */
  public void setAspectRatio(double ratio) {
    if (ratio <= 0) {
      throw new IllegalArgumentException("The ratio must be positive.");
    }
    largeurTerrain = ratio;
  }
  
  private void readInput(Input input, double dt) {
    if (input.isKeyDown(Key.SPACE)) {
      joueur = joueur.monte(dt);
    } else {
      joueur = joueur.descend(dt);
    }
  }
  
  private static double delayBetweenRods(double difficulty) {
    return Math.max(DELAI_MINIMAL, DELAI_INITIAL - difficulty * REDUCTION_DELAI);
  }
}


