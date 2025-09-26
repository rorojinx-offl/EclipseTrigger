package system;
import game.templates.Player;
import org.jbox2d.common.Vec2;

/** Utility class to enforce movement boundaries in the game world.
 * Ensures that the player stays within the world and does not go off the world.*/
public class BoundaryUtil {
    private final float hLimit; //Horizontal boundary limit
    private final float vLimit; //Vertical Boundary Limit to enforce player area limit

    /** Constructor to initialise the utility with boundary limits.
     * @param hLimit Maximum x-coordinate boundary.
     * @param vLimit Maximum y-coordinate boundary.
     */
    public BoundaryUtil(float hLimit, float vLimit){
        this.hLimit = hLimit;
        this.vLimit = vLimit;
    }

    /*public static Vec2 clamp(Vec2 position, float hLimit, float vLimit){
        float clampedX = Math.max(-hLimit,Math.min(position.x,hLimit));
        float clampedY = Math.max(-vLimit,Math.min(position.y,vLimit));
        return new Vec2(clampedX,clampedY);
    }*/

    /** Applies the boundary conditions to the player's movement.
     * Prevents movement beyond the specified limits.
     * @param player The player whose movement is to be restricted.
     */
    public void applyBoundary(Player player) {
        Vec2 currentPos = player.getPosition(); //Get the player's current position
        Vec2 currentVelocity = player.getLinearVelocity(); //Get its current velocity

        //Horizontal boundary enforcement
        if (currentPos.x <= -hLimit && currentVelocity.x < 0) {
            currentVelocity = new Vec2(0, currentVelocity.y); //Stop horizontal movement to the left.
        }
        else if (currentPos.x >= hLimit && currentVelocity.x > 0) {
            currentVelocity = new Vec2(0, currentVelocity.y); //Stop horizontal movement to the right.
        }

        //Vertical boundary enforcement
        if (currentPos.y <= -11.5f && currentVelocity.y < 0) {
            currentVelocity = new Vec2(currentVelocity.x, 0); //Stop downward movement if vertical limit reached.
        }

        else if (currentPos.y >= vLimit && currentVelocity.y > 0) {
            currentVelocity = new Vec2(currentVelocity.x, 0); //Stop upward movement if vertical limit reached.
        }

        //Apply velocity changes to restrict boundary violations
        player.setLinearVelocity(currentVelocity);
    }

}
