package game.templates;

import behaviour.EnemyManager;
import city.cs.engine.*;
import city.cs.engine.DynamicBody;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;
import system.Game;

/** A template/blueprint of the basic features of an enemy.
 * Extends {@link DynamicBody} to allow the sprite to have physical interactions with the world.
 */
public class Enemy extends DynamicBody {
    private int health; //Health value of the enemy
    private static final Shape enemyBox = new BoxShape(1f,1f); //Enemy hitbox
    private static final BodyImage enemyImage = new BodyImage("assets/sprites/characters/ships_3.png",2); //Enemy sprite
    private GameWorld world; //The world the enemy belongs to
    private final EnemyManager enemyManager; //The manager that controls this enemy.
    private int maxHealth; //The maximum health of the enemy

    /** Constructor to create an enemy with initial properties.
     * @param world The world the enemy exists in.
     * @param health Health of the enemy.
     * @param startPos Starting position of the enemy.
     */
    public Enemy(GameWorld world, int health, Vec2 startPos){
        /* Calls the constructor of superclass and gives the enemy an allocation in the world, defined by the world it
        belongs to and the physical boundaries for the hitbox in this world*/
        super(world,enemyBox);
        addImage(enemyImage);
        this.world = world;
        this.health = health;
        this.enemyManager = world.getEnemyManager();
        this.maxHealth = health;

        //Set default physics/gravitational properties for the enemy
        this.setGravityScale(0);
        this.setLinearVelocity(new Vec2(0,0));
        this.setAngularVelocity(0);

        //Fixtures to add properties like friction and restitution to the physical body.
        SolidFixture fixture = new SolidFixture(this,enemyBox);
        fixture.setRestitution(0.0f);
        fixture.setFriction(0.0f);

        setPosition(startPos); //Set starting position
    }

    /** Logic for handling damage taken by the enemy.
     * Reduces health of the enemy upon collision and destroys it upon depletion or deficit of health
     * @param damage Amount of damage the enemy takes
     */
    public void damageHandler(int damage){
        //Enemy will remain still upon taking damage
        setGravityScale(0);
        setLinearVelocity(new Vec2(0,0));
        setAngularVelocity(0);

        //Decrement health by the amount of damage taken from player bullet
        health -= damage;

        //Destroy enemy if health is depleted
        if(health <= 0){
            this.destroy();
            detachFromWorld(); //Remove reference of enemy from the world
            //Debug statements
            System.out.println("Enemy Killed");
            System.out.println(enemyManager.getActiveEnemies());
        }
        System.out.println(damage); //Debug

    }

    /** Detaches enemy from the world by removing its reference to the world.
     * This is done by setting the enemy's world allocation to null using the mutator.
     */
    public void detachFromWorld(){
        synchronized (enemyManager.getActiveEnemies()) {
            enemyManager.getActiveEnemies().remove(this); //Remove enemy from the enemy manager's active enemies list
        }
        setWorld(null); //Nullify this enemy's association to the world.
    }

    //Getters and Setters for world and health attributes.
    public void setWorld(GameWorld world){this.world = world;}
    public GameWorld getWorld(){return world;}
    public int getHealth(){return health;}
    public int getMaxHealth(){return maxHealth;}

}
