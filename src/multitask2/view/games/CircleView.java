package multitask2.view.games;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.util.Objects;

import multitask2.model.games.Circle;

/**
 * Vue graphique du mini-jeu {@link Circle} : dessine le cercle, son ouverture
 * et les missiles.
 */
public final class CircleView implements GameView {
    
    private final Circle circler;
    
    public CircleView(Circle circler) {
        Objects.requireNonNull(circler);
        this.circler = circler;
        super();
    }
    
    @Override
    public void render(Graphics2D graphics, Rectangle area) {
        GameView.checkInput(graphics, circler, area);
        
        var g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        var centerX = area.getCenterX();
        var centerY = area.getCenterY();
        var scale = Math.min(area.width, area.height) * 0.45 / 100;
        
        drawCircle(g, centerX, centerY, scale);
        g.setColor(Color.BLACK);
        for (var m : circler.missiles()) {
            drawMissile(g, m, centerX, centerY, scale);
        }
        g.dispose();
    }
    
    private void drawCircle(Graphics2D g, double centerX, double centerY, double scale) {
        var r = circler.radius() * scale;
        var start = -(circler.border1() + circler.largeur_trou());
        var extent = -(360 - circler.largeur_trou());
        
        g.setColor(new Color(70, 70, 90));
        g.setStroke(new BasicStroke(5, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
        g.draw(new Arc2D.Double(centerX - r, centerY - r, 2 * r, 2 * r, start, extent, Arc2D.OPEN));
    }
    
    private static void drawMissile(Graphics2D g, Circle.Missile m, double centerX, double centerY, double scale) {
        var length = 10;
        var half = 6;
        var cos = Math.cos(Math.toRadians(m.angle()));
        var sin = Math.sin(Math.toRadians(m.angle()));
        
        var tipX = centerX + m.distance() * scale * cos;
        var tipY = centerY + m.distance() * scale * sin;
        var baseX = tipX + length * cos;
        var baseY = tipY + length * sin;
        
        int[] xs = {(int) tipX, (int) (baseX - half * sin), (int) (baseX + half * sin)};
        int[] ys = {(int) tipY, (int) (baseY + half * cos), (int) (baseY - half * cos)};
        g.fillPolygon(xs, ys, 3);
    }
}