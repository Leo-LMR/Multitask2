package multitask2.controller;

import java.util.Objects;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.KeyboardEvent.Action;
import com.github.forax.zen.PointerEvent;

import multitask2.view.MenuView;

public final class MenuController {
  public enum Choice { START, SCORE, QUIT }
  /** Durée cible d'une image, en secondes (environ 60 images par seconde). */
  private static final double TARGET_DT = 1.0 / 60;
  /** Vue chargée d'afficher l'état courant du modèle. */
  private final MenuView menuView;
  /** État des touches maintenues et nouvellement pressées. */
  private final Input input;
  /** Contexte graphique utilisé pour récupérer les événements clavier. */
  private final ApplicationContext context;
  
  private Choice choice;
  
  
  /**
   * Crée un contrôleur associé à la vue du menu et au contexte graphique
   * fournis.
   *
   * @param menuView  vue du menu à redessiner à chaque image
   * @param context   contexte dans lequel les événements clavier sont récupérés
   */
  public MenuController (ApplicationContext context, MenuView menuView) {
    this.context = Objects.requireNonNull(context);
    this.menuView = Objects.requireNonNull(menuView);
    input = new Input();
    choice = null;
    super();
  }
  /**
   * Exécute la boucle principale jusqu'à ce que le modèle signale la fin de la
   * partie ou que l'attente entre deux images soit interrompue.
   *
   * <p>
   * À chaque itération, cette méthode calcule le temps écoulé depuis l'image
   * précédente, plafonne ce pas à {@link #MAX_DT}, traite les événements, avance
   * l'état temporel de l'entrée, dessine l'image puis attend si nécessaire pour 
   * approcher la fréquence cible définie par {@link #TARGET_DT}.
   * </p>
   */
  public Choice run() {
	while (choice == null) {
	  var now = System.nanoTime();
	  pollInput();
	  handleInput();
	  input.nextFrame();
	  menuView.render();
	  sleepUntilNextFrame(now);
	}
	return choice;
  }
  
  private void choose (Choice newChoice){
	if (choice == null) {
	  choice = newChoice;
	}
  }
  
  
  /**
   * Vide la file des événements disponibles et transmet les événements clavier à
   * leur traitement. Les événements d'autres types sont consommés sans action
   * particulière.
   */
  private void pollInput() {
    for (var b = true; b;) {
      b = switch (context.pollEvent()) {
      case null -> false;
      case KeyboardEvent ke -> {
        handleKey(ke);
        yield true;
      }
      case PointerEvent pe -> {
    	handlePointer(pe);
    	yield true;
      }
      default -> true;
      };
    }
  }
  
  /**
   * Convertit un événement clavier en mise à jour de l'état des touches.
   *
   * @param event événement clavier à interpréter
   */
  private void handleKey(KeyboardEvent event) {
    var menuKey = event.key();
    switch (event.action()) {
    case Action.KEY_PRESSED -> input.keyDown(menuKey);
    case Action.KEY_RELEASED -> input.keyUp(menuKey);
    }
  }
  
  
  /**
   * S'occupe des évenements souris pour savoir si l'on a cliquer sur les
   * boutons start ou quitter (ou aucun des deux), et modifies les champs 
   * en conséquences
   * 
   * @param event événement clavier à interpréter
   */
  private void handlePointer(PointerEvent event) {
    if (event.action() != PointerEvent.Action.POINTER_DOWN) {
        return;
    }
    var x = event.location().x();
    var y = event.location().y();
    if (menuView.isStartButtonAt(x, y)) {
      choose(Choice.START);
    } else if (menuView.isScoreButtonAt(x, y)){
      choose(Choice.SCORE);
    } else if (menuView.isQuitButtonAt(x, y)) {
      choose(Choice.QUIT);
    }
  }
  
  /**
   * Update les champs startGame et running selon les actions effectuées
   * (dans le cas de l'utilisation du clavier uniquement)
   * => Remplace running = model.update(dt, input) dans Controller.java;
   */
  private void handleInput() {
    if (input.isKeyJustPressed(KeyboardEvent.Key.S) || input.isKeyJustPressed(KeyboardEvent.Key.SPACE)) {
      choose(Choice.START);
    } else if (input.isKeyJustPressed(KeyboardEvent.Key.I)) {
      choose(Choice.SCORE);
    } else if (input.isKeyJustPressed(KeyboardEvent.Key.Q) || input.isKeyJustPressed(KeyboardEvent.Key.ESCAPE)) {
      choose(Choice.QUIT);
    } 
  }
  
  /**
   * Attend la fin de l'intervalle cible d'une image si le traitement courant
   * s'est terminé assez tôt.
   *
   * @param lastTime instant de référence de l'image courante, mesuré par
   *                 {@link System#nanoTime()}
   */
  private void sleepUntilNextFrame(long lastTime) {
    var elapsedTime = (System.nanoTime() - lastTime) / 1_000_000;
    var sleepTime = (long) (TARGET_DT * 1000) - elapsedTime;
    if (sleepTime > 0) {
      try {
        Thread.sleep(sleepTime);
      } catch (InterruptedException e) {
        choose(Choice.QUIT);
      }
    }
  }
}



