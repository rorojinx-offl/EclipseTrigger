package system;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import behaviour.LevelManager;
import game.world.GameWorld;
import game.world.WorldForTests;
import game.world.levels.Finale;
import game.world.levels.LevelOne;
import game.templates.Player;
import org.jbox2d.common.Vec2;


/**
 * Handles keyboard controls for the player, and we use "implement"
 * here to comply with the KeyListener interface.
 */
public class keyHandler implements KeyListener {
    private Player player; //Reference to the player object so we can control it
    private long lastBulletTime = 0; //Timestamp of the last bullet fired
    private final long bulletCooldown = 250; //Cooldown time between bullets (milliseconds)
    private LevelManager levelManager; //Reference to the level manager to manage debug controls

    /** Constructor to initialise the key handler for a specific player.
     * @param player The player object controlled by this handler.
     */
    public keyHandler(Player player){
        this.player = player;
    }

    /** Overloaded constructor to incorporate the associated level manager in order to link key bindings to debug
     * functions
     * @param levelManager The level manager linked to this handler.*/
    public keyHandler(Player player, LevelManager levelManager){
        this.player = player;
        this.levelManager = levelManager;
    }

    /** Checks if the player exists in the world and is valid (not destroyed or detached)
     * @return true if the player exists, false otherwise.
     */
    private boolean playerExists(){
        return player != null && player.getWorld() != null;
    }

    /** Detaches the player from the world when destroyed or invalidated
     */
    public void detachPlayer(){
        System.out.println("Detaching player...");
        //this.player = null;
        player.setWorld(null); //Nullify player's association to the world.
    }

    /** Handles key presses for movement and actions
     * @param e The key event.
     */
    @Override
    public void keyPressed(KeyEvent e) {
        //Ensures player exists before accepting input.
        if(playerExists()) {
            switch (e.getKeyCode()) {
                //Key bindings for controlling the player
                case KeyEvent.VK_LEFT: startHandler("left", -8); break; //Move Left
                case KeyEvent.VK_RIGHT: startHandler("right", 8); break; //Move Right
                case KeyEvent.VK_UP: startHandler("up", 8); break; //Move Up
                case KeyEvent.VK_DOWN: startHandler("down", -8); break; //Move Down
                case KeyEvent.VK_SPACE: shootBullet(); break; //Fire a bullet.
                case KeyEvent.VK_F: useFuelPack(); break;
                case KeyEvent.VK_S: usePlayerMissile(); break;
                case KeyEvent.VK_O: if(levelManager != null) levelManager.toggleMusic(); break;
                case KeyEvent.VK_ESCAPE: if(levelManager != null) levelManager.pauseMenu(); break;
                case KeyEvent.VK_B: player.getWorld().saveLevelState(player.getWorld().getClass().getSimpleName()); break;
                case KeyEvent.VK_V: if(levelManager != null) levelManager.loadLevelState(player.getWorld().getSaveData()); break;

                //Key bindings for Level Debug API, allows for debug features
                case KeyEvent.VK_0: if(levelManager != null) levelManager.new LevelDebugAPI().loadLevelByIndex(0); break;
                case KeyEvent.VK_1: if(levelManager != null) levelManager.new LevelDebugAPI().loadLevelByIndex(1); break;
                case KeyEvent.VK_2: if(levelManager != null) levelManager.new LevelDebugAPI().loadLevelByIndex(2); break;
                case KeyEvent.VK_3: if(levelManager != null) levelManager.new LevelDebugAPI().loadLevelByIndex(3); break;
                case KeyEvent.VK_4: if(levelManager != null) levelManager.new LevelDebugAPI().loadLevelByIndex(4); break;
                case KeyEvent.VK_PERIOD: if(levelManager != null) levelManager.new LevelDebugAPI().simulateLevelCompletion(); break;
                case KeyEvent.VK_COMMA: if(levelManager != null) levelManager.new LevelDebugAPI().simulatePlayerDeath(); break;
                case KeyEvent.VK_R: if(levelManager != null) levelManager.new LevelDebugAPI().restartCurrentLevel(); break;
                case KeyEvent.VK_W: if(levelManager != null) levelManager.new LevelDebugAPI().killAllEnemies(); break;
                case KeyEvent.VK_E: if(levelManager != null) levelManager.new LevelDebugAPI().killAllBosses(); break;
                case KeyEvent.VK_M: if(levelManager != null) levelManager.new LevelDebugAPI().simulateMissiles(); break;
                case KeyEvent.VK_N: if(levelManager != null) levelManager.new LevelDebugAPI().simulatePlayerMissile(); break;
                case KeyEvent.VK_C: if(levelManager != null) levelManager.new LevelDebugAPI().simulateChase(); break;
                case KeyEvent.VK_H: if(levelManager != null) levelManager.new LevelDebugAPI().spawnFuelPickup(); break;
                case KeyEvent.VK_P: if(levelManager != null) levelManager.new LevelDebugAPI().spawnMissilePickup(); break;
                case KeyEvent.VK_T: if(levelManager != null && getPlayer().getWorld() instanceof WorldForTests) levelManager.new LevelDebugAPI().testSpawns(); break;
                case KeyEvent.VK_ENTER: if(levelManager != null) levelManager.new LevelDebugAPI().exitGame(); break;
                case KeyEvent.VK_BACK_SPACE: if(levelManager != null) levelManager.new LevelDebugAPI().simulateEndGame(); break;
            }
        }
    }

