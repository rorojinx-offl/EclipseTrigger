package game.derivatives;

import city.cs.engine.*;
import game.templates.Bullets;
import game.templates.Player;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;

/** A class that defines the basic features of a missile. Missiles extend the {@link Bullets} class as they have very
 * similar behaviours. Handles collision logic, pathfinding, and lifetime management. */
public class Missile extends Bullets {
    private String owner; //Dictates who issues the missile
    private Vec2 velocity; //Speed of the missile at a given direction
    private int damage; //Damage dealt by the missile
    private Body target; //The body of the target that the missile chases (typically the player)
    private float lifetime; //Time given to a missile before it is destroyed
    private Shape missileShape; //Shape of the missile hitbox
    private BodyImage missileBody; //Missile sprite
    private GameWorld world; //The game world that this missile will operate under.


    /** Constructor to initialise a new bullet.
     * @param world The world the missiles will be used in.
     * @param owner The owner of the missile
     * @param startPos Starting position of the missile.
     * @param velocity Initial velocity of the missile.
     * @param damage Damage the missile deals upon collision.
     * @param size Missile size
     * @param imgPath Path to the image which will be used for the missile sprite.
     * @param target Intended target of the missile (player)
     */
    public Missile(GameWorld world, String owner, Vec2 startPos, Vec2 velocity, int damage, float size, String imgPath, Body target) {
        super(world, owner, startPos, velocity, damage, size, imgPath);
        this.world = world;
        this.owner = owner;
        this.velocity = velocity;
        this.damage = damage;
        this.target = target;
        this.lifetime = 1.5f;

        //Define basic physical properties of the bullet
        this.missileShape = new PolygonShape(-0.152f,0.1f, 0.0f,-0.292f, 0.184f,0.118f, 0.016f,0.312f, -0.152f,0.118f);
        SolidFixture fixture = new SolidFixture(this, missileShape);
        fixture.setRestitution(0.0f); //Prevent bounciness
        fixture.setFriction(0.0f); //Allow smooth sliding

        this.missileBody = new BodyImage(imgPath, size);
        this.addImage(missileBody);

        //Set the initial position and velocity
        this.setPosition(startPos);
        this.setLinearVelocity(velocity);
        this.setGravityScale(0);

        addCollisionListener();
    }

    /** Missile session and pathfinding model. This method takes care of handling the missile's lifetime and ensure that
     * it is destroyed should it expire. It also handles the pathfinding of the missile to the target player, using
     * basic vector math.
     * @param deltaTime Time elapsed since last step/frame (in seconds)*/
    public void update(float deltaTime){
        lifetime -= deltaTime; //Decrease lifetime based on elapsed time
        if(lifetime <= 0){
            destroy(); //Remove missile if its lifetime has expired
        }
        //Validate that the target is not null and is currently in the game world
        if(target != null && target.getWorld() != null){
            /*Calculate direction vector from the target's position to the missile's position by subtracting target.getPosition() vector
            * and this.getPosition vector*/
            Vec2 direction = target.getPosition().sub(getPosition());
            direction.normalize(); //Normalise vector to eliminate the effect of magnitude and maintain direction
            float maxHomingSpeed = 8f; //Define the missile's maximum homing speed as it chases the target

            //To get the missile to start pathfinding at a constant speed we use velocity = direction x speed
            Vec2 newVelocity = direction.mul(maxHomingSpeed);
            setLinearVelocity(newVelocity);
        }
    }

    /** Configures the collision behaviour for the missile. This method adds a collision listener to the missile so that
     * it can detect and respond to collisions with other game entities. Upon colliding with the target (player), the
     * missile inflicts damage and destroys itself on impact.*/
    public void addCollisionListener(){
        this.addCollisionListener(new CollisionListener() {
            @Override
            public void collide(CollisionEvent e) {
                //Check if the colliding body is a target.
                if(e.getOtherBody() == target){
                    //Verify that the target is a player.
                    if(target instanceof Player){
                        ((Player) target).damageHandler(damage);
                        destroy();
                    }
                }
            }
        });
    }

    /** @return If the missile is still in the world or not.*/
    public boolean isExpired(){
        return this.getWorld() == null;
    }

    @Override
    public GameWorld getWorld() {
        return world;
    }
}
