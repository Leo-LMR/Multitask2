package multitask2.view.games;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.util.Objects;

import multitask2.model.games.Fly;

public final class FlyView implements GameView {
	private static final Color JOUEUR_COLOR = new Color(150, 0, 100);
	private static final Color ROD_COLOR = new Color(210, 213, 220);

	private final Fly fly;
	public FlyView(Fly fly) {
	  this.fly = Objects.requireNonNull(fly);
	  super();
	}
	
	@Override
	public void render(Graphics2D graphics, Rectangle area) {
	  GameView.checkInput(graphics, fly, area);
	  fly.setAspectRatio((double) area.width / area.height);

	  drawRods(graphics, area);
	  drawJoueur(graphics, area);
	}
	private void drawRods(Graphics2D graphics, Rectangle area) {
	  graphics.setColor(ROD_COLOR);
	  var echelle = area.height;
	  for (var rod : fly.rods()) {
        var x = area.x + (int) (rod.x() * echelle);
        var y = area.y + (int) (rod.yHaut() * echelle);
        var largeur = Math.max(1, (int) (Fly.largeurRod() * echelle));
        var hauteur = (int) ((rod.yBas() - rod.yHaut()) * echelle);
        graphics.fillRect(x, y, largeur, hauteur);
      }
	}
	private void drawJoueur(Graphics2D graphics, Rectangle area) {
	  var echelle = area.height;
	  var x = area.x + (int) (Fly.joueurX() * echelle);
	  var y = area.y + (int) (fly.joueurY() * echelle);
	  var cote = (int) (Fly.tailleJoueur() * echelle);

	  var triangle = new Polygon();
	  if (fly.versLeHaut()) {
	    triangle.addPoint(x + cote / 2, y);   // pointe en haut
	    triangle.addPoint(x, y + cote);
	    triangle.addPoint(x + cote, y + cote);
	  } else {
	    triangle.addPoint(x, y);              // pointe en bas
	    triangle.addPoint(x + cote, y);
	    triangle.addPoint(x + cote / 2, y + cote);
	  }
	  graphics.setColor(JOUEUR_COLOR);
	  graphics.fillPolygon(triangle);
	}
}












