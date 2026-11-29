package multitask2.view.games;

import multitask2.model.games.Avoid;
import multitask2.model.games.Jump;

import java.awt.*;
import java.util.Objects;

public class JumpView implements GameView{
    private final Jump jumper;
    public JumpView(Jump jumper){
        Objects.requireNonNull(jumper);
        this.jumper = jumper;
    }
    
    @Override
    public void render(Graphics2D graphics, Rectangle area) {
        GameView.checkInput(graphics, jumper, area);
        
        graphics.setClip(area);
        
        var scaleX = area.width / Jump.width();
        var scaleY = area.height / Jump.height();
        
        final int SOL_EPAISSEUR = 10;
        final int JOUEUR_LARGEUR = 30;
        final int JOUEUR_HAUTEUR = 15;
        
        // Le sol
        int solY = area.y + (int)(Jump.y_bar() * scaleY);
        
        // Le joueur
        int joueurX = area.x + (int)(Jump.positionJoueur() * scaleX) - (JOUEUR_LARGEUR / 2);
        int hauteurSaut = (int)((jumper.getJoueurY() - Jump.y_bar()) * scaleY);
        int joueurY = solY - hauteurSaut - (JOUEUR_HAUTEUR / 2) - 9;
        
        // Le trou
        int trouX = area.x + (int)(jumper.getHoleXDebut() * scaleX);
        int trouLargeur = (int)((jumper.getHoleXFin() - jumper.getHoleXDebut()) * scaleX);
        
        graphics.setColor(new Color(37, 3, 3));
        graphics.fillRect(area.x, solY, area.width, SOL_EPAISSEUR);
        
        graphics.setColor(new Color(40, 42, 54));
        graphics.fillRect(trouX, solY, trouLargeur, SOL_EPAISSEUR);
        
        graphics.setColor(new Color(255, 176, 226));
        graphics.fillOval(joueurX, joueurY, JOUEUR_LARGEUR, JOUEUR_HAUTEUR);
    }
}
