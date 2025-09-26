package behaviour;

import city.cs.engine.StepEvent;
import city.cs.engine.StepListener;
import game.derivatives.Missile;
import game.derivatives.PlayerMissile;
import game.templates.Bullets;
import game.templates.Player;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Manages operations related to missiles in the game, including spawning, updating and clearing them. This class is
 * responsible for handling both enemy missiles and player missiles. It acts as a step listener to update the missiles
 * and update the missiles during the game loop.
 */
public class MissileManager extends BulletManager {
    private final GameWorld world; //The game world associated with this missile manager.
    private final List<Missile> activeMissiles; //A list of active enemy missiles currently in the game.
    private final Random random; //Random object used for randomising missile spawns.
    private Player target; //Reference to the player object, which is the target of the enemy missiles.
    private PlayerMissile pm; //Reference to the player missile.
    private boolean playerMissileLogged; //Keeps track of whether the log message of the spawn of the player missiles has been issued, to prevent it from printing infinitely

    /**
     * Constructs a MissileManager linked to the specified game world.
     *
     * @param world The game world in which missiles will be managed.
     */
    public MissileManager(GameWorld world) {
        super(world);
        this.world = world;
        this.activeMissiles = new ArrayList<>();
        this.random = new Random();
        this.target = world.getPlayer();
        this.playerMissileLogged = false;

        //Adds a step listener to the game world for updating missile states on each frame
        world.addStepListener(new StepListener() {
            private long lastUpdateTime = System.nanoTime();

            @Override
            public void preStep(StepEvent stepEvent) {
                //Calculate elapsed time from last frame
                long currentTime = System.nanoTime();
                float deltaTime = (currentTime - lastUpdateTime) / 1000000000.0f;
                lastUpdateTime = currentTime;

                //Update missiles
                updateMissiles(deltaTime);
                updatePlayerMissile(deltaTime);
            }

            @Override
            public void postStep(StepEvent stepEvent) {

            }
        });
    }

    /**
     * Spawns an enemy missile at the specified position with the given velocity, damage and size.
     *
     * @param startPos The spawn position of the missile.
     * @param velocity The initial velocity of the missile.
     * @param damage   The damage this missile deals.
     * @param size     The size of the missile.
     */
    public void spawnMissile(Vec2 startPos, Vec2 velocity, int damage, float size) {
        //Create missile object and add it to the list
        Missile missile = new Missile(world, "boss", startPos, velocity, damage, size, "assets/sprites/props/missileInbound.png", target);
        activeMissiles.add(missile);
    }

    /**
     * Spawns a player missile at the specified position with the given velocity, damage and size.
     *
     * @param startPos The spawn position of the missile.
     * @param velocity The initial velocity of the missile.
     * @param damage   The damage this missile deals.
     * @param size     The size of the missile.
     */
    public void spawnPlayerMissile(Vec2 startPos, Vec2 velocity, int damage, float size) {
        //Update the player missile object to instantiate a new player missile
        pm = new PlayerMissile(world, "player", startPos, velocity, damage, size, "assets/sprites/props/homingmissile.png");
    }

    /**
     * Randomly spawns enemy missiles at a given chance per frame
     *
     * @param bossPosition The position of the boss entity
     */
    public void randomlySpawnMissiles(Vec2 bossPosition) {
        //Use random object to create a 10% chance per frame for a missile to spawn
        if (random.nextFloat() < 0.1f) {
            Vec2 startPos = bossPosition.add(new Vec2(0, -4f));
            Vec2 initialVelocity = new Vec2(0, -3);
            spawnMissile(startPos, initialVelocity, world.getPlayer().getMaxHealth()/2, 3f);
        }
    }

    /**
     * Updates the state of all enemy missiles. Removes any expired missiles and handles their destruction
     *
     * @param deltaTime The time elapsed since the last update/frame
     */
    private void updateMissiles(float deltaTime) {
        //Use Iterator for safe access/modification of collection
        Iterator<Missile> missileIterator = activeMissiles.iterator();
        //Iterate through collection
        while (missileIterator.hasNext()) {
            Missile missile = missileIterator.next();
            missile.update(deltaTime); //Update the missile's position and state

            //If the missile is expired (depleted lifetime or collided), remove and destroy it.
            if (missile.isExpired()) {
                missileIterator.remove();
                missile.destroy();
            }
        }
    }

    /**
     * Updates the state of the player's missile, if it has been spawned. Logs a message, if the player missile has
     * not been spawned.
     *
     * @param deltaTime The time elapsed since the last update/frame
     */
    private void updatePlayerMissile(float deltaTime) {
        if (pm != null) {
            //Update the player's missile, if it exists
            pm.update(deltaTime);
            playerMissileLogged = false;
        } else {
            if (!playerMissileLogged) {
                //Log a message only once, when no player missile is present
                System.out.println("Player missile has not been spawned yet.");
                playerMissileLogged = true;
            }
        }
    }
}