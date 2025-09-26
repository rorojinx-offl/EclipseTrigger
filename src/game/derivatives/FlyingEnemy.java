package game.derivatives;

import city.cs.engine.World;
import game.templates.Enemy;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;

/** Represents a flying enemy with movement logic.
 * Extends {@link Enemy} to use it as template and receive basic attributes/behaviours.
 */
public class FlyingEnemy extends Enemy {
    private float speed; //Speed of movement
    private float initialX; //Starting x-coordinate of the enemy
    private float horizontalLimit; // The movement boundary
    private GameWorld world; //World this enemy will be in

    /**
     * Constructor for a flying enemy.
     *
     * @param world    The world the enemy exists in.
     * @param health   Health of the enemy.
     * @param startPos Starting position of the enemy.
     * @param speed    The speed of movement.
     */
    public FlyingEnemy(GameWorld world, int health, Vec2 startPos, float speed) {
        /*Calls the constructor of superclass and gives the enemy an allocation in the world, defined by the world it
        belongs to, how much health it begins with and its spawn location in the world*/
        super(world, health, startPos);
        this.world = world;
        this.speed = speed;
        this.initialX = startPos.x;
        this.horizontalLimit = 11.5f;

        //Set the enemy to float and only move horizontally
        setGravityScale(0);
        setLinearVelocity(new Vec2(speed, 0));
    }

    /**
     * Method outlining movement logic.
     * Switches direction when reaching horizontal limits
     */
    public void movementRule() {
        Vec2 position = getPosition(); //Get current position of enemy

        //If enemy reaches either of the horizontal boundaries, reverse its direction
        if (position.x > initialX + horizontalLimit || position.x < initialX - horizontalLimit) {
            setLinearVelocity(new Vec2(-getLinearVelocity().x, 0));
        }
    }

    /** Handles the flying enemy's reactions to dealing damage. Overrides the superclass' default damage handling method
     * to define specific behaviour for this enemy when it takes damage. When this enemy is hit, it will not stop  moving
     * and will still continue its course of movement*/
    @Override
    public void damageHandler(int damage) {
        super.damageHandler(damage);
        // Ensure the enemy keeps moving after being hit
        if (this.getHealth() > 0) { // Only apply movement logic if it's still alive
            /*Temporarily disable gravity to enable smoother horizontal movement and prevents the enemy from falling
             * vertically or being affected by external gravity forces.*/
            setGravityScale(0);

            /*Determine the enemy's current horizontal speed:
             * - If the enemy is already moving (velocity.x != 0), preserve its current direction using Math.signum to
             * retain the sign of the velocity for left/right movement, and multiply by the predefined speed.
             *
             * - If the enemy is stationary (velocity.x = 0), set the speed to the default value*/
            float currentSpeed = this.getLinearVelocity().x != 0 ?
                    Math.signum(this.getLinearVelocity().x) * speed : speed;
            setLinearVelocity(new Vec2(currentSpeed, 0)); //Apply the updated linear velocity to the enemy
        }

    }

    public float getSpeed() {return speed;}
}