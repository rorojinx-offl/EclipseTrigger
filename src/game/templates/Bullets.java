package game.templates;
import city.cs.engine.*;
import city.cs.engine.Shape;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;
import org.jbox2d.dynamics.Filter;

/** A template/blueprint of the basic features of a bullet.
 * Handles collision logic, movement and lifetime management.
 */
public class Bullets extends DynamicBody {
    private int damage; //Damage dealt by the bullet
    private String owner; //Indicates whether the bullet belongs to a "player" or an "enemy"
    private Vec2 velocity; //Speed of a bullet at a given direction
    private float lifetime; //Time given to a bullet before it's destroyed (in seconds)
    private float size; //Size of the bullet
    private boolean destroyed;
    private BodyImage bulletBody; //Bullet sprite
    private GameWorld world;

    /** Constructor to initialise a new bullet.
     * @param world The world the bullets will be used in.
     * @param owner The owner of the bullet ("player" or "enemy").
     * @param startPos Starting position of the bullet.
     * @param velocity Initial velocity of the bullet.
     * @param damage Damage the bullet deals upon collision.
     * @param size Bullet size radius.
     * @param imgPath Path to the image which will be used for the bullet sprite.
     */
    public Bullets(GameWorld world, String owner, Vec2 startPos, Vec2 velocity, int damage, float size, String imgPath){
        super(world);
        this.world = world;
        this.owner = owner;
        this.damage = damage;
        this.velocity = velocity;
        this.size = size;
        this.destroyed = false;
        this.lifetime = 1.8f; //Default bullet lifetime is 1.8 seconds

        //Define basic physical properties of the bullet
        //Shape bulletShape = new CircleShape(size);
        Shape bulletShape = new PolygonShape(-0.034f,0.314f, -0.094f,0.248f, -0.188f,-0.11f, -0.016f,-0.31f, 0.154f,-0.108f, 0.048f,0.25f, -0.002f,0.316f);
        SolidFixture fixture = new SolidFixture(this, bulletShape);
        fixture.setRestitution(0.0f); //Prevent bounciness
        fixture.setFriction(0.0f); //Allow smooth sliding

        //Filter for bullet to dictate what it should collide with
        Filter bulletFilter = new Filter();
        bulletFilter.categoryBits = 0x0002;
        bulletFilter.maskBits = 0x0004 | 0x0008 | 0x0010;
        bulletFilter.set(bulletFilter);

        //Define bullet's image
        this.bulletBody = new BodyImage(imgPath, size);
        this.addImage(bulletBody);

        //Set the initial position and velocity
        this.setPosition(startPos);
        this.setLinearVelocity(velocity);
        this.setGravityScale(0);

        //Add collision handling logic
        addCollisionListener();
    }



    /*Provisional bullet session model for when there isn't frame calculation:
    public void update(){
        lifetime--;

        if(lifetime <= 0){
            destroy();
        }
    }*/

    /** Bullet session model for when there is frame calculation.
     * @param deltaTime Time elapsed since last step/frame (in seconds).
     */
    public void update(float deltaTime){
        lifetime -= deltaTime; //Decrease lifetime based on elapsed time
        if(lifetime <= 0){
            this.destroy(); //Remove bullet if its lifetime has expired.
        }
    }



    /** Adds a collision listener for bullet interactions.
     * Handles damage effects when the bullet collides with either the enemy or player.
     */
    public void addCollisionListener(){
        this.addCollisionListener(new CollisionListener() {
            @Override
            public void collide(CollisionEvent collisionEvent) {
                if(owner.equals("player") && collisionEvent.getOtherBody() instanceof Enemy){
                    //If bullet from a player hits a body belonging to the Enemy type
                    Enemy enemy = (Enemy) collisionEvent.getOtherBody();
                    enemy.damageHandler(damage); //Deduct health in the form of damage taken and deal death where applicable
                    destroy(); //Destroy the bullet after collision
                }
                else if(owner.equals("enemy") && collisionEvent.getOtherBody() instanceof Player){
                    //If bullet from an enemy hits a body belonging to the Player type
                    Player player = (Player) collisionEvent.getOtherBody();
                    player.damageHandler(damage); //Deduct health in the form of damage taken and deal death where applicable
                    //Make sure the player doesn't move during bullet impact.
                    player.setLinearVelocity(new Vec2(0,0));
                    player.setAngularVelocity(0);
                    destroy(); //Destroy the bullet after collision
                }
                else if(owner.equals("player") && collisionEvent.getOtherBody() instanceof Boss){
                    //If bullet from a player hits a body belonging to the Boss type
                    Boss boss = (Boss) collisionEvent.getOtherBody();
                    boss.damageHandler(damage); //Deduct health in the form of damage taken and deal death where applicable
                    boss.setAngularVelocity(0);
                    destroy(); //Destroy the bullet after collision
                }
            }
        });
    }

    /** Destroys the bullet object safely, ensuring that it is not destroyed more than once. To achieve this, a flag
     * has been used to indicate that the bullet has been destroyed already, preventing redundant calls to the superclass'
     * destroy method. Overrides the superclass' destroy method to specifically handle destruction for this object.*/
    @Override
    public void destroy() {
        //Check if the bullet has been destroyed or not
        if(!destroyed){
            destroyed = true; //Mark bullet as destroyed
            super.destroy(); //Call parent method to continue handling default destruction procedure
        }
    }
}
