package multitask2.model.games;

import com.github.forax.zen.KeyboardEvent.Key;
import multitask2.controller.Input;
import multitask2.model.Game;

public class Jump implements Game{
    private static final double width = 50;
    private static final double height = 25;
    private static final double speedScroll = 10;
    private static final double distanceBetweenEachHole = 75;
    private static final double taille_hole = 20;
    private static final double gravity = 10;
    private static final double y_bar = height - (height/4);
    private static final double forceJump = 15.0;
    
    public static double width() { return width; }
    public static double height() { return height; }
    
    public record Hole(double x_debut, double x_fin){
        private Hole moveHole(double dt, double diff){
            double dx = dt * (speedScroll + diff * 0.2);
            return new Hole(x_debut - dx, x_fin - dx);
        }
        private Hole replaceHole(){
            return new Hole(distanceBetweenEachHole, distanceBetweenEachHole+taille_hole);
        }
    }
    
    public record Joueur(double x, double y, boolean isOnGround, double velocityY){
        private Joueur velocityUpdate(){
            return new Joueur(x, y, false, forceJump);
        }
        private Joueur jump(double dt){
            double velo = velocityY;
            double new_y = y;
            boolean ground;
            velo = velo - (gravity * dt);
            new_y = new_y + (velo * dt);
            ground = false;
            if(new_y <= y_bar) {
                new_y = y_bar;
                ground = true;
                velo = 0;
            }
            return new Joueur(x, new_y, ground, velo);
        }
    }
    
    private Hole hole;
    private Joueur joueur;
    
    public Jump(){
        joueur = new Joueur(30, y_bar, true, 0);
        hole = new Hole(distanceBetweenEachHole, distanceBetweenEachHole+taille_hole);
    }
    
    @Override
    public boolean update(double dt, Input input, double difficulty) {
        Game.checkInput(dt, input, difficulty);
        
        readInput(input);
        joueur = joueur.jump(dt);
        hole = hole.moveHole(dt, difficulty);
        return checkBorder();
    }
    
    private void readInput(Input input) {
        if(input.isKeyJustPressed(Key.SHIFT) && joueur.isOnGround){
            joueur = joueur.velocityUpdate();
        }
    }
    
    private boolean checkBorder(){
        if(joueur.isOnGround && ((hole.x_debut < joueur.x) && (joueur.x < hole.x_fin )))
            return false;
        if(hole.x_fin <= 0)
            hole = hole.replaceHole();
        return true;
    }
}
