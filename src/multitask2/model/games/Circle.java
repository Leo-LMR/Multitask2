package multitask2.model.games;

import com.github.forax.zen.KeyboardEvent;
import multitask2.controller.Input;
import multitask2.model.Game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Circle {
    private final double center = 0;
    private final double radius = 25;
    private final double border = 100;
    private static final double BASE_SPAWN_INTERVAL = 1.5;
    
    private double spawnTimer;
    private final Random random;
    private final List<Missile> missiles;
    
    public Circle(){
        missiles = new ArrayList<>();
        spawnTimer = 1;
        random = new Random();
        super();
    }
    
    public record Missile(double x, double y, double speed, boolean hasPassed){
        Missile move(double dx){
            double dt = dx * speed;
            return new Missile(x + dt, y + dt, speed, hasPassed);
        }
    }
    
    public record Point(double angle){
        Point moveBorderRight(){
            return new Point((1+angle) % 360);
        }
        Point moveBorderLeft(){
            return new Point(((angle-1)+360) % 360);
        }
    }
    
    private Point border_1 = new Point(0);
    private Point border_2 = new Point(15);
    
    private void readInput(Input input){
        if(input.isKeyDown(KeyboardEvent.Key.A)){
            border_1 = border_1.moveBorderLeft();
            border_2 = border_2.moveBorderLeft();
        }
        if(input.isKeyDown(KeyboardEvent.Key.E)){
            border_1 = border_1.moveBorderRight();
            border_2 = border_2.moveBorderRight();
        }
    }
    
    private void spawnMissiles(double dt, double difficulty){
        var spawnInterval = Math.max(2.0, BASE_SPAWN_INTERVAL - difficulty * 0.1);
        spawnTimer =- dt;
        
        if(spawnTimer < 0 && missiles.size() < 3){
            var speed = random.nextDouble(2,6) + 1;
            var alterne = random.nextBoolean();
            var oppose = random.nextBoolean();
            
            if(alterne){
                var coord_x_random = random.nextDouble(-border, border) + 1;
                if(oppose) missiles.add(new Missile(coord_x_random, -border, speed, false));
                else missiles.add(new Missile(coord_x_random, border, speed, false));
            }
            else{
                var coord_y_random = random.nextDouble(-border, border) + 1;
                if(oppose) missiles.add(new Missile(-border, coord_y_random, speed, false));
                else missiles.add(new Missile(border, coord_y_random, speed, false));
            }
            spawnTimer = spawnInterval;
        }
    }
    
    private void moveMissiles(double dt, double difficulty){
        var dt_fin = dt * (1 - difficulty * 0.1);
        missiles.replaceAll(m -> m.move(dt_fin));
    }
    
    private boolean checkBorder(){
    
    }
}
