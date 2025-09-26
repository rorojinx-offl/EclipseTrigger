package game.derivatives;

import city.cs.engine.*;
import game.templates.Boss;
import game.templates.Player;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;

import java.util.Timer;
import java.util.TimerTask;

 /** Represents the boss entity known as Space Force One - it is the second miniboss of this game. This boss' primary
 * behaviour is to chase player multiple times throughout the battle and then return back to its spawn point after
 * finishing a chase. The boss has health states that activate the chase feature at different health levels. Extends the
  * {@link Boss} class.*/
public class SpaceForceOne extends Boss {
    private float speed; //The speed at which the boss moves
    private Vec2 startPos; //The initial spawn position of the boss
    private float initialX; //Stores the initial x-coordinate of the boss for limiting horizontal movement
    private float horizontalLimit; //The horizontal limit for the boss
    private Body target; //The body of the target that the boss chases (typically the player)
    private boolean isChasing; //Whether the boss is currently chasing the target
    private int chaseTime; //The duration in seconds for which the boss chases the player
    private Timer chaseTimer; //Scheduled timer for scheduling the chase duration
    private GameWorld world; //Reference to the game world in which the boss resides
    private Vec2 offWorldPos; //Off-screen position in the game world that the boss respawns to after a chase, to begin pathfinding and the animation of it returning back to the world
    private boolean returningToSpawn; //Indicates whether the boss is currently returning to its initial spawn point

    //Below are some flags that handle special behaviours triggered at specific health levels
    private boolean chasedAt120; //If health reaches 120 or below, start chasing
    private boolean chasedAt90; //If health reaches 90 or below, chase again
    private boolean chasedAt60; //If health reaches 60 or below, chase again
    private boolean chasedAt30; //If health reaches 30 or below, start chasing as a final attempt

    /** Constructs a new instance of the boss with the specified attributes.
     * @param world The game world in which the boss exists.
     * @param health The initial health of the boss.
     * @param startPos The spawn position of the boss.
     * @param speed The movement speed of the boss.
     * @param target The entity that the boss chases*/
    public SpaceForceOne(GameWorld world, int health, Vec2 startPos, float speed, Body target){
        super(world, health, startPos,8,"assets/sprites/characters/galaxyship.png",new PolygonShape(0.691f,0.272f, 0.688f,0.16f, -0.006f,-0.491f, -0.693f,0.155f, -0.691f,0.269f, -0.356f,0.497f, 0.342f,0.5f, 0.688f,0.294f));

        this.world = world;
        this.speed = speed;
        this.startPos = startPos;
        this.initialX = startPos.x;
        this.horizontalLimit = 11.5f;
        this.target = target;
        this.isChasing = false;
        this.chaseTime = 3;
        this.chaseTimer = new Timer();
        this.offWorldPos = new Vec2(0,20);
        this.returningToSpawn = false;

        this.chasedAt120 = false;
        this.chasedAt90 = false;
        this.chasedAt60 = false;
        this.chasedAt30 = false;

        setGravityScale(0);
        setLinearVelocity(new Vec2(speed,0));

        collisionHandler(); //Handles collisions for the boss

        //Step listener to direct the boss to its initial spawn position, if required
        this.world.addStepListener(new StepListener() {
            @Override
            public void preStep(StepEvent stepEvent) {
                returnToSpawn();
            }

            @Override
            public void postStep(StepEvent stepEvent) {

            }
        });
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
     * will trigger certain behaviour based on certain health thresholds such as chasing the player.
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

            //If health <= 120 and effect hasn't been applied yet, start chasing the player
            if(getHealth() <= 120 && !chasedAt120){
                startChasing(); //Trigger chasing behaviour
                chasedAt120 = true; //Mark this event as handled
            }
            //If health <= 90 and effect hasn't been applied yet, start chasing again
            if(getHealth() <= 90 && !chasedAt90){
                startChasing(); //Trigger chasing behaviour
                chasedAt90 = true; //Mark this event as handled
            }
            //If health <= 60 and effect hasn't been applied yet, start chasing again
            if(getHealth() <= 60 && !chasedAt60){
                startChasing(); //Trigger chasing behaviour
                chasedAt60 = true; //Mark this event as handled
            }
            //If health <= 30 and effect hasn't been applied yet, start chasing the player as a final attempt
            if(getHealth() <= 30 && !chasedAt30){
                startChasing(); //Trigger chasing behaviour
                chasedAt30 = true; //Mark this event as handled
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
        chaseTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                stopChasing(); //Stop chasing after specified duration
            }
        },chaseTime* 1000L);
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
