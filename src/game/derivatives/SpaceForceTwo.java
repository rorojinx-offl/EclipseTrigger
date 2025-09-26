package game.derivatives;

import behaviour.MissileManager;
import city.cs.engine.BoxShape;
import game.templates.Boss;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

 /** Represents the boss entity known as Space Force Two - it is the first miniboss of this game. This boss' primary
 * behaviour is to fire homing missiles at the player randomly at a set probability per frame. Extends the {@link Boss}
  * class.*/
public class SpaceForceTwo extends Boss{
    private float speed; //The speed at which the boss moves
    private float initialX; //Stores the initial x-coordinate of the boss for limiting horizontal movement
    private float horizontalLimit; //The horizontal limit for the boss
    private MissileManager missileManager; //Manages the missiles fired by the boss
    private GameWorld world; //Reference to the game world in which the boss resides
    private ScheduledExecutorService executor; //Scheduled executor service for periodic boss actions

    /** Constructs a new instance of the boss with the specified attributes.
     * @param world The game world in which the boss exists.
     * @param health The initial health of the boss.
     * @param startPos The spawn position of the boss.
     * @param speed The movement speed of the boss.*/
    public SpaceForceTwo(GameWorld world, int health, Vec2 startPos, float speed){
        super(world, health, startPos,8,"assets/sprites/characters/starship.png",new BoxShape(1f,1f));
        this.world = world;
        this.initialX = startPos.x;
        this.horizontalLimit = 11.5f;
        this.speed = speed;
        setGravityScale(0);
        setLinearVelocity(new Vec2(speed,0));

        this.missileManager = world.getMissileManager();

        /*Periodic time task that spawns missiles at fixed intervals. The schedule starts on the level's initialisation
        and repeats every 500ms.*/
        this.executor = new ScheduledThreadPoolExecutor(1);
        executor.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                missileManager.randomlySpawnMissiles(getPosition()); //Fire missile randomly
                //Prevent recoil
                setAngle(0);
                setAngularVelocity(0);
            }
        },0,500, TimeUnit.MILLISECONDS);
    }

    /** Handles predominant horizontal movement of the boss.*/
    public void movementRule(){
        Vec2 position = getPosition(); //Get current position of enemy

        //If enemy reaches either of the horizontal boundaries, reverse its direction
        if (position.x+1 > initialX + horizontalLimit || position.x-1 < initialX - horizontalLimit){
            setLinearVelocity(new Vec2(-getLinearVelocity().x,0));
        }
    }

    /** Handles the boss behaviour when it takes damage. This method overrides the superclass' default damage handling
     * method to define specific behaviour for this boss when it takes damage. When this boss is hit, it will not stop
     * moving and will still continue its course of movement*/
    @Override
    public void damageHandler(int damage){
        super.damageHandler(damage); //Inherit the default damage handling
        // Ensure the enemy keeps moving after being hit
        if (this.getHealth() > 0) { // Only apply movement logic if it's still alive
            /*Temporarily disable gravity to enable smoother horizontal movement and prevents the boss from falling
             * vertically or being affected by external gravity forces.*/
            setGravityScale(0);

            /*Determine the boss' current horizontal speed:
             * - If the boss is already moving (velocity.x != 0), preserve its current direction using Math.signum to
             * retain the sign of the velocity for left/right movement, and multiply by the predefined speed.
             *
             * - If the boss is stationary (velocity.x = 0), set the speed to the default value*/
            float currentSpeed = this.getLinearVelocity().x != 0 ?
                    Math.signum(this.getLinearVelocity().x) * speed : speed;
            setLinearVelocity(new Vec2(currentSpeed, 0)); //Apply the updated linear velocity to the boss
        }

    }

    /** Overrides the superclass destroy method to ensure proper cleanup.*/
    @Override
    public void destroy(){
        super.destroy(); //Call the superclass destroy method for default behaviour
        //Along with this, after destruction, the executors must be stopped to ensure memory safety
        executor.shutdownNow();
        executor = null;
    }

     public float getSpeed() {
         return speed;
     }
 }
