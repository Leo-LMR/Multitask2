package multitask2.model.games;

import com.github.forax.zen.KeyboardEvent.Key;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import multitask2.controller.Input;
import multitask2.model.Game;

/**
 * Mini-game: move a square to touch targets before their countdown ends.
 */
public final class Touch implements Game {
    /**
     * Side of the player's square, relative to the board's shorter side.
     */
    public static final double PLAYER_SIZE = 0.04;
    /**
     * Side of a target, relative to the board's shorter side.
     */
    public static final double TARGET_SIZE = 0.09;
    
    /**
     * Player speed, in shorter sides per second.
     */
    private static final double PLAYER_SPEED = 0.40;
    /**
     * Time allowed to touch a target, in seconds.
     */
    private static final double TARGET_DURATION = 10;
    /**
     * Time between two targets at difficulty 0, in seconds.
     */
    private static final double BASE_SPAWN_INTERVAL = 6;
    /**
     * Shortest time between two targets, in seconds.
     */
    private static final double MIN_SPAWN_INTERVAL = 1.5;
    /**
     * Seconds removed from the interval per difficulty unit.
     */
    private static final double INTERVAL_DECREASE = 0.3;
    
    /**
     * A target to touch; (x, y) is its center, as fractions of the board.
     */
    public static final class Target {
        private double x;
        private double y;
        private double remainingTime;
        
        private Target(double x, double y) {
            this.x = x;
            this.y = y;
            remainingTime = TARGET_DURATION;
            super();
        }
        
        public double x() {
            return x;
        }
        
        public double y() {
            return y;
        }
        
        public int countdown() {
            return (int) Math.ceil(remainingTime);
        }
        
        private void tick(double dt) {
            remainingTime -= dt;
        }
        
        private boolean isExpired() {
            return remainingTime <= 0;
        }
    }
    
    private final List<Target> targets;
    private final Random random;
    private double playerX;
    private double playerY;
    private double spawnTimer;
    /**
     * Board width, measured in shorter sides.
     */
    private double boardWidth;
    /**
     * Board height, measured in shorter sides.
     */
    private double boardHeight;
    
    public Touch() {
        targets = new ArrayList<>();
        random = new Random();
        playerX = 0.5;
        playerY = 0.5;
        spawnTimer = 1;
        boardWidth = 1;
        boardHeight = 1;
        super();
    }
    
    @Override
    public boolean update(double dt, Input input, double difficulty) {
        Game.checkInput(dt, input, difficulty);
        
        readInput(dt, input);
        targets.removeIf(this::touchesPlayer);
        targets.forEach(target -> target.tick(dt));
        spawnTargets(dt, difficulty);
        return targets.stream().noneMatch(Target::isExpired);
    }
    
    /**
     * Updates the board's shape from its width divided by its height.
     */
    public void setAspectRatio(double ratio) {
        if (ratio <= 0) {
            throw new IllegalArgumentException("The ratio must be positive.");
        }
        boardWidth = ratio > 1 ? ratio : 1;
        boardHeight = ratio > 1 ? 1 : 1 / ratio;
        playerX = keepInside(playerX, toWidthFraction(PLAYER_SIZE));
        playerY = keepInside(playerY, toHeightFraction(PLAYER_SIZE));
        targets.forEach(this::keepTargetInside);
    }
    
    private void keepTargetInside(Target target) {
        target.x = keepInside(target.x, toWidthFraction(TARGET_SIZE));
        target.y = keepInside(target.y, toHeightFraction(TARGET_SIZE));
    }
    
    private double toWidthFraction(double length) {
        return length / boardWidth;
    }
    
    private double toHeightFraction(double length) {
        return length / boardHeight;
    }
    
    /**
     * Moves the player according to the keys being held.
     */
    private void readInput(double dt, Input input) {
        var dirX = (input.isKeyDown(Key.Q) ? -1 : 0) + (input.isKeyDown(Key.D) ? 1 : 0);
        var dirY = (input.isKeyDown(Key.Z) ? -1 : 0) + (input.isKeyDown(Key.S) ? 1 : 0);
        var step = PLAYER_SPEED * dt;
        
        playerX = keepInside(playerX + dirX * toWidthFraction(step), toWidthFraction(PLAYER_SIZE));
        playerY = keepInside(playerY + dirY * toHeightFraction(step), toHeightFraction(PLAYER_SIZE));
    }
    
    private static double keepInside(double center, double size) {
        return Math.clamp(center, size / 2, 1 - size / 2);
    }
    
    private boolean touchesPlayer(Target target) {
        Objects.requireNonNull(target);
        var reach = (PLAYER_SIZE + TARGET_SIZE) / 2;
        return Math.abs(target.x - playerX) * boardWidth <= reach
                && Math.abs(target.y - playerY) * boardHeight <= reach;
    }
    
    private void spawnTargets(double dt, double difficulty) {
        spawnTimer -= dt;
        if (spawnTimer <= 0) {
            spawnTarget();
            spawnTimer = Math.max(MIN_SPAWN_INTERVAL, BASE_SPAWN_INTERVAL - difficulty * INTERVAL_DECREASE);
        }
    }
    
    private void spawnTarget() {
        var x = randomCoordinate(toWidthFraction(TARGET_SIZE));
        var y = randomCoordinate(toHeightFraction(TARGET_SIZE));
        targets.add(new Target(x, y));
    }
    
    private double randomCoordinate(double size) {
        return random.nextDouble(size / 2, 1 - size / 2);
    }
    
    public double playerX() {
        return playerX;
    }
    
    public double playerY() {
        return playerY;
    }
    
    public List<Target> targets() {
        return Collections.unmodifiableList(targets);
    }
}
