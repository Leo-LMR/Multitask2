package multitask2.controller;

import java.util.Objects;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.KeyboardEvent.Key;
import com.github.forax.zen.PointerEvent;

import multitask2.view.ScoreView;

public final class ScoreController {
  /** Durée cible d'une image, en secondes (environ 60 images par seconde). */
  private static final double TARGET_DT = 1.0 / 60;
  /** Vue chargée d'afficher l'état courant du modèle. */
  private final ScoreView scoreView;
  /** Contexte graphique utilisé pour récupérer les événements clavier. */
  private final ApplicationContext context;
  /** Indique si la boucle principale doit continuer. */
  private boolean running;
  
  /**
   * Crée un contrôleur associé à la vue du menu et au contexte graphique
   * fournis.
   *
   * @param menuView  vue du menu à redessiner à chaque image
   * @param context   contexte dans lequel les événements clavier sont récupérés
   */
  public ScoreController (ApplicationContext context, ScoreView scoreView) {
    this.context = Objects.requireNonNull(context);
    this.scoreView = Objects.requireNonNull(scoreView);
    running = false;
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
  public void run() {
	running = true;
	while (running) {
	  var now = System.nanoTime();
	  pollInput();
	  scoreView.render();
	  sleepUntilNextFrame(now);
	}
  }
  /**
   * Vide la file des événements disponibles et transmet les événements clavier à
   * leur traitement. Les événements d'autres types sont consommés sans action
   * particulière.
   */
  private void pollInput() {
    for (var event = context.pollEvent(); event != null; event = context.pollEvent()) {
      switch (event) {
      case KeyboardEvent ke -> handleKey(ke);
      case PointerEvent pe -> handlePointer(pe);
      default -> { }
      }
    }
  }
  
  private void handleKey(KeyboardEvent event) {
    var pressed = event.action() == KeyboardEvent.Action.KEY_PRESSED;
    if (pressed && (event.key() == Key.ESCAPE || event.key() == Key.Q)) {
      running = false;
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
    var location = event.location();
    if (scoreView.isMenuButtonAt(location.x(), location.y())) {
        running = false;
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
        running = false;
      }
    }
  }
}

