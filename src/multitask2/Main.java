package multitask2;

import java.util.function.Function;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.github.forax.zen.Application;
import com.github.forax.zen.ApplicationContext;
import multitask2.controller.Controller;
import multitask2.controller.EndController;
import multitask2.controller.MenuController;
import multitask2.controller.ScoreController;
import multitask2.model.Game;
import multitask2.model.Model;
import multitask2.model.games.Balance;
import multitask2.model.games.Fly;
import multitask2.model.games.Avoid;
import multitask2.model.games.Jump;
import multitask2.model.games.Touch;
import multitask2.model.games.Circle;
import multitask2.view.EndView;
import multitask2.view.GeneralView;
import multitask2.view.MenuView;
import multitask2.view.ScoreView;
import multitask2.view.Viewers;
import multitask2.view.games.*;

/**
 * Point d'entrée de l'application de mini-jeux multitâches.
 *
 * <p>
 * Cette classe crée l'interface graphique, le modèle partagé par les mini-jeux,
 * le menu du jeu et le contrôleur qui orchestre les mises à jour et le rendu. 
 * Elle enregistre les mini-jeux avec leur vue respective.
 * </p>
 */
public final class Main {
    
    /**
     * Constructeur privé afin d'empêcher l'instanciation de cette classe
     * utilitaire.
     */
    private Main() {
        super();
    }
    
    /**
     * Lance la boucle de l'application graphique.
     *
     * @param args arguments de la ligne de commande ; ils ne sont pas utilisés
     *             actuellement
     */
    public static void main(String[] args) {
        Application.run(GeneralView.BACKGROUND, Main::menu);
    }
    
    public static void menu(ApplicationContext context) {
      try {
    	var menuView = new MenuView(context);
    	var running = true;
    	while (running) {
    	  switch (new MenuController(context, menuView).run()) {
    	  case START -> game(context);
    	  case SCORE -> new ScoreController(context, new ScoreView(context)).run();
    	  case QUIT -> running = false;
    	  }
    	}
      } finally {
        context.dispose();
      }
    }

    /**
     * Construit les composants de la partie et exécute le contrôleur jusqu'à la fin
     * du jeu. <br>
     * Le contexte graphique est libéré même si l'exécution du contrôleur se termine
     * à la suite d'une exception.
     *
     * @param context contexte graphique fourni par la bibliothèque Zen
     */
    private static void game(ApplicationContext context) {
        var replay = true;
        while (replay) {
            var model = new Model();
            var viewers = new Viewers();
            challenge(model, viewers);
            
            var view = new GeneralView(context, viewers);
            var controller = new Controller(model, view, context);
            controller.run();
            
            var endView = new EndView(context, model.time());
            var endController = new EndController(context, endView);
            replay = endController.run() == EndController.Choice.REPLAY;
        }
    }
    
    private static void challenge(Model model, Viewers viewers) {
	  List<Runnable> games = new ArrayList<>(List.of(
	      () -> addGame(model, viewers, new Balance(), 0, BalanceView::new),
	      () -> addGame(model, viewers, new Avoid(), 0, AvoidView::new),
	      () -> addGame(model, viewers, new Touch(), 0, TouchView::new),
	      () -> addGame(model, viewers, new Fly(), 0, FlyView::new),
	      () -> addGame(model, viewers, new Jump(), 0, JumpView::new),
	      () -> addGame(model, viewers, new Circle(), 0, CircleView::new)));
	  Collections.shuffle(games);
	  games.stream()
	  	   .limit(3)
	  	   .forEach(Runnable::run);
	}
    /**
     * Enregistre un mini-jeu dans le modèle et associe à cette instance sa vue
     * graphique.
     *
     * @param <G>     type concret du mini-jeu
     * @param model   modèle auquel ajouter le mini-jeu
     * @param viewers registre dans lequel enregistrer sa vue
     * @param game    instance du mini-jeu à enregistrer
     * @param time    temps, en secondes depuis le début de la partie, auquel
     *                activer le mini-jeu
     * @param factory fonction construisant une vue à partir de l'instance du
     *                mini-jeu
     */
    private static <G extends Game> void addGame(Model model, Viewers viewers, G game, int time,
                                                 Function<G, GameView> factory) {
        model.addGame(game, time);
        viewers.addGame(game, factory.apply(game));
    }
}
