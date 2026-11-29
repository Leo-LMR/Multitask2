package multitask2.view.games;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;
import java.util.function.IntUnaryOperator;

import multitask2.model.games.Avoid;

/**
 * Vue graphique du mini-jeu {@link Avoid} : dessine les rangées, le joueur et
 * les missiles.
 */
public final class AvoidView implements GameView {
    
    /**
     * État du mini-jeu d'esquive lu pour produire le dessin.
     */
    private final Avoid avoider;
    
    /**
     * Crée une vue associée au mini-jeu fourni.
     *
     * @param avoider mini-jeu dont l'état doit être représenté
     * @throws NullPointerException si {@code avoider} est {@code null}
     */
    public AvoidView(Avoid avoider) {
        Objects.requireNonNull(avoider);
        this.avoider = avoider;
        super();
    }
    
    /**
     * Dessine le bord droit de l'aire de jeu, la position du joueur et tous les
     * missiles présents. Les coordonnées du modèle sont mises à l'échelle pour
     * tenir dans le rectangle fourni.
     *
     * @param graphics contexte graphique à utiliser
     * @param area     zone disponible pour le dessin
     * @throws NullPointerException si {@code graphics}, le jeu associé ou
     *                              {@code area} est nul
     */
    @Override
    public void render(Graphics2D graphics, Rectangle area) {
        GameView.checkInput(graphics, avoider, area);
        
        var scaleX = area.width / Avoid.width();
        var scaleY = area.height * 0.5 / (2 * Avoid.rows());
        IntUnaryOperator rowToY = row -> area.y + (int) (area.height * 0.25) + (int) ((2 * Avoid.rows() - 2 * row - 1) * scaleY);
        
        var platformCenterY = rowToY.applyAsInt(avoider.row());
        var platformHalf = (int) scaleY;
        var platformWidth = 15;
        for (var i = 0; i < Avoid.rows(); i++) {
            var cellY = rowToY.applyAsInt(i) - platformHalf;
            var cellX = area.x + ((area.width - platformWidth) / 2) + 4;
            graphics.setColor(new Color(235, 240, 250));
            graphics.fillRect(cellX, cellY, platformWidth, platformHalf * 2);
            graphics.setColor(new Color(70, 70, 90));
            graphics.drawRect(cellX, cellY, platformWidth - 1, platformHalf * 2 - 1);
        }
        graphics.setColor(new Color(255, 255, 0));
        graphics.fillRect(area.x + ((area.width - platformWidth) / 2)+6, platformCenterY - platformHalf, platformWidth-4, platformHalf * 2);
        
        graphics.setColor(new Color(0, 0, 0));
        for (Avoid.Missile m : avoider.missiles()) {
            int mx = area.x + (int) (m.x() * scaleX);
            int my = rowToY.applyAsInt(m.row());
            int l = 10;
            int h = 6;
            
            int[] x_tab;
            if(!m.goingRight())
                 x_tab  = new int[] {mx, mx + l, mx + l};
            else
                x_tab  = new int[] {mx, mx - l, mx - l};
            
            int[] y_tab = new int[] {my, my + h, my - h};
            graphics.fillPolygon(x_tab, y_tab, 3);
        }
    }
}