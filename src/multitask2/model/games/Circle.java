package multitask2.model.games;

public class Circle {
    private final double center = 0;
    private final double radius = 25;
    private final double border = 100;
    
    public record Missile(double x, double y, double speed, boolean hasPassed){
        Missile move(double dx){
            double dt = dx * speed;
            return new Missile(x + dt, y + dt, speed, hasPassed);
        }
    }
}
