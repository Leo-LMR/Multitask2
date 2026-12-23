package multitask2.model.games;

import com.github.forax.zen.KeyboardEvent;
import multitask2.controller.Input;
import multitask2.model.Game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Circle {
    private static final double OPENING = 15;
    private static final double RADIUS = 25;
    private double border_1 = 0;
    private double border_2 = 15;
    
    private double spawnTimer;
    private final Random random;
    private final List<Missile> missiles;
    
    public Circle(){
        missiles = new ArrayList<>();
        spawnTimer = 1;
        random = new Random();
        super();
    }
    
    public record Missile(double angle, double distance, double speed, boolean hasPassed){
        Missile move(double dt) {
            return new Missile(angle, distance - dt * speed, speed, hasPassed);
        }
    }
    
    private double moveBorderRight(double angle){
        return (1+angle) % 360;
    }
    
    private double moveBorderLeft(double angle){
        return ((angle-1)+360) % 360;
    }
    
    private void readInput(Input input){
        if(input.isKeyDown(KeyboardEvent.Key.A)){
            border_1 = moveBorderLeft(border_1);
            border_2 = moveBorderLeft(border_2);
        }
        if(input.isKeyDown(KeyboardEvent.Key.E)){
            border_1 = moveBorderRight(border_1);
            border_2 = moveBorderRight(border_2);
        }
    }
    
    private void spawnMissiles(double dt, double difficulty){
        double BASE_SPAWN_INTERVAL = 1.5;
        var spawnInterval = Math.max(0.5, BASE_SPAWN_INTERVAL - difficulty * 0.1);
        spawnTimer -= dt;
        
        if (spawnTimer <= 0 && missiles.size() < 3) {
            var speed = random.nextDouble(2, 6) + 1;
            var angle = random.nextDouble(0, 360);
            
            missiles.add(new Missile(angle, 100, speed, false));
            
            spawnTimer = spawnInterval;
        }
    }
    
    private void moveMissiles(double dt, double difficulty){
        var dt_fin = dt * (1 + difficulty * 0.1);
        missiles.replaceAll(m -> m.move(dt_fin));
    }
    
    private boolean isInOpening(double angle){
        if(border_1 <= border_2)
            return angle >= border_1 && angle <= border_2;
        return angle >= border_1 || angle <= border_2;
    }
    
    private boolean checkBorder(){
        if(missiles.stream().anyMatch(m -> !m.hasPassed && m.distance <= RADIUS && !isInOpening(m.angle)))
            return false;
        
        missiles.replaceAll(m -> {
            if(m.distance <= RADIUS && !m.hasPassed)
                return new Missile(m.angle, m.distance, m.speed, true);
            return m;
        });
        
        missiles.removeIf(m -> m.distance <= 3);
        
        return true;
    }
    
    public boolean update(double dt, Input input, double difficulty) {
        Game.checkInput(dt, input, difficulty);
        
        readInput(input);
        spawnMissiles(dt, difficulty);
        moveMissiles(dt, difficulty);
        return checkBorder();
    }
}
