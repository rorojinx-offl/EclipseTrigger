package game.derivatives;

import behaviour.MissileManager;
import city.cs.engine.*;
import game.templates.Boss;
import game.templates.Player;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;

import java.awt.*;
import java.util.TimerTask;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

 /** Represents the boss entity knows in English as the "Rogue of Space" - it is the final boss of this game. This boss
 * has advanced behaviour such as chasing the player, return to its spawn point after chase, perform missile-based
 * attacks and automatically replenish health after losing a set amount of health (the first three features are an
 * amalgamation of the SpaceForceTwo and SpaceForceOne bosses). The boss operates with defined health states that
 * trigger unique abilities or behaviours during gameplay. Extends the {@link Boss} class.*/
public class AntarikshasyaRaakshasaah extends Boss {
    private float speed; //The speed at which the boss moves
    private Vec2 startPos; //The initial spawn position of the boss
    private float initialX; //Stores the initial x-coordinate of the boss for limiting horizontal movement
    private float horizontalLimit; //The horizontal limit for the boss
    private Body target; //The body of the target that the boss chases (typically the player)
    private boolean isChasing; //Whether the boss is currently chasing the target
    private int chaseTime; //The duration in seconds for which the boss chases the player
    private Vec2 offWorldPos; //Off-screen position in the game world that the boss respawns to after a chase, to begin pathfinding and the animation of it returning back to the world
    private boolean returningToSpawn; //Indicates whether the boss is currently returning to its initial spawn point
    private GameWorld world; //Reference to the game world in which the boss resides
    private MissileManager missileManager; //Manages the missiles fired by the boss
    private ScheduledExecutorService executor; //Scheduled executor service for periodic boss actions

    //Below are some flags that handle special behaviours triggered at specific health levels
    private boolean chasedAt250; //If health reaches 250 or below, start chasing
    private boolean chasedAt175; //If health reaches 175 or below, start chasing again
    private boolean refillHealthAt150; //If health reaches 150 or below, replenish health
    private boolean chasedAt50; //If health reaches 50 or below, start chasing as a final attempt.
    //The above flags ensure that these events happen ONCE throughout the entire battle

