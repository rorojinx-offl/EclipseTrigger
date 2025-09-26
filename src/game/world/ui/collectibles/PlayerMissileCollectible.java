package game.world.ui.collectibles;

import city.cs.engine.*;
import game.derivatives.PlayerMissile;
import game.templates.Player;
import game.world.GameWorld;
import org.jbox2d.common.Vec2;

/** Represents a collectible player missile in the game world. This class extends {@link DynamicBody} to create a dynamic
 * and interactive object that fires a high damage missile when collected.<br>
 * <br>
 * The player missile has the following characteristics:
 * <ul>
 *  <li>A diagonal missile sprite to represent the collectible in the world.</li>
 *  <li>Once collected a UI rendered by {@link game.world.ui.GameView} will appear indicating that the collectible is
 *  ready to use.</li>
 *  <li>If used, it will allow the player to fire a high-damage missile</li>
 *  <li>Has a limited lifetime in the world before it disappears</li>
 *  <li>Randomly spawns in the level and only ONCE per level</li>
 * </ul>*/
public class PlayerMissileCollectible extends DynamicBody {
    private static final Shape shape = new CircleShape(1f); //Circular hitbox for the collectible
    private static final BodyImage image = new BodyImage("assets/sprites/props/missilepickup.png", 2f); //Sprite for collectible
    private float lifetime; //The total lifetime (in seconds) the fuel pack is in the world, before it's destroyed
    private final GameWorld world; //Reference to the game world, this fuel pack resides in
    private Player player; //Reference to the player object and used to update player's collection status

    /** Constructs a new Player Missile Collectible instance in the game world. <br>
     * The collectible is initialised with a defined shape, lifetime and health restoration value. A step listener is
     * added to manage the lifetime updates.
     * @param world The game world where the collectible resides.
     * @param startPos The spawn location of the collectible.*/
    public PlayerMissileCollectible(GameWorld world, Vec2 startPos) {
        super(world,shape);
        this.world = world;
        this.lifetime = 2f;
        this.player = world.getPlayer();

        addImage(image);
        setPosition(startPos);

        setGravityScale(0);
        setLinearVelocity(new Vec2(0,0));

        addCollisionListener(); //Add a collision listener to handle events when the player collects the player missile

        //Attach a step listener for delta time updates
        world.addStepListener(new StepListener() {
            private long lastUpdateTime = System.nanoTime();

            @Override
            public void preStep(StepEvent stepEvent) {
                long currentTime = System.nanoTime();
                float deltaTime = (currentTime - lastUpdateTime) / 1000000000.0f;
                lastUpdateTime = currentTime;

                update(deltaTime);
            }

            @Override
            public void postStep(StepEvent stepEvent) {

            }
        });
    }

    /** Adds a collision listener to the collectible to handle interactions when it collides with other bodies. <br>
     * <br>
     * The collision listener specifically checks for collisions with the {@link Player}. When the collectible collides
     * with a player:
     * <ul>
     *     <li>The player's collection state is updated; this prevents the player from using the missile multiple times</li>
     *     <li>The player's velocity (movement and angular) is nullified to prevent physics effects </li>
     *     <li>After collision and updates, the collectible gets destroyed</li>
     * </ul>*/
    private void addCollisionListener(){
        this.addCollisionListener(new CollisionListener() {
            @Override
            public void collide(CollisionEvent collisionEvent) {
                //Check if the collided body is an instance of Player
                if(collisionEvent.getOtherBody() instanceof Player){
                    Player player = (Player) collisionEvent.getOtherBody();
                    player.setMissileCollected(true); //Mark the player missile as collected by the player
                    //Control physics
                    player.setLinearVelocity(new Vec2(0,0));
                    player.setAngularVelocity(0);

                    destroy(); //Destroy after collision
                    System.out.println("Player missile collected!");
                }
            }
        });
    }

    /** Updates the state of the fuel pack based on the elapsed time.
     * @param deltaTime The time (in seconds) since the last frame.*/
    private void update(float deltaTime){
        lifetime -= deltaTime; //Decrease the lifetime of the fuel pack by the elapsed time.

        if(lifetime <= 0){
            destroy(); //Destroy fuel pack if the lifetime has reached zero or less
        }
    }
}