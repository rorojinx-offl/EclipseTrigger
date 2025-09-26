package behaviour;

import city.cs.engine.StepEvent;
import city.cs.engine.StepListener;
import city.cs.engine.World;
import game.templates.Bullets;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;

import java.util.ArrayList;
import java.util.List;

/** Manages the behaviour, lifecycle and updates of bullets in the game world.
 * It is responsible for tracking active bullets, spawning new ones, updating their position, cleaning up destroyed
 * bullets, and providing relevant statistics about the bullet.
 */
public class BulletManager {
    private final GameWorld world; //The world where the bullets exist
    private final List<Bullets> activeBullets; //List of all active bullets currently in the game

    /** Constructor to initialise the bullet manager.
     * Registers a step listener to handle bullet updates on each frame.
     * @param world The game world where the bullets exist.
     */
    public BulletManager(GameWorld world){
        this.world = world;
        this.activeBullets = new ArrayList<>();

        //Add a step listener to update active bullets on each frame
        this.world.addStepListener(new StepListener() {
            private long lastUpdateTime = System.nanoTime(); //Records the last updated timestamp from system

            @Override
            public void preStep(StepEvent stepEvent) {
                long currentTime = System.nanoTime(); //Current time in nanoseconds
                float deltaTime = (currentTime - lastUpdateTime) / 1000000000.0f; //Calculate delta time in seconds
                lastUpdateTime = currentTime;

                updateBullets(deltaTime); //Update bullet pipeline based on elapsed time
            }

            @Override
            public void postStep(StepEvent stepEvent) {}
        });
    }

    /** Spawns a new bullet in the game world.
     * Adds the bullet to the active bullets list for future updates.
     * @param owner The owner of the bullet ("player" or "enemy").
     * @param startPos The starting position of the bullet in the game world.
     * @param velocity The velocity vector indicating bullet speed given the direction.
     * @param damage The damage dealt by the bullet when it hits a target.
     * @param size The size of the bullet (radius of circular hitbox).
     * @param imgPath The filepath to the sprite image.*/
    public void spawnBullet(String owner, Vec2 startPos, Vec2 velocity, int damage, float size, String imgPath){
        Bullets bullet = new Bullets(world,owner,startPos,velocity,damage,size,imgPath); //Create new bullet object
        activeBullets.add(bullet); //Add it to the active bullets list.
    }

    /** Iterates through all active bullets and updates their position, state and lifetime.
     * Removes any bullets that are no longer in the world (destroyed or expired).
     * @param deltaTime Time elapsed since last frame (in seconds).
     */
    private void updateBullets(float deltaTime){
        //Iterate backward through the active bullets list to avoid ConcurrentModificationException error
        for(int i = activeBullets.size() - 1; i >= 0; i--){
            Bullets b = activeBullets.get(i);
            b.update(deltaTime); //Update the bullet's lifetime based on elapsed time.

            //Remove the bullet from the list if it no longer exists in the world.
            if(b.getWorld() == null){
                activeBullets.remove(i);
            }
        }
    }

    /** Destroys all bullets currently in the world and clears the active bullets list.
     * Typically called during cleanup operations.
     */
    public void wipeBullets(){
        for(Bullets bu : activeBullets){
            //Destroy the bullet if it is still in the world
            if(bu.getWorld() != null){
                bu.destroy();
            }
        }
        activeBullets.clear(); //Clear list of active bullets.
    }

    /**@return The number of active bullets.*/
    public int getBulletCount(){
        return activeBullets.size();
    }

}
