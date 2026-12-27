package multitask2.view.games;

import java.awt.*;
import java.util.Objects;

import multitask2.model.games.Fly;

public final class FlyView implements GameView {
	private static final Color JOUEUR_COLOR = new Color(150, 0, 100);
	private static final Color ROD_COLOR = new Color(210, 213, 220);
	private static final double ANGLE_MAX = Math.toRadians(25);
	private static final double ROTATION_STEP = Math.toRadians(2);
	
	private double angle = 0;
	private final Fly fly;
	
	public FlyView(Fly fly) {
	  this.fly = Objects.requireNonNull(fly);
	  super();
	}
	
	@Override
	public void render(Graphics2D graphics, Rectangle area) {
	  GameView.checkInput(graphics, fly, area);
	  fly.setAspectRatio((double) area.width / area.height);
	  updateAngle();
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
      triangle.addPoint(x, y);              // pointe en bas
      triangle.addPoint(x, y + cote);
      triangle.addPoint(x + cote, y + cote / 2);
      
      var transformation = graphics.getTransform();
      graphics.rotate(angle, x + cote / 2.0, y + cote / 2.0);
	  graphics.setColor(JOUEUR_COLOR);
	  graphics.fillPolygon(triangle);
	  graphics.setTransform(transformation);
	}
	private void updateAngle() {
	  var target = fly.versLeHaut() ? -ANGLE_MAX : ANGLE_MAX;
	  var difference = target - angle;
	  var step = Math.min(Math.abs(difference), ROTATION_STEP);
	  angle += Math.copySign(step, difference);
	}

}












