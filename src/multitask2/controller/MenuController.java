package multitask2.controller;

import java.util.Objects;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.KeyboardEvent.Action;
import com.github.forax.zen.PointerEvent;

import multitask2.view.MenuView;

public final class MenuController {
  /** Durée cible d'une image, en secondes (environ 60 images par seconde). */
  private static final double TARGET_DT = 1.0 / 60;
  /** Vue chargée d'afficher l'état courant du modèle. */
  private final MenuView menuView;
  /** État des touches maintenues et nouvellement pressées. */
  private final Input input;
  /** Contexte graphique utilisé pour récupérer les événements clavier. */
  private final ApplicationContext context;
  /** Indique si la boucle principale doit continuer. */
  private boolean running;
  /** Indique si l'on dois commencer les jeux ou pas (donc rester sur le menu ou pas). */
  private boolean startGame;
  
  public MenuController (ApplicationContext context, MenuView menuView) {
    this.context = Objects.requireNonNull(context);
    this.menuView = Objects.requireNonNull(menuView);
    input = new Input();
    running = false;
    startGame = false;
    super();
  }
  public boolean run() {
	running = true;
	while (running) {
	  var now = System.nanoTime();
	  pollInput();
	  handleInput();
	  input.nextFrame();
	  menuView.render();
	  sleepUntilNextFrame(now);
	}
	return startGame;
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

  private void handleKey(KeyboardEvent event) {
    var menuKey = event.key();
    switch (event.action()) {
    case Action.KEY_PRESSED -> input.keyDown(menuKey);
    case Action.KEY_RELEASED -> input.keyUp(menuKey);
    }
  }
  
  private void handlePointer(PointerEvent event) {
    if (event.action() != PointerEvent.Action.POINTER_DOWN) {
        return;
    }
    var location = event.location();
    startGame = menuView.isStartButtonAt(location.x(), location.y());
    if (startGame || menuView.isQuitButtonAt(location.x(), location.y())) {
        running = false;
    }
  }
  
  private void handleInput() {
    if (input.isKeyJustPressed(KeyboardEvent.Key.S) || input.isKeyJustPressed(KeyboardEvent.Key.SPACE)) {
        startGame = true;
        running = false;
    }
    if (input.isKeyJustPressed(KeyboardEvent.Key.Q) || input.isKeyJustPressed(KeyboardEvent.Key.ESCAPE)) {
        running = false;
    }
  }
  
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



