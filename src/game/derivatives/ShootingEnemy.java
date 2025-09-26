package game.derivatives;

import behaviour.NPCBulletManager;
import city.cs.engine.World;
import game.templates.Enemy;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;

import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** Class for an enemy that can shoot bullets at regular intervals.
 * Extends the functionality of a basic {@link Enemy}.*/
public class ShootingEnemy extends Enemy {
    private float fireRate; //Time interval between consecutive bullets (in milliseconds)
    private final NPCBulletManager bulletManager; //Manages bullets shot by this enemy.
    private GameWorld world; //World this enemy will be in
    private ScheduledExecutorService executor; //Scheduled executor service for periodic enemy actions

    /** Constructor for the shooting enemy.
     * Initialises the ability to shoot at a specified rate.
     * @param world The world the enemy belongs to.
     * @param health The health of a shooting enemy.
     * @param startPos The spawn location of a shooting enemy.
     * @param fireRate The interval between consecutive bullets.
     * @param bulletManager The bullet manager(NPC bullet manager) dispatched to manage the bullets fired by this enemy.
     */
    public ShootingEnemy(GameWorld world, int health, Vec2 startPos, float fireRate, NPCBulletManager bulletManager){
        super(world,health,startPos);
        this.world = world;
        this.fireRate = fireRate;
        this.bulletManager = bulletManager;

        //Set this enemy to remain stationary
        this.setGravityScale(0);
        this.setLinearVelocity(new Vec2(0,0));
        this.setAngularVelocity(0);

        //Create a scheduled executor service with a thread pool size of 2
        this.executor = Executors.newScheduledThreadPool(2);
        //Schedule the shooting task to run at a fixed rate based on fireRate (in ms)
        executor.scheduleAtFixedRate(() -> {
            //Check if enemy is still part of the game world
            if(getWorld() != null){
                //Perform the shooting action
                shoot();
            }
            else{
                //If the enemy is no longer in the world, shut down the executor
                executor.shutdown();
            }
        },0,(long) fireRate, TimeUnit.MILLISECONDS);
    }

    /** Executes the shooting action by firing a bullet downwards
     */
    public void shoot(){
        Vec2 bulletStartPos = getPosition().add(new Vec2(0,-1.5f)); //Position the bullet below the sprite
        Vec2 bulletVelocity = new Vec2(0,-5); //Velocity in which the bullet travels

        //Dispatch NPC bullet manager to fire the bullet
        synchronized (bulletManager) {
            if (super.getWorld() != null) {
                bulletManager.fireBullet(getWorld(), bulletStartPos, bulletVelocity);
            }
        }

        //Keep the enemy stationary after firing the bullet (recoil control)
        setGravityScale(0);
        setLinearVelocity(new Vec2(0,0));
        setAngularVelocity(0);

    }

    /** Overrides the superclass destroy method to ensure proper cleanup.*/
    @Override
    public void destroy(){
        super.destroy(); //Call the superclass destroy method for default behaviour
        //Along with this, after destruction, the executors must be stopped to ensure memory safety
        executor.shutdownNow();
        executor = null;
    }

    public float getFireRate() {return fireRate;}
}
