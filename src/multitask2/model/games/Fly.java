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
  private static final double GRAVITE = 0.5;
  private static final double POUSSEE = 1.0;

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

  private record Joueur(double y, double vitesseY) {
    private Joueur move(double dt, boolean thrust) {
	  var acceleration = GRAVITE - (thrust ? POUSSEE : 0);
	  var vitesse = vitesseY + acceleration * dt;
	  var position = y + vitesse * dt;
	  if (position >= 1 - TAILLE_JOUEUR) {
        position = 1 - TAILLE_JOUEUR;
        vitesse = 0;
      } else if (position <= 0) {
        position = 0;
        vitesse = 0;
      }
	  return new Joueur(position, vitesse);
	}
  }
  
  private Joueur joueur;
  private final List<Rod> rods;
  private final Random random;
  private double tempsAvantProchaineRod;
  // Largeur du terrain, en hauteurs (donc le ratio largeur / hauteur).
  private double largeurTerrain;
  private boolean versLeHaut;

  public Fly() {
    joueur = new Joueur(0.5, 0);
    rods = new ArrayList<>();
    random = new Random();
    tempsAvantProchaineRod = 1;
    largeurTerrain = 1;
    versLeHaut = false;
  }
  
  @Override
  public boolean update(double dt, Input input, double difficulty) {
    Game.checkInput(dt, input, difficulty);
    
    readInput(input, dt);
    rods.replaceAll(rod -> rod.move(dt));
    rods.removeIf(rod -> rod.x() + LARGEUR_ROD < 0);
    spawnRod(dt, difficulty);
    return rods.stream()
    		   .noneMatch(this::touche);
  }
  
  private void spawnRod(double dt, double difficulty) {
    tempsAvantProchaineRod -= dt;
    if (tempsAvantProchaineRod <= 0) {
      var yHaut = switch (random.nextInt(3)) {
        case 0 -> 0;
        case 1 -> 1 - LONGUEUR_ROD;
        default -> random.nextDouble(0, 1 - LONGUEUR_ROD);
      }; // Pour éviter de gagner trop facilement en se collant en bas ou en haut :)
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
	versLeHaut = input.isKeyDown(Key.SPACE);
    joueur = joueur.move(dt, versLeHaut);
  }
  
  private static double delayBetweenRods(double difficulty) {
    return Math.max(DELAI_MINIMAL, DELAI_INITIAL - difficulty * REDUCTION_DELAI);
  }
  
  private boolean touche(Rod rod) {
    var chevauchementX = rod.x() < POSITION_JOUEUR + TAILLE_JOUEUR && POSITION_JOUEUR < rod.x() + LARGEUR_ROD;
    var chevauchementY = joueur.y() < rod.yBas() && rod.yHaut() < joueur.y() + TAILLE_JOUEUR;
    return chevauchementX && chevauchementY;
  }
  
  //Accesseurs pour la vue
  public double joueurY() { return joueur.y(); }
  public static double joueurX() { return POSITION_JOUEUR; }
  public static double tailleJoueur() { return TAILLE_JOUEUR; }
  public static double largeurRod() { return LARGEUR_ROD; }
  public double largeurTerrain() { return largeurTerrain; }
  public List<Rod> rods() { return Collections.unmodifiableList(rods); }
  public boolean versLeHaut() { return versLeHaut; }
}