    /** Constructs a new instance of the boss with the specified attributes.
     * @param world The game world in which the boss exists.
     * @param health The initial health of the boss.
     * @param startPos The spawn position of the boss.
     * @param speed The movement speed of the boss.
     * @param target The entity that the boss chases*/
    public AntarikshasyaRaakshasaah(GameWorld world, int health, Vec2 startPos, float speed, Body target){
        super(world,health,startPos,10,"assets/sprites/characters/finalboss.png",new PolygonShape(-0.244f,0.496f, -0.476f,0.026f, -0.042f,-0.494f, 0.042f,-0.494f, 0.478f,0.01f, 0.244f,0.496f, -0.234f,0.5f));

        this.world = world;
        this.speed = speed;
        this.target = target;
        this.startPos = startPos;
        this.initialX = startPos.x;
        this.horizontalLimit = 11.5f;
        this.isChasing = false;
        this.chaseTime = 3;
        this.executor = Executors.newScheduledThreadPool(2);
        this.offWorldPos = new Vec2(0,20);
        this.returningToSpawn = false;

        this.chasedAt250 = false;
        this.chasedAt175 = false;
        this.refillHealthAt150 = false;
        this.chasedAt50 = false;

        setGravityScale(0);
        setLinearVelocity(new Vec2(speed,0));

        this.missileManager = world.getMissileManager();

        /*Periodic time task that spawns missiles at fixed intervals. The missiles are only spawned if the boss is not
        * currently chasing the player. The schedule starts on the level's initialisation and repeats every 500ms.*/
        executor.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                //If the boss isn't chasing then randomly fire these missiles.
                if(!isChasing) {
                    missileManager.randomlySpawnMissiles(getPosition());
                }
            }
        },0,500, TimeUnit.MILLISECONDS);

        //Step listener to direct the boss to its initial spawn position, if required
        this.world.addStepListener(new StepListener() {
            @Override
            public void preStep(StepEvent stepEvent) {
                returnToSpawn();
            }

            @Override
            public void postStep(StepEvent stepEvent) {
                /*AWT method to synchronise the graphics state on systems where synchronous rendering is unsupported out
                * of the box such as Unix/Linux systems*/
                Toolkit.getDefaultToolkit().sync();
            }
        });

        collisionHandler(); //Handles collisions for the boss
    }

    /** Handles predominant horizontal movement of the boss.*/
    public void movementRule(){
        if(!isChasing){
            Vec2 position = getPosition(); //Get current position of enemy

            //If enemy reaches either of the horizontal boundaries, reverse its direction
            if (position.x+4 > initialX + horizontalLimit || position.x-4 < initialX - horizontalLimit){
                setLinearVelocity(new Vec2(-getLinearVelocity().x,0));
            }
        }
    }

    /** Called to immediately stop the movement of the boss*/
    private void cancelMovement(){
        setLinearVelocity(new Vec2(0,0));
    }

    /** Handles the boss behaviour when it takes damage. This method overrides the superclass' default damage handling
     * method to define specific behaviour for this boss when it takes damage. Overall the boss should not be in the
     * process of chasing a player in order for the damage dealt to be valid. On top of this, if the boss is alive, it
     * will trigger certain behaviour based on certain health thresholds such as chasing the player or refilling its own
     * health.
     * @param damage The amount of damage dealt to the boss.*/
    @Override
    public void damageHandler(int damage){
        /*Overall, if the boss isn't chasing, enable the basic damage handling (i.e. deducting health and getting
        * destroyed if health depletes)*/
        if(!isChasing) {
            super.damageHandler(damage);
        }

        // Only apply movement logic if it's still alive and still isn't chasing
        if (this.getHealth() > 0 && !isChasing) {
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

            //If health <= 250 and effect hasn't been applied yet, start chasing the player
            if(getHealth() <= 250 && !chasedAt250){
                startChasing(); //Trigger chasing behaviour
                chasedAt250 = true; //Mark this event as handled
            }
            //If health <= 175 and effect hasn't been applied yet, start chasing again
            if(getHealth() <= 175 && !chasedAt175){
                startChasing(); //Trigger chasing behaviour
                chasedAt175 = true; //Mark this event as handled
            }
            //If health <= 150 and health hasn't been refilled yet, refill the boss health
            if(getHealth() <= 150 && !refillHealthAt150){
                setHealth(300); //Refill health to 300
                refillHealthAt150 = true; //Mark this event as handled
            }
            //If health <= 50 and effect hasn't been applied yet, start chasing player as a final attempt
            if(getHealth() <= 50 && !chasedAt50){
                startChasing(); //Trigger chasing behaviour
                chasedAt50 = true; //Mark this event as handled
            }
        }
    }

    /** Initiates the boss' chasing behaviour. When this method is invoked, the boss will actively pursue the target.
     * This method cancels any ongoing movement or actions, begins the chase, and schedules the chasing behaviour to
     * stop automatically after a defined duration.*/
    public void startChasing(){
        isChasing = true; //Set the flag to indicate the boss is currently chasing the target
        cancelMovement(); //Cancel any existing movement rules to focus on chasing

        chasePlayer(); //Begin chasing the player

        //Schedule a task to automatically stop chasing after the defined chase duration.
        executor.schedule(new TimerTask() {
            @Override
            public void run() {
                stopChasing(); //Stop chasing after specified duration
            }
        },chaseTime* 1000L, TimeUnit.MILLISECONDS);
    }

    /** Ends the boss' chasing behaviour and resets it to a non chasing state. It stops the state of chasing by setting
     * its flag {@link #isChasing} to false, resetting the boss' angular changes and moving the boss to an off-screen
     * position to initiate return to the spawn point. Then the {@link #returnToSpawn()} method is called to direct the
     * boss back to its spawn position.*/
    private void stopChasing(){
        isChasing = false; //Set the flag to indicate that the boss is no longer chasing the target
        setAngle(0); //Reset the boss' angle back to its original orientation
        setAngularVelocity(0); //Prevent any accidental rotational movement of the boss
        //Move the boss to the off-screen position; this marks the starting point of its return-to-spawn path
        setPosition(offWorldPos);
        returningToSpawn = true; //Mark that the boss is currently in the process of returning to its spawn location
        returnToSpawn(); //Begin the return-to-spawn procedure by calling this method
    }

    /** This method calculates the movement direction between the boss' current position ({@link #offWorldPos} assumed)
     * and the start position ({@link #startPos}). If the boss is far from its spawn position, it pathfinds back towards
     * the spawn location by setting its velocity in the correct direction. Once the boss is at a tiny distance from the
     * initial spawn point, it will snap exactly onto that point and resume its movement rule.*/
    private void returnToSpawn(){
        float pathfindSpeed = 4f; //Speed used for pathfinding back to the spawn point

        //Check if the boss has been authorised to return to spawn by stopChasing()
        if(returningToSpawn){
            Vec2 currentPos = getPosition(); //Retrieve current position of the boss
            /*Calculate direction vector from the current position to the spawn location by subtracting startPos vector
            * and currentPos vector*/
            Vec2 direction = startPos.sub(currentPos);
            float distance = direction.length(); //Find the length of this direction vector

            //If the boss is far enough from the spawn position, continue pathfinding
            if(distance > 0.5f){
                direction.normalize(); //Normalise the vector to eliminate the effect of magnitude and maintain direction
                //To get the boss to start pathfinding at a constant speed we use velocity = direction x speed
                setLinearVelocity(direction.mul(pathfindSpeed));
            }
            else{
                //If the boss is close enough to the spawn position, then snap it to the exact spawn point
                setPosition(startPos);
                setLinearVelocity(new Vec2(speed,0)); //Continue horizontal movement
                returningToSpawn = false; //Mark that the boss has finished pathfinding
            }
        }
    }

    /** Adjusts the boss' velocity to chase the target (the player). The method calculates the direction vector from the
     * boss to the target and sets the boss' velocity to move towards the target at a predefined speed. The method
     * ensures that the chasing behaviour is only applied when authorised to and that the target is valid.*/
    private void chasePlayer(){
        //Ensure that the boss has been authorised to chase
        if(isChasing) {
            //Validate that the target is not null and is currently in the game world
            if (target != null && target.getWorld() != null) {
                /*Calculate direction vector from the target's position to the boss' position by subtracting target.getPosition() vector
                 * and this.getPosition vector*/
                Vec2 direction = target.getPosition().sub(getPosition());
                direction.normalize(); //Normalise vector to eliminate the effect of magnitude and maintain direction
                float maxHomingSpeed = 17f; //Define the boss' maximum homing speed as it chases the target

                //To get the boss to start pathfinding at a constant speed we use velocity = direction x speed
                Vec2 newVelocity = direction.mul(maxHomingSpeed);
                setLinearVelocity(newVelocity);
            }
        }
    }

    /** Configures the collision behaviour for the boss. This method adds a collision listener to the boss so that it
     * can detect and respond to collisions with other game entities. Upon colliding with the target (player), the boss
     * inflicts fatal damage on the target in one hit and destroys itself.*/
    private void collisionHandler(){
        this.addCollisionListener(new CollisionListener() {
            @Override
            public void collide(CollisionEvent e) {
                //Check if the colliding body is a target.
                if(e.getOtherBody() == target){
                    //Verify that the target is a player.
                    if(target instanceof Player){
                        //Inflict total damage to player by reducing its health to 0; this is a one-hit kill
                        ((Player) target).damageHandler(((Player) target).getHealth());
                        //Self-destruct the boss
                        destroy();
                    }
                }
            }
        });
    }

     public float getSpeed() {
         return speed;
     }
 }
