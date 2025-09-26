package game.derivatives;

import city.cs.engine.*;
import game.templates.Bullets;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;

/** A class that defines the basic features of a player missile. Player missiles extend the {@link Bullets} class as
 * they have very similar behaviours. Handles collision logic and lifetime management.*/
public class PlayerMissile extends Bullets {
    private String owner; //Dictates who issues the missile
    private Vec2 velocity; //Speed of the missile at a given direction
    private int damage; //Damage dealt by the missile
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
     */
    public PlayerMissile(GameWorld world, String owner, Vec2 startPos, Vec2 velocity, int damage, float size, String imgPath) {
        super(world, owner, startPos, velocity, damage, size, imgPath);
        this.world = world;
        this.owner = owner;
        this.velocity = velocity;
        this.damage = damage;
        this.lifetime = 1.5f;

        this.missileShape = new PolygonShape(-0.012f,0.434f, -0.138f,-0.266f, -0.006f,-0.34f, 0.138f,-0.258f, -0.006f,0.434f);
        SolidFixture fixture = new SolidFixture(this,missileShape);
        fixture.setRestitution(0f);
        fixture.setFriction(0f);

        this.missileBody = new BodyImage(imgPath,size);
        this.addImage(missileBody);

        this.setPosition(startPos);
        this.setLinearVelocity(velocity);
        this.setGravityScale(0);

        addCollisionListener();
    }

    /** Missile session model. This method takes care of handling the missile's lifetime and ensure that it is destroyed
     * should it expire.
     * @param deltaTime Time elapsed since last step/frame (in seconds)*/
    public void update(float deltaTime){
        lifetime -= deltaTime; //Decrease lifetime based on elapsed time
        if(lifetime <= 0){
            destroy(); //Remove missile if its lifetime has expired
        }
    }
}
