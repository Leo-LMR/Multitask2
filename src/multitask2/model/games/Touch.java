package multitask2.model.games;

import com.github.forax.zen.KeyboardEvent.Key;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import multitask2.controller.Input;
import multitask2.model.Game;

/**
 * Mini-jeu de contact : le joueur déplace un carré et doit toucher chaque cible
 * avant la fin de son compte à rebours.
 *
 * <p>
 * Les touches Z, Q, S et D déplacent le carré. Les cibles apparaissent à des
 * positions aléatoires, et l'intervalle entre deux apparitions diminue avec la
 * difficulté. La partie est perdue dès qu'une cible expire.
 * </p>
 */
public final class Touch implements Game {

  /** Côté du carré du joueur, relativement au petit côté du terrain. */
  private static final double PLAYER_SIZE = 0.04;
  /** Côté d'une cible, relativement au petit côté du terrain. */
  private static final double TARGET_SIZE = 0.09;
  /** Vitesse du joueur, en longueurs du petit côté par seconde. */
  private static final double PLAYER_SPEED = 2;
  /** Temps accordé pour toucher une cible, en secondes. */
  private static final double TARGET_DURATION = 10;
  /** Intervalle entre deux cibles à difficulté nulle, en secondes. */
  private static final double BASE_SPAWN_INTERVAL = 6;
  /** Intervalle minimal entre deux cibles, en secondes. */
  private static final double MIN_SPAWN_INTERVAL = 1.5;
  /** Réduction de l'intervalle par unité de difficulté, en secondes. */
  private static final double INTERVAL_DECREASE = 0.3;

  /**
   * Cible à toucher, définie par la position de son centre et le temps qui lui
   * reste avant d'expirer.
   */
  public static final class Target {
    /** Position horizontale du centre en fraction de la largeur du terrain. */
    private double x;
    /** Position verticale du centre en fraction de la hauteur du terrain. */
    private double y;
    /** Temps restant avant l'expiration, en secondes. */
    private double remainingTime;

    /**
     * Crée une cible à la position donnée, avec un compte à rebours complet.
     *
     * @param x position horizontale du centre, en fraction de la largeur
     * @param y position verticale du centre, en fraction de la hauteur
     */
    private Target(double x, double y) {
      this.x = x;
      this.y = y;
      remainingTime = TARGET_DURATION;
      super();
    }
    
    private final List<Target> targets;
    private final Random random;
    private double playerX;
    private double playerY;
    private double spawnTimer;
    /**
     * Board width, measured in shorter sides.
     */
    private double boardWidth;
    /**
     * Board height, measured in shorter sides.
     */
    private double boardHeight;
    
    public Touch() {
        targets = new ArrayList<>();
        random = new Random();
        playerX = 0.5;
        playerY = 0.5;
        spawnTimer = 1;
        boardWidth = 1;
        boardHeight = 1;
        super();
    }
    
    @Override
    public boolean update(double dt, Input input, double difficulty) {
        Game.checkInput(dt, input, difficulty);
        
        readInput(dt, input);
        targets.removeIf(this::touchesPlayer);
        targets.forEach(target -> target.tick(dt));
        spawnTargets(dt, difficulty);
        return targets.stream().noneMatch(Target::isExpired);
    }

    /**
     * Retourne le compte à rebours à afficher.
     */
    public int countdown() {
      return (int) Math.ceil(remainingTime);
    }

    /**
     * Diminue le temps restant de la cible.
     *
     * @param dt durée à retirer, en secondes
     */
    private void tick(double dt) {
      remainingTime -= dt;
    }
    /**
     * Indique si le compte à rebours de la cible est terminé.
     */
    private boolean isExpired() {
      return remainingTime <= 0;
    }
  }

  /** Cibles présentes sur le terrain. */
  private final List<Target> targets;
  /** Générateur utilisé pour choisir la position des cibles. */
  private final Random random;
  /** Position horizontale du centre du joueur en fraction de la largeur. */
  private double playerX;
  /** Position verticale du centre du joueur en fraction de la hauteur. */
  private double playerY;
  /** Temps restant avant l'apparition de la prochaine cible, en secondes. */
  private double spawnTimer;
  /** Largeur du terrain en longueurs du petit côté. */
  private double boardWidth;
  /** Hauteur du terrain en longueurs du petit côté. */
  private double boardHeight;

  /**
   * Crée un jeu avec le joueur au centre d'un terrain initialement carré, sans
   * aucune cible. La première cible apparaît après environ une seconde de jeu.
   */
  public Touch() {
    targets = new ArrayList<>();
    random = new Random();
    playerX = 0.5;
    playerY = 0.5;
    spawnTimer = 1;
    boardWidth = 1;
    boardHeight = 1;
    super();
  }

  /**
   * Déplace le joueur, retire les cibles touchées, fait avancer les comptes à
   * rebours, fait apparaître les nouvelles cibles, puis vérifie qu'aucune cible
   * n'a expiré.
   *
   * @param dt         durée du pas de simulation en secondes
   * @param input      état des entrées clavier
   * @param difficulty niveau de difficulté
   */
  @Override
  public boolean update(double dt, Input input, double difficulty) {
    Game.checkInput(dt, input, difficulty);

    readInput(dt, input);
    targets.removeIf(this::touchesPlayer);
    targets.forEach(target -> target.tick(dt));
    spawnTargets(dt, difficulty);
    return targets.stream().noneMatch(Target::isExpired);
  }