    /** Handles key releases to stop movement
     * @param e The key event.
     */
    @Override
    public void keyReleased(KeyEvent e) {
        if(playerExists()) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT: stopHandler("horizontal"); break;
                case KeyEvent.VK_UP, KeyEvent.VK_DOWN: stopHandler("vertical"); break;
            }
        }
    }

    /** Fires a bullet from player's position.
     * Ensures cooldown time between consecutive bullets.
     */
    private void shootBullet(){
        if(!playerExists()){
            System.out.println("player don't exist"); //Exit if the player is invalid
            return;
        }

        long currentTime = System.currentTimeMillis(); //Get current system time in milliseconds
        if(currentTime - lastBulletTime >= bulletCooldown){ //Check cooldown
            lastBulletTime = currentTime;
            Vec2 playerPos = player.getPosition();
            Vec2 bulletPos = new Vec2(playerPos.x, playerPos.y + 1); //Position bullet spawn point above player (shooting upwards)
            Vec2 bulletVel = new Vec2(0, 10); //Bullet moves upward.

            GameWorld world = player.getWorld(); //Get the specific world in which the player is spawned

            Vec2 savedVelocity = player.getLinearVelocity();
            if(world != null) { //Only let the player fire if there is a world associated with the player
                //The below control flow ensures that the player's bullets get increased damage only in the finale
                if (world instanceof Finale) {
                    world.getBulletManager().spawnBullet("player", bulletPos, bulletVel, 30, 1f, "assets/sprites/props/missile.png");
                }
                else{
                    world.getBulletManager().spawnBullet("player", bulletPos, bulletVel, 10, 1f, "assets/sprites/props/missile.png");
                }
            }
            //Use saved velocity to prevent irregular physics behaviour of the bullet
            player.setLinearVelocity(savedVelocity);
            player.setAngularVelocity(0);
        }
    }

    /** Uses the fuel pack collected by the player to restore health*/
    private void useFuelPack(){
        //Check if the player currently has a fuel pack
        if(player.hasFuelPack()){
            player.setHealth(player.getHealth() + 15); //Increase player health by 15
            player.setFuelPackCollected(false); //Mark the fuel pack as used to prevent player from using it mutliple times
        }
    }

    /** Launches a high damage missile from the player.*/
    private void usePlayerMissile(){
        //Determine the initial position of the missile; position it above the player
        Vec2 startPos = player.getPosition().add(new Vec2(0,4f));
        //Define the initial velocity of the missile - moving upward at a speed of 10 units per frame
        Vec2 initialVelocity = new Vec2(0,10);

        //Check if the player is currently authorised to fire a missile
        if(player.hasMissile()){
            //Spawn the missile using relevant managers
            player.getWorld().getMissileManager().spawnPlayerMissile(startPos,initialVelocity,50,3f);
            //Mark the missile as used to prevent further firing of missiles
            player.setMissileCollected(false);
        }
    }


    /** Hardcoded version of the startWalking() method in Walker class of the engine.
     * Method acts as a more suitable implementation for this project.
     * @param direction Set a direction to move (left,right,up,down)
     * @param velocity Velocity magnitude for the direction
     */
    private void startHandler(String direction, float velocity){
        if(!playerExists()) return;

        switch(direction){
            case "left", "right": player.setLinearVelocity(new Vec2(velocity,player.getLinearVelocity().y)); break;
            case "up", "down":
                player.setGravityScale(0); //Ensure no gravity during vertical movement (as opposed to jump() method)
                player.setLinearVelocity(new Vec2(player.getLinearVelocity().x,velocity));
                break;
        }

    }

    /** Stops the player's movement for the given axis.
     * @param direction Specifies "horizontal" or "vertical" axis
     */
    private void stopHandler(String direction){
        if(!playerExists()) return;

        switch(direction){
            //Break velocity in both directions
            case "horizontal": player.setLinearVelocity(new Vec2(0,player.getLinearVelocity().y)); break;
            case "vertical": player.setLinearVelocity(new Vec2(player.getLinearVelocity().x,0)); break;
        }
    }

    /** Unused but method signature required for KeyListener interface.
     */
    @Override
    public void keyTyped(KeyEvent e) {}

    public void setPlayer(Player newPlayer){
        this.player = newPlayer;
    }
    public Player getPlayer(){return player;}
}