package behaviour;

import city.cs.engine.StepEvent;
import city.cs.engine.StepListener;
import city.cs.engine.World;
import game.templates.Bullets;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;
import system.Game;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Manages bullets fired by non-playable characters (NPCs).
 * Extends general bullet management behaviour for NPC-specific logic.*/
public class NPCBulletManager extends BulletManager {
    private final List<Bullets> npcBullets; //Tracks all the NPC bullets currently active.
    private GameWorld world; //Reference to the world in which the NPC bullets will be in

    /** Constructor to initialise bullet manager for a specific world.
     * @param world The game world.
     */
    public NPCBulletManager(GameWorld world){
        super(world); //Call constructor of parent bullet manager class
        this.world = world;
        /*ArrayList chosen to allow the use of an Iterator to easily traverse and remove bullets once used.
        A linked list is another useful dynamic data structure but takes longer to append bullets to the list.*/
        this.npcBullets = new ArrayList<>();

        //Add a step listener to manage bullet updates in each frame
        world.addStepListener(new StepListener() {
            private long lastUpdateTime = System.nanoTime(); //Get system time in nanoseconds

            @Override
            public void preStep(StepEvent stepEvent) {
                long currentTime = System.nanoTime();
                float deltaTime = (currentTime - lastUpdateTime) / 1000000000.0f; //Calculate delta time in secs
                lastUpdateTime = currentTime;

                //Update NPC bullet pipeline based on elapsed time
                updateNPCBullets(deltaTime);
            }

            @Override
            public void postStep(StepEvent stepEvent) {

            }
        });
    }

    /** Fires a bullet from an NPC at a specific position and velocity.
     * @param world The game world.
     * @param position The starting position of the bullet.
     * @param velocity Velocity of the bullet.
     */
    public void fireBullet(GameWorld world, Vec2 position, Vec2 velocity){
        synchronized (npcBullets) {
            Bullets bullet = new Bullets(world, "enemy", position, velocity, 5, 1f, "assets/sprites/props/missileInbound.png");
            npcBullets.add(bullet); //Add NPC bullet to the active list.
        }
    }

    /** Updates active NPC bullets for their movement and cleanup.
     * @param deltaTime Time elapsed since the last update (in seconds)
     */
    public void updateNPCBullets(float deltaTime){
        synchronized (npcBullets) {
            Iterator<Bullets> iterator = npcBullets.iterator(); //Iterator used to easily traverse thru and remove bullets
            //Loop to traverse through active list
            while (iterator.hasNext()) {
                Bullets bullet = iterator.next(); //Set pointer
                bullet.update(deltaTime); //Pass through delta time to bullet session model to calculate bullet lifetime
                //Remove bullets that are out of bounds or have expired.
                if (bullet.getWorld() == null || bullet.getPosition().y < -11.5f || bullet.getPosition().y > 11.5f) {
                    bullet.destroy();
                    iterator.remove();
                }
            }
        }
    }

    /** Clears all NPC bullets from the world and active list
     */
    public void clearNPCBullets(){
        for(Bullets bullet : npcBullets){
            if(bullet.getWorld() != null){
                bullet.destroy();
            }
        }
        npcBullets.clear();
    }
}
