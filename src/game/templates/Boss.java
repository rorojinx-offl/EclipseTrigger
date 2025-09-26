package game.templates;

import behaviour.EnemyManager;
import city.cs.engine.*;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;

/** A template/blueprint of the basic features of a boss. Extends {@link DynamicBody} to allow the sprite to have physical
 * interactions with the world.*/
public class Boss extends DynamicBody {
    private int health; //Health value of the boss
    private Shape bossBox; //Boss hitbox
    private BodyImage bossImage; //Boss sprite
    private GameWorld world; //The specific reference to the GameWorld instance (subclass of World)
    private final EnemyManager enemyManager; //The manager that controls this boss.
    private int maxHealth; //Maximum health of the boss

    /** Constructor to create a boss with initial properties.
     * @param world The world the boss exists in.
     * @param health Health of the boss.
     * @param startPos Starting position of the boss.
     * @param size Size of the boss
     * @param imgPath Path to the image file of the boss sprite
     * @param boxShape Unique hitbox for summoned boss
     */
    public Boss(GameWorld world, int health, Vec2 startPos, float size,String imgPath,Shape boxShape){
        super(world);
        //this.bossBox = new BoxShape(1f,1f);
        this.bossBox = boxShape;
        this.bossImage = new BodyImage(imgPath,size);
        addImage(bossImage);

        this.world = world;
        this.health = health;
        this.enemyManager = world.getEnemyManager();
        this.maxHealth = health;

        this.setGravityScale(0);
        this.setLinearVelocity(new Vec2(0,0));
        this.setAngularVelocity(0);

        SolidFixture fixture = new SolidFixture(this,bossBox);
        fixture.setRestitution(0.0f);
        fixture.setFriction(0.0f);

        setPosition(startPos);
    }

    /** Logic for handling damage taken by the boss.
     * Reduces health of the boss upon collision and destroys it upon depletion or deficit of health
     * @param damage Amount of damage the boss takes
     */
    public void damageHandler(int damage){
        //Boss will remain still upon taking damage
        setGravityScale(0);
        setLinearVelocity(new Vec2(0,0));
        setAngularVelocity(0);

        //Decrement health by the amount of damage taken from player bullet
        health -= damage;

        //Destroy boss if health is depleted
        if(health <= 0){
            this.destroy();
            detachFromWorld(); //Remove reference of boss from the world

            //Debug
            System.out.println("Boss Killed");
            System.out.println(enemyManager.getActiveBosses());
        }
        System.out.println(damage); //Debug
    }

    /** Detaches boss from the world by removing its reference to the world.
     * This is done by setting the boss' world allocation to null using the mutator.
     */
    public void detachFromWorld(){
        synchronized (enemyManager.getActiveBosses()){
            enemyManager.getActiveBosses().remove(this); //Remove boss from the enemy manager's active bosses list
        }
        setWorld(null); //Nullify this boss' association to the world.
    }

    //Getters and Setters for world and health attributes
    public void setWorld(GameWorld world){this.world = world;}
    public GameWorld getWorld(){return world;}
    public int getHealth(){return health;}
    public int getMaxHealth(){return maxHealth;}

    public void setHealth(int health) {this.health = health;}
}