  /**
   * Met à jour la forme du terrain, puis replace si nécessaire le joueur et les
   * cibles à l'intérieur de ses limites.
   *
   * @param ratio largeur du terrain divisée par sa hauteur
   */
  public void setAspectRatio(double ratio) {
    if (ratio <= 0) {
      throw new IllegalArgumentException("The ratio must be positive.");
    }
    boardWidth = ratio > 1 ? ratio : 1;
    boardHeight = ratio > 1 ? 1 : 1 / ratio;
    playerX = keepInside(playerX, toWidthFraction(PLAYER_SIZE));
    playerY = keepInside(playerY, toHeightFraction(PLAYER_SIZE));
    targets.forEach(this::keepTargetInside);
  }

  /**
   * Replace si nécessaire une cible entièrement à l'intérieur du terrain.
   *
   * @param target cible à replacer
   */
  private void keepTargetInside(Target target) {
    target.x = keepInside(target.x, toWidthFraction(TARGET_SIZE));
    target.y = keepInside(target.y, toHeightFraction(TARGET_SIZE));
  }

  /**
   * Convertit une longueur relative au petit côté en fraction de la largeur.
   *
   * @param length longueur en longueurs du petit côté
   */
  private double toWidthFraction(double length) {
    return length / boardWidth;
  }

  /**
   * Convertit une longueur relative au petit côté en fraction de la hauteur.
   *
   * @param length longueur en longueurs du petit côté
   */
  private double toHeightFraction(double length) {
    return length / boardHeight;
  }

  /**
   * Déplace le joueur selon les touches Z, Q, S et D maintenues, sans le laisser
   * sortir du terrain. Deux touches opposées s'annulent.
   *
   * @param dt    durée du pas de simulation, en secondes
   * @param input état des entrées clavier
   */
  private void readInput(double dt, Input input) {
    var dirX = (input.isKeyDown(Key.Q) ? -1 : 0) + (input.isKeyDown(Key.D) ? 1 : 0);
    var dirY = (input.isKeyDown(Key.Z) ? -1 : 0) + (input.isKeyDown(Key.S) ? 1 : 0);
    var step = PLAYER_SPEED * dt;

    playerX = keepInside(playerX + dirX * toWidthFraction(step), toWidthFraction(PLAYER_SIZE));
    playerY = keepInside(playerY + dirY * toHeightFraction(step), toHeightFraction(PLAYER_SIZE));
  }

  /**
   * Limite la position d'un centre sur un axe pour que l'élément reste
   * entièrement sur le terrain.
   *
   * @param center position du centre sur l'axe, en fraction du terrain
   * @param size   taille de l'élément sur ce même axe, en fraction du terrain
   */
  private static double keepInside(double center, double size) {
    return Math.clamp(center, size / 2, 1 - size / 2);
  }

  /**
   * Détermine si le carré du joueur touche une cible.
   *
   * @param target cible à tester
   */
  private boolean touchesPlayer(Target target) {
    Objects.requireNonNull(target);
    var reach = (PLAYER_SIZE + TARGET_SIZE) / 2;
    return Math.abs(target.x - playerX) * boardWidth <= reach
        && Math.abs(target.y - playerY) * boardHeight <= reach;
  }

  /**
   * Diminue le délai avant la prochaine cible et en fait apparaître une lorsqu'il
   * est écoulé. Le délai suivant diminue avec la difficulté, sans descendre sous
   * l'intervalle minimal. Le nombre de cibles n'est pas limité comme dans le jeu
   * original.
   *
   * @param dt         durée du pas de simulation, en secondes
   * @param difficulty niveau de difficulté global
   */
  private void spawnTargets(double dt, double difficulty) {
    spawnTimer -= dt;
    if (spawnTimer <= 0) {
      spawnTarget();
      spawnTimer = Math.max(MIN_SPAWN_INTERVAL, BASE_SPAWN_INTERVAL - difficulty * INTERVAL_DECREASE);
    }
  }

  /**
   * Ajoute une cible à une position aléatoire, entièrement à l'intérieur du
   * terrain. Elle peut apparaître sur le joueur.
   */
  private void spawnTarget() {
    var x = randomCoordinate(toWidthFraction(TARGET_SIZE));
    var y = randomCoordinate(toHeightFraction(TARGET_SIZE));
    targets.add(new Target(x, y));
  }

  /**
   * Tire au hasard la position d'un centre sur un axe, de sorte que l'élément
   * tienne entièrement sur le terrain.
   *
   * @param size taille de l'élément sur cet axe, en fraction du terrain
   */
  private double randomCoordinate(double size) {
    return random.nextDouble(size / 2, 1 - size / 2);
  }

  public double playerX() {
    return playerX;
  }
  public double playerY() {
    return playerY;
  }
  public static double playerSize () {
	  return PLAYER_SIZE;
  }
  public static double targetSize () {
	  return TARGET_SIZE;
  }

  /**
   * Retourne les cibles actuellement présentes.
   *
   * <p>
   * La liste ne peut pas être modifiée par l'appelant, mais elle reflète les
   * modifications effectuées lors des mises à jour suivantes du jeu.
   * </p>
   */
  public List<Target> targets() {
    return Collections.unmodifiableList(targets);
  }
}
