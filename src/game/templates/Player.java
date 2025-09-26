package game.templates;
import city.cs.engine.*;
import city.cs.engine.Shape;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;
import system.keyHandler;

/** A template/blueprint of the basic features of a player.
 * Extends DynamicBody to allow the sprite to have physical interactions with the world.
 */
public class Player extends DynamicBody {
    private int health; //Health value of the player
    private int maxHealth; //Maximum health of the player
    private static final Shape playerBox = new BoxShape(1f,1f); //Player hitbox
    private static final BodyImage playerImage = new BodyImage("assets/sprites/characters/ships_3.png",2); //Player sprite
    private GameWorld world; //The world the player belongs to
    private keyHandler khandler; //The key handler that controls this enemy
    private boolean fuelPackCollected; //Boolean flag to check if a fuel pack has been collected
    private boolean missileCollected; //Boolean flag to check if a player missile has been collected

    /** Constructor to create a player with initial properties.
     * @param world The world the player exists in.
     */
    public Player(GameWorld world){
        /* Calls the constructor of superclass and gives the player an allocation in the world, defined by the world it
        belongs to and the physical boundaries for the hitbox in this world*/
        super(world,playerBox);

        //Fixtures to add properties like friction and restitution to the physical body.
        SolidFixture fixture = new SolidFixture(this, playerBox);
        fixture.setRestitution(0.0f);
        fixture.setFriction(1.0f);

        addImage(playerImage);
        this.world = world;
        this.maxHealth = 40;
        this.health = maxHealth;
        this.setGravityScale(0);
        this.khandler = new keyHandler(this);
        this.fuelPackCollected = false;
        this.missileCollected = false;

    }

    /** Logic for handling damage taken by the player.
     * Reduces health of the enemy upon collision and destroys it upon depletion or deficit of health.
     * @param damage Amount of damage the player takes.
     */
    public void damageHandler(int damage){
        //Player will remain still upon taking damage
        this.setLinearVelocity(new Vec2(0,0));
        this.setAngularVelocity(0);

        //Decrement health by the amount of damage taken from enemy bullet
        health -= damage;
        System.out.println("Health remaining: "+health);

        //Wipe bullets from the bullet manager active list if it exists.
        if(world != null){
            world.getBulletManager().wipeBullets();
        }

        //Destroy player if health is depleted
        if(health <= 0){
            this.destroy();
            khandler.detachPlayer(); //Remove reference of player from the world
            System.out.println("You have been killed");
        }
    }

    //Getters and Setters for world, health and collectibles attributes
    public GameWorld getWorld(){return world;}
    public void setWorld(GameWorld world){this.world = world;}
    public int getHealth(){return health;}
    public void setHealth(int health) {this.health = health;}

    public int getMaxHealth() {return maxHealth;}
    public void setMaxHealth(int maxHealth) {this.maxHealth = maxHealth;}

    public void setFuelPackCollected(boolean fuelPackCollected) {this.fuelPackCollected = fuelPackCollected;}
    public boolean hasFuelPack() {return fuelPackCollected;}

    public boolean hasMissile() {return missileCollected;}

    public void setMissileCollected(boolean missileCollected) {this.missileCollected = missileCollected;}
}
